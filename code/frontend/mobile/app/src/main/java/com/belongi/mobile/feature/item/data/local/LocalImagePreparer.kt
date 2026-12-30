package com.belongi.mobile.feature.item.data.local

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.provider.OpenableColumns
import com.belongi.mobile.feature.item.domain.model.ItemDomainException
import com.belongi.mobile.feature.item.domain.model.ItemFailure
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Validates selected local gallery & camera URIs against Cloudflare R2 backend rules
 * (strictly JPEG, JPG, PNG, WebP; max 5 MB per uploaded file; max 4 total per item)
 * and safely auto-compresses oversized high-MP photos (e.g. 108MP camera captures > 5 MB)
 * using bounds-only decoding + power-of-2 downsampling + EXIF orientation preservation.
 */
@Singleton
class LocalImagePreparer @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun validateUris(
        localUriStrings: List<String>,
        maxAllowedCount: Int
    ) {
        if (localUriStrings.size > maxAllowedCount) {
            throw ItemDomainException(ItemFailure.PHOTO_MAX_COUNT_EXCEEDED)
        }

        val resolver = context.contentResolver
        for (rawUri in localUriStrings) {
            val uri = parseUriOrThrow(rawUri)
            val meta = inspectUriMeta(resolver, uri)
            resolveCanonicalMimeOrThrow(meta.mimeType, meta.displayName)
            if (meta.sizeBytes != null) {
                if (meta.sizeBytes <= 0L) {
                    throw ItemDomainException(ItemFailure.PHOTO_READ_FAILED)
                }
                if (meta.sizeBytes > MAX_RAW_INPUT_BYTES) {
                    throw ItemDomainException(ItemFailure.PHOTO_TOO_LARGE)
                }
            }
        }
    }

    suspend fun prepareMultipartParts(
        localUriStrings: List<String>,
        maxAllowedCount: Int
    ): List<MultipartBody.Part> = withContext(Dispatchers.IO) {
        validateUris(localUriStrings, maxAllowedCount)

        val resolver = context.contentResolver
        localUriStrings.mapIndexed { index, rawUri ->
            val uri = parseUriOrThrow(rawUri)
            val meta = inspectUriMeta(resolver, uri)
            val originalFormat = resolveCanonicalMimeOrThrow(meta.mimeType, meta.displayName)

            val rawBytes = readBoundedBytesOrNull(resolver, uri, MAX_UPLOAD_BYTES)
            val payload: EncodedPayload = if (rawBytes != null) {
                // Fast path: already <= 5 MB — upload untouched with original format & quality.
                EncodedPayload(bytes = rawBytes, format = originalFormat)
            } else {
                // Oversized path (> 5 MB, up to 25 MB raw): zero-OOM downscale + EXIF fix + JPEG compress.
                compressOversizedToJpegOrThrow(resolver, uri)
            }

            val safeFileName = buildSafeFileName(meta.displayName, index, payload.format.extension)
            val requestBody = payload.bytes.toRequestBody(payload.format.mimeType.toMediaType())

            MultipartBody.Part.createFormData(MULTIPART_FIELD_NAME, safeFileName, requestBody)
        }
    }

    private fun compressOversizedToJpegOrThrow(
        resolver: ContentResolver,
        uri: Uri
    ): EncodedPayload {
        // Attempt 1: target 2048 px max edge, stepping JPEG quality 85 -> 75 -> 65 -> 55 -> 45
        encodeScaledJpeg(resolver, uri, maxDimension = PRIMARY_MAX_DIMENSION_PX, qualities = PRIMARY_JPEG_QUALITIES)
            ?.let { return EncodedPayload(it, JPEG_FORMAT) }

        // Attempt 2 (fallback for ultra-dense scenes): target 1600 px max edge @ 70%
        encodeScaledJpeg(resolver, uri, maxDimension = FALLBACK_MAX_DIMENSION_PX, qualities = intArrayOf(70, 55))
            ?.let { return EncodedPayload(it, JPEG_FORMAT) }

        throw ItemDomainException(ItemFailure.PHOTO_TOO_LARGE)
    }

    private fun encodeScaledJpeg(
        resolver: ContentResolver,
        uri: Uri,
        maxDimension: Int,
        qualities: IntArray
    ): ByteArray? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val boundsStream = runCatching { resolver.openInputStream(uri) }.getOrNull()
            ?: throw ItemDomainException(ItemFailure.PHOTO_READ_FAILED)
        boundsStream.use { BitmapFactory.decodeStream(it, null, bounds) }

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw ItemDomainException(ItemFailure.PHOTO_READ_FAILED)
        }

        val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDimension)
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        val decodeStream = runCatching { resolver.openInputStream(uri) }.getOrNull()
            ?: throw ItemDomainException(ItemFailure.PHOTO_READ_FAILED)
        val decoded: Bitmap = decodeStream.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
            ?: throw ItemDomainException(ItemFailure.PHOTO_READ_FAILED)

        val rotationDegrees = readExifRotationDegrees(resolver, uri)
        val scaledBitmap = scaleAndRotateBitmap(decoded, maxDimension, rotationDegrees)

        try {
            for (quality in qualities) {
                val out = ByteArrayOutputStream()
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
                val candidate = out.toByteArray()
                if (candidate.isNotEmpty() && candidate.size.toLong() <= MAX_UPLOAD_BYTES) {
                    return candidate
                }
            }
            return null
        } finally {
            if (scaledBitmap !== decoded) {
                scaledBitmap.recycle()
            }
            decoded.recycle()
        }
    }

    private fun calculateInSampleSize(
        width: Int,
        height: Int,
        maxDimension: Int
    ): Int {
        var inSampleSize = 1
        val longestEdge = max(width, height)
        if (longestEdge > maxDimension) {
            val halfLongest = longestEdge / 2
            while (halfLongest / inSampleSize >= maxDimension) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    private fun scaleAndRotateBitmap(
        source: Bitmap,
        maxDimension: Int,
        rotationDegrees: Float
    ): Bitmap {
        val longestEdge = max(source.width, source.height)
        val scale = if (longestEdge > maxDimension) {
            maxDimension.toFloat() / longestEdge.toFloat()
        } else {
            1f
        }

        if (scale >= 1f && rotationDegrees == 0f) {
            return source
        }

        val matrix = Matrix().apply {
            if (scale < 1f) {
                postScale(scale, scale)
            }
            if (rotationDegrees != 0f) {
                postRotate(rotationDegrees)
            }
        }

        return runCatching {
            Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
        }.getOrElse {
            // Fallback to explicit target resize if matrix throws
            val targetW = (source.width * scale).roundToInt().coerceAtLeast(1)
            val targetH = (source.height * scale).roundToInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(source, targetW, targetH, true)
        }
    }

    private fun readExifRotationDegrees(
        resolver: ContentResolver,
        uri: Uri
    ): Float {
        return runCatching {
            resolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (
                    exif.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                ) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        }.getOrDefault(0f)
    }

    private fun readBoundedBytesOrNull(
        resolver: ContentResolver,
        uri: Uri,
        maxBytes: Long
    ): ByteArray? {
        val inputStream = runCatching { resolver.openInputStream(uri) }.getOrNull()
            ?: throw ItemDomainException(ItemFailure.PHOTO_READ_FAILED)

        return inputStream.use { input ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            var total = 0L
            while (true) {
                val read = runCatching { input.read(buffer) }
                    .getOrElse { throw ItemDomainException(ItemFailure.PHOTO_READ_FAILED) }
                if (read < 0) break
                total += read
                if (total > maxBytes) {
                    return null
                }
                output.write(buffer, 0, read)
            }
            if (total == 0L) {
                throw ItemDomainException(ItemFailure.PHOTO_READ_FAILED)
            }
            output.toByteArray()
        }
    }

    private fun parseUriOrThrow(rawUri: String): Uri {
        if (rawUri.isBlank()) {
            throw ItemDomainException(ItemFailure.PHOTO_READ_FAILED)
        }
        return runCatching { Uri.parse(rawUri) }
            .getOrElse { throw ItemDomainException(ItemFailure.PHOTO_READ_FAILED) }
    }

    private fun inspectUriMeta(
        resolver: ContentResolver,
        uri: Uri
    ): UriMetadata {
        val mimeType = runCatching { resolver.getType(uri) }.getOrNull()
        var displayName: String? = null
        var sizeBytes: Long? = null

        runCatching {
            resolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                        displayName = cursor.getString(nameIdx)
                    }
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        sizeBytes = cursor.getLong(sizeIdx)
                    }
                }
            }
        }

        if (displayName.isNullOrBlank()) {
            displayName = uri.lastPathSegment
        }

        return UriMetadata(
            mimeType = mimeType,
            displayName = displayName,
            sizeBytes = sizeBytes
        )
    }

    private fun resolveCanonicalMimeOrThrow(
        rawMime: String?,
        displayName: String?
    ): ResolvedFormat {
        val normalizedMime = rawMime?.trim()?.lowercase(Locale.ROOT)
        when (normalizedMime) {
            "image/jpeg", "image/jpg" -> return JPEG_FORMAT
            "image/png" -> return ResolvedFormat("image/png", "png")
            "image/webp" -> return ResolvedFormat("image/webp", "webp")
        }

        val ext = displayName
            ?.substringAfterLast('.', missingDelimiterValue = "")
            ?.trim()
            ?.lowercase(Locale.ROOT)

        return when (ext) {
            "jpg", "jpeg" -> JPEG_FORMAT
            "png" -> ResolvedFormat("image/png", "png")
            "webp" -> ResolvedFormat("image/webp", "webp")
            else -> throw ItemDomainException(ItemFailure.PHOTO_INVALID_FORMAT)
        }
    }

    private fun buildSafeFileName(
        originalName: String?,
        index: Int,
        fallbackExt: String
    ): String {
        val cleanedBase = originalName
            ?.substringBeforeLast('.')
            ?.replace("[^A-Za-z0-9_-]".toRegex(), "_")
            ?.take(48)
            ?.takeIf { it.isNotBlank() }
            ?: "item_photo_${index + 1}"
        return "$cleanedBase.$fallbackExt"
    }

    private data class UriMetadata(
        val mimeType: String?,
        val displayName: String?,
        val sizeBytes: Long?
    )

    private data class ResolvedFormat(
        val mimeType: String,
        val extension: String
    )

    private data class EncodedPayload(
        val bytes: ByteArray,
        val format: ResolvedFormat
    )

    companion object {
        const val MULTIPART_FIELD_NAME = "files"
        const val MAX_UPLOAD_BYTES = 5L * 1024L * 1024L
        const val MAX_RAW_INPUT_BYTES = 25L * 1024L * 1024L
        private const val PRIMARY_MAX_DIMENSION_PX = 2048
        private const val FALLBACK_MAX_DIMENSION_PX = 1600
        private val PRIMARY_JPEG_QUALITIES = intArrayOf(85, 75, 65, 55, 45)
        private val JPEG_FORMAT = ResolvedFormat("image/jpeg", "jpg")
    }
}

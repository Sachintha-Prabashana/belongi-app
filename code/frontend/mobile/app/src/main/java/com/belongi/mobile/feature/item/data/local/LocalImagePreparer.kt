package com.belongi.mobile.feature.item.data.local

import android.content.Context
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

/**
 * Validates selected local gallery URIs against Cloudflare R2 backend rules
 * (strictly JPEG, JPG, PNG, WebP; max 5 MB per file; max 4 total per item)
 * and builds Retrofit MultipartBody.Part payloads under part name "files".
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
                if (meta.sizeBytes > MAX_IMAGE_BYTES) {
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
            val resolvedFormat = resolveCanonicalMimeOrThrow(meta.mimeType, meta.displayName)
            val bytes = readBoundedBytesOrThrow(resolver, uri)
            val safeFileName = buildSafeFileName(meta.displayName, index, resolvedFormat.extension)
            val requestBody = bytes.toRequestBody(resolvedFormat.mimeType.toMediaType())

            MultipartBody.Part.createFormData(MULTIPART_FIELD_NAME, safeFileName, requestBody)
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
        resolver: android.content.ContentResolver,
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

    private fun readBoundedBytesOrThrow(
        resolver: android.content.ContentResolver,
        uri: Uri
    ): ByteArray {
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
                if (total > MAX_IMAGE_BYTES) {
                    throw ItemDomainException(ItemFailure.PHOTO_TOO_LARGE)
                }
                output.write(buffer, 0, read)
            }
            if (total == 0L) {
                throw ItemDomainException(ItemFailure.PHOTO_READ_FAILED)
            }
            output.toByteArray()
        }
    }

    private fun resolveCanonicalMimeOrThrow(
        rawMime: String?,
        displayName: String?
    ): ResolvedFormat {
        val normalizedMime = rawMime?.trim()?.lowercase(Locale.ROOT)
        when (normalizedMime) {
            "image/jpeg", "image/jpg" -> return ResolvedFormat("image/jpeg", "jpg")
            "image/png" -> return ResolvedFormat("image/png", "png")
            "image/webp" -> return ResolvedFormat("image/webp", "webp")
        }

        val ext = displayName
            ?.substringAfterLast('.', missingDelimiterValue = "")
            ?.trim()
            ?.lowercase(Locale.ROOT)

        return when (ext) {
            "jpg", "jpeg" -> ResolvedFormat("image/jpeg", "jpg")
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

    companion object {
        const val MULTIPART_FIELD_NAME = "files"
        const val MAX_IMAGE_BYTES = 5L * 1024L * 1024L
    }
}

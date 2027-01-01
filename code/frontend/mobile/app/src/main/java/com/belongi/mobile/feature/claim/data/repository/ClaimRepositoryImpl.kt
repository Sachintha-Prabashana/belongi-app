package com.belongi.mobile.feature.claim.data.repository

import com.belongi.mobile.core.media.LocalImagePreparer
import com.belongi.mobile.core.media.MediaPrepException
import com.belongi.mobile.core.media.MediaPrepFailure
import com.belongi.mobile.core.network.ErrorResponseDto
import com.belongi.mobile.feature.claim.data.remote.ClaimApiService
import com.belongi.mobile.feature.claim.data.remote.dto.CreateClaimRequestDto
import com.belongi.mobile.feature.claim.data.remote.dto.ReviewClaimRequestDto
import com.belongi.mobile.feature.claim.data.remote.dto.VerifyHandoverRequestDto
import com.belongi.mobile.feature.claim.data.remote.dto.toDomainClaimsPage
import com.belongi.mobile.feature.claim.domain.model.ClaimAttachment
import com.belongi.mobile.feature.claim.domain.model.ClaimDetail
import com.belongi.mobile.feature.claim.domain.model.ClaimDomainException
import com.belongi.mobile.feature.claim.domain.model.ClaimFailure
import com.belongi.mobile.feature.claim.domain.model.ClaimStatus
import com.belongi.mobile.feature.claim.domain.model.CreateClaimDraft
import com.belongi.mobile.feature.claim.domain.model.HandoverCode
import com.belongi.mobile.feature.claim.domain.model.MyClaimsPage
import com.belongi.mobile.feature.claim.domain.model.PagedClaims
import com.belongi.mobile.feature.claim.domain.repository.ClaimRepository
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class ClaimRepositoryImpl @Inject constructor(
    private val apiService: ClaimApiService,
    private val imagePreparer: LocalImagePreparer,
    private val json: Json,
    @Named("is_api_configured") private val isApiConfigured: Boolean
) : ClaimRepository {

    override suspend fun validateLocalAttachments(
        localUriStrings: List<String>,
        maxAllowedCount: Int
    ): Result<Unit> = try {
        imagePreparer.validateUris(localUriStrings, maxAllowedCount)
        Result.success(Unit)
    } catch (e: MediaPrepException) {
        Result.failure(ClaimDomainException(e.failure.toClaimFailure()))
    }

    override suspend fun createClaim(draft: CreateClaimDraft): Result<ClaimDetail> = executeCall {
        val response = apiService.createClaim(
            CreateClaimRequestDto(
                itemId = draft.itemId,
                lostItemId = draft.lostItemId,
                description = draft.description.trim(),
                lostLocation = draft.lostLocation?.trim()?.takeIf { it.isNotEmpty() },
                lostDate = draft.lostDate?.toString(),
                identifyingDetails = draft.identifyingDetails.trim(),
                ownershipProofType = draft.ownershipProofType.name
            )
        )
        val data = response.data
        if (!response.success || data == null) {
            throw ClaimDomainException(ClaimFailure.SERVER)
        }
        data.toDomain()
    }

    override suspend fun uploadAttachments(
        claimId: Long,
        localUriStrings: List<String>
    ): Result<List<ClaimAttachment>> = executeCall {
        val parts = imagePreparer.prepareMultipartParts(
            localUriStrings = localUriStrings,
            maxAllowedCount = ClaimRepository.MAX_CLAIM_ATTACHMENTS
        )
        val response = apiService.uploadAttachments(claimId = claimId, files = parts)
        val data = response.data
        if (!response.success || data == null) {
            throw ClaimDomainException(ClaimFailure.SERVER)
        }
        data.map { it.toDomain() }
    }

    override suspend fun deleteAttachment(
        claimId: Long,
        attachmentId: Long
    ): Result<Unit> = executeCall {
        val response = apiService.deleteAttachment(
            claimId = claimId,
            attachmentId = attachmentId
        )
        if (!response.success) {
            throw ClaimDomainException(ClaimFailure.SERVER)
        }
    }

    override suspend fun getMyClaims(
        page: Int,
        size: Int,
        status: ClaimStatus?
    ): Result<MyClaimsPage> = executeCall {
        val response = apiService.getMyClaims(
            page = page,
            size = size,
            status = status?.name
        )
        val data = response.data
        if (!response.success || data == null) {
            throw ClaimDomainException(ClaimFailure.SERVER)
        }
        data.toDomain()
    }

    override suspend fun getClaimsForItem(
        itemId: Long,
        page: Int,
        size: Int,
        status: ClaimStatus?
    ): Result<PagedClaims> = executeCall {
        val response = apiService.getClaimsForItem(
            itemId = itemId,
            page = page,
            size = size,
            status = status?.name
        )
        val data = response.data
        if (!response.success || data == null) {
            throw ClaimDomainException(ClaimFailure.SERVER)
        }
        data.toDomainClaimsPage()
    }

    override suspend fun getClaimById(claimId: Long): Result<ClaimDetail> = executeCall {
        val response = apiService.getClaimById(claimId)
        val data = response.data
        if (!response.success || data == null) {
            throw ClaimDomainException(ClaimFailure.SERVER)
        }
        data.toDomain()
    }

    override suspend fun reviewClaim(
        claimId: Long,
        decision: ClaimStatus,
        reviewNote: String?
    ): Result<ClaimDetail> = executeCall {
        val response = apiService.reviewClaim(
            claimId = claimId,
            request = ReviewClaimRequestDto(
                decision = decision.name,
                reviewNote = reviewNote?.trim()?.takeIf { it.isNotEmpty() }
            )
        )
        val data = response.data
        if (!response.success || data == null) {
            throw ClaimDomainException(ClaimFailure.SERVER)
        }
        data.toDomain()
    }

    override suspend fun generateHandoverCode(claimId: Long): Result<HandoverCode> = executeCall {
        val response = apiService.generateHandoverCode(claimId)
        val data = response.data
        if (!response.success || data == null) {
            throw ClaimDomainException(ClaimFailure.SERVER)
        }
        data.toDomain()
    }

    override suspend fun verifyHandover(
        claimId: Long,
        handoverCode: String
    ): Result<ClaimDetail> = executeCall {
        val response = apiService.verifyHandover(
            claimId = claimId,
            request = VerifyHandoverRequestDto(handoverCode = handoverCode.trim())
        )
        val data = response.data
        if (!response.success || data == null) {
            throw ClaimDomainException(ClaimFailure.SERVER)
        }
        data.toDomain()
    }

    override suspend fun withdrawClaim(claimId: Long): Result<ClaimDetail> = executeCall {
        val response = apiService.withdrawClaim(claimId)
        val data = response.data
        if (!response.success || data == null) {
            throw ClaimDomainException(ClaimFailure.SERVER)
        }
        data.toDomain()
    }

    private suspend fun <T> executeCall(block: suspend () -> T): Result<T> {
        if (!isApiConfigured) {
            return Result.failure(ClaimDomainException(ClaimFailure.CONFIGURATION))
        }

        return try {
            Result.success(block())
        } catch (ce: CancellationException) {
            throw ce
        } catch (domain: ClaimDomainException) {
            Result.failure(domain)
        } catch (media: MediaPrepException) {
            Result.failure(ClaimDomainException(media.failure.toClaimFailure()))
        } catch (http: HttpException) {
            Result.failure(ClaimDomainException(mapHttpException(http)))
        } catch (_: SerializationException) {
            Result.failure(ClaimDomainException(ClaimFailure.SERVER))
        } catch (_: IOException) {
            Result.failure(ClaimDomainException(ClaimFailure.NETWORK))
        } catch (_: Exception) {
            Result.failure(ClaimDomainException(ClaimFailure.SERVER))
        }
    }

    private fun mapHttpException(exception: HttpException): ClaimFailure {
        val message = runCatching { exception.response()?.errorBody()?.string() }
            .getOrNull()
            ?.let {
                runCatching { json.decodeFromString(ErrorResponseDto.serializer(), it) }
                    .getOrNull()?.data?.message
            }
            .orEmpty()

        return when (exception.code()) {
            401 -> ClaimFailure.UNAUTHORIZED
            403 -> ClaimFailure.FORBIDDEN
            404 -> ClaimFailure.NOT_FOUND
            409 -> when {
                message.contains("approved", ignoreCase = true) ->
                    ClaimFailure.ANOTHER_CLAIM_ALREADY_APPROVED
                else -> ClaimFailure.DUPLICATE_ACTIVE_CLAIM
            }
            413 -> ClaimFailure.PHOTO_TOO_LARGE
            502 -> ClaimFailure.MEDIA_STORAGE
            400 -> when {
                message.contains("expired", ignoreCase = true) -> ClaimFailure.OTP_EXPIRED
                message.contains("Invalid 6-digit", ignoreCase = true) ||
                    message.contains("handover code", ignoreCase = true) -> ClaimFailure.OTP_INVALID
                message.contains("own item", ignoreCase = true) -> ClaimFailure.OWN_ITEM_NOT_ALLOWED
                message.contains("no longer open", ignoreCase = true) ||
                    message.contains("only be submitted on FOUND", ignoreCase = true) ->
                    ClaimFailure.ITEM_NOT_CLAIMABLE
                message.contains("more attachment", ignoreCase = true) ||
                    message.contains("Maximum of", ignoreCase = true) ->
                    ClaimFailure.PHOTO_MAX_COUNT_EXCEEDED
                message.contains("JPEG", ignoreCase = true) ||
                    message.contains("WebP", ignoreCase = true) ||
                    message.contains("format", ignoreCase = true) ->
                    ClaimFailure.PHOTO_INVALID_FORMAT
                message.contains("5 MB", ignoreCase = true) ||
                    message.contains("size", ignoreCase = true) ->
                    ClaimFailure.PHOTO_TOO_LARGE
                else -> ClaimFailure.INVALID_INPUT
            }
            else -> ClaimFailure.SERVER
        }
    }

    private fun MediaPrepFailure.toClaimFailure(): ClaimFailure = when (this) {
        MediaPrepFailure.MAX_COUNT_EXCEEDED -> ClaimFailure.PHOTO_MAX_COUNT_EXCEEDED
        MediaPrepFailure.INVALID_FORMAT -> ClaimFailure.PHOTO_INVALID_FORMAT
        MediaPrepFailure.TOO_LARGE -> ClaimFailure.PHOTO_TOO_LARGE
        MediaPrepFailure.READ_FAILED -> ClaimFailure.PHOTO_READ_FAILED
    }
}

package com.belongi.mobile.feature.claim.data.remote

import com.belongi.mobile.core.network.ApiResponseDto
import com.belongi.mobile.core.network.PagedResponseDto
import com.belongi.mobile.feature.claim.data.remote.dto.ClaimAttachmentResponseDto
import com.belongi.mobile.feature.claim.data.remote.dto.ClaimDetailResponseDto
import com.belongi.mobile.feature.claim.data.remote.dto.ClaimSummaryResponseDto
import com.belongi.mobile.feature.claim.data.remote.dto.CreateClaimRequestDto
import com.belongi.mobile.feature.claim.data.remote.dto.HandoverCodeResponseDto
import com.belongi.mobile.feature.claim.data.remote.dto.MyClaimsPageResponseDto
import com.belongi.mobile.feature.claim.data.remote.dto.ReviewClaimRequestDto
import com.belongi.mobile.feature.claim.data.remote.dto.VerifyHandoverRequestDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ClaimApiService {

    @POST("claims")
    suspend fun createClaim(
        @Body request: CreateClaimRequestDto
    ): ApiResponseDto<ClaimDetailResponseDto>

    @Multipart
    @POST("claims/{id}/attachments")
    suspend fun uploadAttachments(
        @Path("id") claimId: Long,
        @Part files: List<MultipartBody.Part>
    ): ApiResponseDto<List<ClaimAttachmentResponseDto>>

    @DELETE("claims/{id}/attachments/{attachmentId}")
    suspend fun deleteAttachment(
        @Path("id") claimId: Long,
        @Path("attachmentId") attachmentId: Long
    ): ApiResponseDto<Map<String, String>>

    @GET("claims/my")
    suspend fun getMyClaims(
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("status") status: String? = null
    ): ApiResponseDto<MyClaimsPageResponseDto>

    @GET("items/{itemId}/claims")
    suspend fun getClaimsForItem(
        @Path("itemId") itemId: Long,
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("status") status: String? = null
    ): ApiResponseDto<PagedResponseDto<ClaimSummaryResponseDto>>

    @GET("claims/{id}")
    suspend fun getClaimById(
        @Path("id") claimId: Long
    ): ApiResponseDto<ClaimDetailResponseDto>

    @PATCH("claims/{id}/review")
    suspend fun reviewClaim(
        @Path("id") claimId: Long,
        @Body request: ReviewClaimRequestDto
    ): ApiResponseDto<ClaimDetailResponseDto>

    @POST("claims/{id}/handover-code")
    suspend fun generateHandoverCode(
        @Path("id") claimId: Long
    ): ApiResponseDto<HandoverCodeResponseDto>

    @POST("claims/{id}/verify-handover")
    suspend fun verifyHandover(
        @Path("id") claimId: Long,
        @Body request: VerifyHandoverRequestDto
    ): ApiResponseDto<ClaimDetailResponseDto>

    @PATCH("claims/{id}/withdraw")
    suspend fun withdrawClaim(
        @Path("id") claimId: Long
    ): ApiResponseDto<ClaimDetailResponseDto>
}

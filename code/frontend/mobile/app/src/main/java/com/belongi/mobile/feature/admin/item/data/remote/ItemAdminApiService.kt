package com.belongi.mobile.feature.admin.item.data.remote

import com.belongi.mobile.core.network.ApiResponseDto
import com.belongi.mobile.core.network.PagedResponseDto
import com.belongi.mobile.feature.admin.item.data.remote.dto.ModerateItemStatusRequestDto
import com.belongi.mobile.feature.item.data.remote.dto.ItemDetailResponseDto
import com.belongi.mobile.feature.item.data.remote.dto.ItemSummaryResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query

interface ItemAdminApiService {

    @GET("items/admin")
    suspend fun getAdminItemsPage(
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("type") type: String? = null,
        @Query("status") status: String? = null,
        @Query("q") query: String? = null
    ): ApiResponseDto<PagedResponseDto<ItemSummaryResponseDto>>

    @PATCH("items/{id}/moderate")
    suspend fun moderateItemStatus(
        @Path("id") id: Long,
        @Body request: ModerateItemStatusRequestDto
    ): ApiResponseDto<ItemDetailResponseDto>
}

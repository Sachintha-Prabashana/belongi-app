package com.belongi.mobile.feature.item.data.remote

import com.belongi.mobile.core.network.ApiResponseDto
import com.belongi.mobile.core.network.PagedResponseDto
import com.belongi.mobile.feature.item.data.remote.dto.CreateItemRequestDto
import com.belongi.mobile.feature.item.data.remote.dto.ItemDetailResponseDto
import com.belongi.mobile.feature.item.data.remote.dto.ItemImageResponseDto
import com.belongi.mobile.feature.item.data.remote.dto.ItemStatsResponseDto
import com.belongi.mobile.feature.item.data.remote.dto.ItemSummaryResponseDto
import com.belongi.mobile.feature.item.data.remote.dto.MyItemsPageResponseDto
import com.belongi.mobile.feature.item.data.remote.dto.UpdateItemRequestDto
import com.belongi.mobile.feature.item.data.remote.dto.UpdateItemStatusRequestDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ItemApiService {

    @POST("items")
    suspend fun createItem(
        @Body request: CreateItemRequestDto
    ): ApiResponseDto<ItemDetailResponseDto>

    @GET("items")
    suspend fun getItemsFeed(
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("type") type: String? = null,
        @Query("categoryId") categoryId: Long? = null,
        @Query("city") city: String? = null,
        @Query("q") query: String? = null
    ): ApiResponseDto<PagedResponseDto<ItemSummaryResponseDto>>

    @GET("items/summary")
    suspend fun getItemsSummary(): ApiResponseDto<ItemStatsResponseDto>

    @GET("items/my")
    suspend fun getMyItems(
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("type") type: String? = null,
        @Query("status") status: String? = null
    ): ApiResponseDto<MyItemsPageResponseDto>

    @GET("items/{id}")
    suspend fun getItemById(
        @Path("id") id: Long
    ): ApiResponseDto<ItemDetailResponseDto>

    @PUT("items/{id}")
    suspend fun updateItem(
        @Path("id") id: Long,
        @Body request: UpdateItemRequestDto
    ): ApiResponseDto<ItemDetailResponseDto>

    @PATCH("items/{id}/status")
    suspend fun updateItemStatus(
        @Path("id") id: Long,
        @Body request: UpdateItemStatusRequestDto
    ): ApiResponseDto<ItemDetailResponseDto>

    @DELETE("items/{id}")
    suspend fun deleteItem(
        @Path("id") id: Long
    ): ApiResponseDto<Map<String, String>>

    @Multipart
    @POST("items/{id}/images")
    suspend fun uploadItemImages(
        @Path("id") id: Long,
        @Part files: List<MultipartBody.Part>
    ): ApiResponseDto<List<ItemImageResponseDto>>

    @DELETE("items/{id}/images/{imageId}")
    suspend fun deleteItemImage(
        @Path("id") id: Long,
        @Path("imageId") imageId: Long
    ): ApiResponseDto<Map<String, String>>
}

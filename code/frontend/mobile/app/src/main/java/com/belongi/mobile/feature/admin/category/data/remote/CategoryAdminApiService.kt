package com.belongi.mobile.feature.admin.category.data.remote

import com.belongi.mobile.core.network.ApiResponseDto
import com.belongi.mobile.feature.admin.category.data.remote.dto.AdminCategoryPageResponseDto
import com.belongi.mobile.feature.admin.category.data.remote.dto.CategoryResponseDto
import com.belongi.mobile.feature.admin.category.data.remote.dto.CreateCategoryRequestDto
import com.belongi.mobile.feature.admin.category.data.remote.dto.UpdateCategoryRequestDto
import com.belongi.mobile.feature.admin.category.data.remote.dto.UpdateCategoryStatusRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface CategoryAdminApiService {

    @GET("categories/admin")
    suspend fun getAdminCategoriesPage(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 10,
        @Query("active") active: Boolean? = null,
        @Query("rootOnly") rootOnly: Boolean = false,
        @Query("q") query: String? = null
    ): ApiResponseDto<AdminCategoryPageResponseDto>

    @GET("categories")
    suspend fun getActiveCategories(): ApiResponseDto<List<CategoryResponseDto>>

    @POST("categories")
    suspend fun createCategory(
        @Body request: CreateCategoryRequestDto
    ): ApiResponseDto<CategoryResponseDto>

    @PUT("categories/{id}")
    suspend fun updateCategory(
        @Path("id") id: Long,
        @Body request: UpdateCategoryRequestDto
    ): ApiResponseDto<CategoryResponseDto>

    @PATCH("categories/{id}/status")
    suspend fun updateCategoryStatus(
        @Path("id") id: Long,
        @Body request: UpdateCategoryStatusRequestDto
    ): ApiResponseDto<CategoryResponseDto>

    @DELETE("categories/{id}")
    suspend fun deleteCategory(
        @Path("id") id: Long
    ): ApiResponseDto<Map<String, String>>
}

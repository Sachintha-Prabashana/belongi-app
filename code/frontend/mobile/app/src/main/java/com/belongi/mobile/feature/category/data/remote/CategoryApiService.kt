package com.belongi.mobile.feature.category.data.remote

import com.belongi.mobile.core.network.ApiResponseDto
import com.belongi.mobile.feature.category.data.remote.dto.CategoryTreeNodeDto
import retrofit2.http.GET

interface CategoryApiService {

    @GET("categories/tree")
    suspend fun getActiveCategoryTree(): ApiResponseDto<List<CategoryTreeNodeDto>>
}

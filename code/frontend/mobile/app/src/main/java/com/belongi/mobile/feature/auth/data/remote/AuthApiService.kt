package com.belongi.mobile.feature.auth.data.remote

import com.belongi.mobile.core.network.ApiResponseDto
import com.belongi.mobile.feature.auth.data.remote.dto.LoginRequestDto
import com.belongi.mobile.feature.auth.data.remote.dto.LoginResponseDto
import com.belongi.mobile.feature.auth.data.remote.dto.RegisterRequestDto
import com.belongi.mobile.feature.auth.data.remote.dto.RegisterResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequestDto
    ): ApiResponseDto<LoginResponseDto>

    @POST("users/register")
    suspend fun register(
        @Body request: RegisterRequestDto
    ): ApiResponseDto<RegisterResponseDto>
}

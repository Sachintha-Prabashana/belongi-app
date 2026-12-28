package com.belongi.mobile.core.network

import com.belongi.mobile.core.session.SessionManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath

        val isPublicAuthEndpoint = PUBLIC_PATHS.any { path.endsWith(it) }
        val token = if (!isPublicAuthEndpoint) sessionManager.currentAccessToken() else null

        val outbound = if (token != null && request.header("Authorization") == null) {
            request.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            request
        }

        return chain.proceed(outbound)
    }

    private companion object {
        val PUBLIC_PATHS = listOf("/auth/login", "/auth/refresh", "/users/register")
    }
}

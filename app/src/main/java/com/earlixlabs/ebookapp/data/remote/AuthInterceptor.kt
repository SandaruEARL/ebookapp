package com.earlixlabs.ebookapp.data.remote

import com.earlixlabs.ebookapp.data.local.SessionStorage
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds the access token to requests that need it (/api/v1/me/...). Public endpoints (books, auth)
 * never get a token: the server rejects an expired token even on public routes.
 */

class AuthInterceptor(private val storage: SessionStorage) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.header("Authorization") != null || !request.url.encodedPath.startsWith(PROTECTED_PREFIX)) {
            return chain.proceed(request)
        }
        val token = storage.accessToken ?: return chain.proceed(request)
        return chain.proceed(request.newBuilder().header("Authorization", "Bearer $token").build())
    }

    private companion object {
        const val PROTECTED_PREFIX = "/api/v1/me"
    }
}

package com.earlixlabs.ebookapp.data.remote

import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApi {
    @POST("api/v1/auth/register")
    suspend fun register(@Body body: CredentialsDto): UserDto

    @POST("api/v1/auth/login")
    suspend fun login(@Body body: CredentialsDto): TokenDto

    /** Blocking call: used from the OkHttp Authenticator, which runs on OkHttp's own threads. */
    @POST("api/v1/auth/refresh")
    fun refresh(@Body body: RefreshRequestDto): Call<TokenDto>

    @POST("api/v1/auth/logout")
    suspend fun logout(@Body body: RefreshRequestDto): Response<Unit>

    @GET("api/v1/me")
    suspend fun me(@Header("Authorization") bearer: String): UserDto
}

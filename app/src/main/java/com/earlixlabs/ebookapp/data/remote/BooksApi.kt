package com.earlixlabs.ebookapp.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface BooksApi {
    @GET("api/v1/books")
    suspend fun getBooks(
        @Query("q") query: String,
        @Query("page") page: Int,
        @Query("size") size: Int,
    ): BookPageDto

    @GET("api/v1/books/{id}")
    suspend fun getBook(@Path("id") id: Long): BookDto

    @GET("api/v1/books/{id}/download")
    suspend fun getDownload(@Path("id") id: Long): DownloadDto
}

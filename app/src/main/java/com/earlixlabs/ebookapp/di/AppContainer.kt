package com.earlixlabs.ebookapp.di

import com.earlixlabs.ebookapp.BuildConfig
import com.earlixlabs.ebookapp.data.remote.BooksApi
import com.earlixlabs.ebookapp.data.repository.BookRepositoryImpl
import com.earlixlabs.ebookapp.domain.repository.BookRepository
import com.earlixlabs.ebookapp.domain.usecase.GetBookUseCase
import com.earlixlabs.ebookapp.domain.usecase.GetBooksUseCase
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Manual dependency container (no DI framework needed for this size). */
class AppContainer {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC))
                }
            }
            .build()
    }

    private val api: BooksApi by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BooksApi::class.java)
    }

    private val repository: BookRepository by lazy { BookRepositoryImpl(api) }

    val getBooks: GetBooksUseCase by lazy { GetBooksUseCase(repository) }
    val getBook: GetBookUseCase by lazy { GetBookUseCase(repository) }
}

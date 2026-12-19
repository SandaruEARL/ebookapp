package com.earlixlabs.ebookapp.di

import android.content.Context
import com.earlixlabs.ebookapp.BuildConfig
import com.earlixlabs.ebookapp.data.local.SessionStorage
import com.earlixlabs.ebookapp.data.remote.AuthApi
import com.earlixlabs.ebookapp.data.remote.AuthInterceptor
import com.earlixlabs.ebookapp.data.remote.BooksApi
import com.earlixlabs.ebookapp.data.remote.TokenAuthenticator
import com.earlixlabs.ebookapp.data.repository.AuthRepositoryImpl
import com.earlixlabs.ebookapp.data.repository.BookRepositoryImpl
import com.earlixlabs.ebookapp.domain.repository.AuthRepository
import com.earlixlabs.ebookapp.domain.repository.BookRepository
import com.earlixlabs.ebookapp.domain.usecase.ContinueAsGuestUseCase
import com.earlixlabs.ebookapp.domain.usecase.GetBookUseCase
import com.earlixlabs.ebookapp.domain.usecase.GetBooksUseCase
import com.earlixlabs.ebookapp.domain.usecase.LoginUseCase
import com.earlixlabs.ebookapp.domain.usecase.LogoutUseCase
import com.earlixlabs.ebookapp.domain.usecase.ObserveSessionUseCase
import com.earlixlabs.ebookapp.domain.usecase.RegisterUseCase
import com.earlixlabs.ebookapp.domain.usecase.ShouldShowWelcomeUseCase
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Manual dependency container (no DI framework needed for this size). */
class AppContainer(context: Context) {

    private val storage: SessionStorage by lazy { SessionStorage(context.applicationContext) }

    /** Plain client: no auth handling. Used for token refresh so it can never loop on itself. */
    private val baseClient: OkHttpClient by lazy {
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

    private val refreshApi: AuthApi by lazy { service(baseClient, AuthApi::class.java) }

    /** The app's client: adds the access token where needed and refreshes it on 401. */
    val client: OkHttpClient by lazy {
        baseClient.newBuilder()
            .addInterceptor(AuthInterceptor(storage))
            .authenticator(TokenAuthenticator(storage, refreshApi))
            .build()
    }

    val api: BooksApi by lazy { service(client, BooksApi::class.java) }
    private val authApi: AuthApi by lazy { service(client, AuthApi::class.java) }

    private fun <T> service(httpClient: OkHttpClient, type: Class<T>): T =
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(type)

    private val repository: BookRepository by lazy { BookRepositoryImpl(api) }
    private val authRepository: AuthRepository by lazy { AuthRepositoryImpl(authApi, storage) }

    val getBooks: GetBooksUseCase by lazy { GetBooksUseCase(repository) }
    val getBook: GetBookUseCase by lazy { GetBookUseCase(repository) }

    val login: LoginUseCase by lazy { LoginUseCase(authRepository) }
    val register: RegisterUseCase by lazy { RegisterUseCase(authRepository) }
    val logout: LogoutUseCase by lazy { LogoutUseCase(authRepository) }
    val continueAsGuest: ContinueAsGuestUseCase by lazy { ContinueAsGuestUseCase(authRepository) }
    val observeSession: ObserveSessionUseCase by lazy { ObserveSessionUseCase(authRepository) }
    val shouldShowWelcome: ShouldShowWelcomeUseCase by lazy { ShouldShowWelcomeUseCase(authRepository) }
}

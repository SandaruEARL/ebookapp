package com.earlixlabs.ebookapp.data.repository

import com.earlixlabs.ebookapp.data.local.SessionStorage
import com.earlixlabs.ebookapp.data.remote.AuthApi
import com.earlixlabs.ebookapp.data.remote.CredentialsDto
import com.earlixlabs.ebookapp.data.remote.RefreshRequestDto
import com.earlixlabs.ebookapp.data.remote.toDomain
import com.earlixlabs.ebookapp.domain.model.Session
import com.earlixlabs.ebookapp.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.StateFlow
import retrofit2.HttpException
import java.io.IOException

class AuthRepositoryImpl(
    private val api: AuthApi,
    private val storage: SessionStorage,
) : AuthRepository {

    override val session: StateFlow<Session> = storage.session

    override fun shouldShowWelcome(): Boolean =
        storage.session.value !is Session.LoggedIn && !storage.guestChosen

    override fun continueAsGuest() {
        storage.guestChosen = true
    }

    override suspend fun login(email: String, password: String): Result<Unit> = call {
        val tokens = api.login(CredentialsDto(email, password))
        val user = api.me("Bearer ${tokens.accessToken}").toDomain()
        storage.save(tokens.accessToken, tokens.refreshToken, user)
    }

    override suspend fun register(email: String, password: String): Result<Unit> {
        val created = call { api.register(CredentialsDto(email, password)) }
        created.exceptionOrNull()?.let { return Result.failure(it) }
        return login(email, password) // signed in straight after creating the account
    }

    override suspend fun logout() {
        storage.refreshToken?.let { token ->
            try {
                api.logout(RefreshRequestDto(token)) // best effort: invalidates the token server-side
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // offline is fine, we still sign out locally
            }
        }
        storage.clear()
    }

    private suspend fun <T> call(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Result.failure(Exception(httpMessage(e.code())))
    } catch (e: IOException) {
        Result.failure(Exception("No connection. Check your network and try again."))
    } catch (e: Exception) {
        Result.failure(Exception("Something went wrong."))
    }

    private fun httpMessage(code: Int) = when (code) {
        400 -> "Enter a valid email and a password of 8 to 72 characters."
        401 -> "Wrong email or password."
        409 -> "This email is already registered. Try signing in."
        else -> "Server error ($code)"
    }
}

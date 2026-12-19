package com.earlixlabs.ebookapp.data.remote

import com.earlixlabs.ebookapp.data.local.SessionStorage
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

/**
 * Runs when the server answers 401 to a request that carried our access token: swaps the
 * single-use refresh token for a new pair and retries once. If the refresh token is rejected,
 * the user is signed out (back to guest).
 */
class TokenAuthenticator(
    private val storage: SessionStorage,
    private val refreshApi: AuthApi, // built on a client WITHOUT this authenticator
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        // Only requests that carried a token (not login attempts) are eligible.
        val sentToken = response.request.header("Authorization")?.removePrefix("Bearer ") ?: return null
        if (generateSequence(response) { it.priorResponse }.count() > 2) return null

        return synchronized(lock) { refreshLocked(response, sentToken) }
    }

    private fun refreshLocked(response: Response, sentToken: String): Request? {
        // Another request may have refreshed while we waited for the lock.
        val current = storage.accessToken
        if (current != null && current != sentToken) return retryWith(response, current)

        val refresh = storage.refreshToken ?: return null
        val result = try {
            refreshApi.refresh(RefreshRequestDto(refresh)).execute()
        } catch (e: IOException) {
            return null // offline: keep the session, the request just fails
        }
        val tokens = result.body()
        if (result.isSuccessful && tokens != null) {
            storage.updateTokens(tokens.accessToken, tokens.refreshToken)
            return retryWith(response, tokens.accessToken)
        }
        if (result.code() == 401) storage.clear() // refresh token expired or already used
        return null
    }

    private fun retryWith(response: Response, token: String): Request =
        response.request.newBuilder().header("Authorization", "Bearer $token").build()
}

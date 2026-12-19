package com.earlixlabs.ebookapp.domain.repository

import com.earlixlabs.ebookapp.domain.model.Session
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val session: StateFlow<Session>

    /** True on first launch: neither signed in nor having chosen to continue as guest. */
    fun shouldShowWelcome(): Boolean
    fun continueAsGuest()

    suspend fun login(email: String, password: String): Result<Unit>
    suspend fun register(email: String, password: String): Result<Unit>
    suspend fun logout()
}

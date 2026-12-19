package com.earlixlabs.ebookapp.domain.usecase

import com.earlixlabs.ebookapp.domain.model.Session
import com.earlixlabs.ebookapp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.StateFlow

class LoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): Result<Unit> =
        repository.login(email.trim(), password)
}

class RegisterUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): Result<Unit> =
        repository.register(email.trim(), password)
}

class LogoutUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.logout()
}

class ContinueAsGuestUseCase(private val repository: AuthRepository) {
    operator fun invoke() = repository.continueAsGuest()
}

class ObserveSessionUseCase(private val repository: AuthRepository) {
    operator fun invoke(): StateFlow<Session> = repository.session
}

class ShouldShowWelcomeUseCase(private val repository: AuthRepository) {
    operator fun invoke(): Boolean = repository.shouldShowWelcome()
}

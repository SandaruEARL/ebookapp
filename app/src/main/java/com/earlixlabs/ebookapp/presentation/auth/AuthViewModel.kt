package com.earlixlabs.ebookapp.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.earlixlabs.ebookapp.domain.usecase.ContinueAsGuestUseCase
import com.earlixlabs.ebookapp.domain.usecase.LoginUseCase
import com.earlixlabs.ebookapp.domain.usecase.RegisterUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthState(
    val isRegister: Boolean = false,
    val email: String = "",
    val password: String = "",
    val showPassword: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val done: Boolean = false, // navigate away once true
)

class AuthViewModel(
    private val login: LoginUseCase,
    private val register: RegisterUseCase,
    private val continueAsGuest: ContinueAsGuestUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun onEmailChange(value: String) = _state.update { it.copy(email = value, error = null) }
    fun onPasswordChange(value: String) = _state.update { it.copy(password = value, error = null) }
    fun togglePasswordVisible() = _state.update { it.copy(showPassword = !it.showPassword) }
    fun toggleMode() = _state.update { it.copy(isRegister = !it.isRegister, error = null) }

    fun submit() {
        val s = _state.value
        if (s.isLoading) return
        val email = s.email.trim()
        val problem = when {
            !EMAIL.matches(email) -> "Enter a valid email address."
            s.password.length < 8 -> "Password must be at least 8 characters."
            s.password.length > 72 -> "Password must be at most 72 characters."
            else -> null
        }
        if (problem != null) {
            _state.update { it.copy(error = problem) }
            return
        }

        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val result = if (s.isRegister) register(email, s.password) else login(email, s.password)
            result
                .onSuccess { _state.update { it.copy(isLoading = false, done = true) } }
                .onFailure { e -> _state.update { it.copy(isLoading = false, error = e.message) } }
        }
    }

    fun skipAsGuest() {
        continueAsGuest()
        _state.update { it.copy(done = true) }
    }

    private companion object {
        val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    }
}

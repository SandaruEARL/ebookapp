package com.earlixlabs.ebookapp.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.earlixlabs.ebookapp.domain.model.Session
import com.earlixlabs.ebookapp.domain.usecase.LogoutUseCase
import com.earlixlabs.ebookapp.domain.usecase.ObserveSessionUseCase
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Who is using the app right now (guest or signed in), and sign-out. */
class SessionViewModel(
    observeSession: ObserveSessionUseCase,
    private val logout: LogoutUseCase,
) : ViewModel() {

    val session: StateFlow<Session> = observeSession()

    fun signOut() {
        viewModelScope.launch { logout() }
    }
}

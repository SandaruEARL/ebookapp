package com.earlixlabs.ebookapp.domain.model

data class User(val id: Long, val email: String) {
    /** The backend has no name field yet, so the name is derived from the email: "john_doe@x.com" -> "John Doe". */
    val displayName: String
        get() = email.substringBefore('@')
            .split('.', '_', '-', '+')
            .filter { it.isNotBlank() }
            .joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }
            .ifBlank { email }
}

sealed interface Session {
    data object Guest : Session
    data class LoggedIn(val user: User) : Session
}

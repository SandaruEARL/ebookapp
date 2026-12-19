package com.earlixlabs.ebookapp.data.remote

import com.earlixlabs.ebookapp.domain.model.User

data class CredentialsDto(val email: String, val password: String)
data class RefreshRequestDto(val refreshToken: String)
data class TokenDto(val accessToken: String, val refreshToken: String)
data class UserDto(val id: Long, val email: String)

fun UserDto.toDomain() = User(id, email)

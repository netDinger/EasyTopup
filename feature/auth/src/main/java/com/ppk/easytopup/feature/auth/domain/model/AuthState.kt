package com.ppk.easytopup.feature.auth.domain.model

data class AuthUser(
    val id: String,
    val phoneNumber: String?,
    val username: String?,
)

sealed interface AuthState {
    data object Initializing : AuthState
    data class Authenticated(val user: AuthUser) : AuthState
    data object Unauthenticated : AuthState
}

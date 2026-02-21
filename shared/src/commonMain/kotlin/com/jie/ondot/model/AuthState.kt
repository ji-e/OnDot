package com.jie.ondot.model

sealed class AuthState {
    data object Loading : AuthState()
    data object Unauthenticated : AuthState()
    data class Authenticated(
        val uid: String,
        val hasName: Boolean = false,
    ) : AuthState()

    data class Error(val message: String) : AuthState()
}

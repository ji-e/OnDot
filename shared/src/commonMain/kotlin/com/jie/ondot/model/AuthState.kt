package com.jie.ondot.model

sealed class AuthState {
    data object Init : AuthState()
    data object Unauthenticated : AuthState()
    data class Authenticated(
        val uid: String,
        val hasName: Boolean = false,
    ) : AuthState()
}

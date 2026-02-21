package com.jie.ondot.feature.auth

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.base.UiSideEffect

sealed class AuthUiState : BaseUiState {
    data object Initial : AuthUiState()
    data object Login : AuthUiState()
    data object PhoneInput : AuthUiState()
    data class CodeInput(val verificationId: String) : AuthUiState()
    data class Authenticated(val uid: String) : AuthUiState()
    data object Loading : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

sealed interface AuthSideEffect : UiSideEffect {
    data object NavigateToJoin : AuthSideEffect
}

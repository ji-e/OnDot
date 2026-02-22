package com.jie.ondot.feature.auth

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.base.UiSideEffect

data class AuthUiState(
    val step: AuthStep = AuthStep.Initial,
    val phone: String = "",
    val verificationId: String = "",
    val uid: String = "",
    val codeInputError: String? = null,
) : BaseUiState {

    val dotCount = when (step) {
        AuthStep.PhoneInput -> 2
        AuthStep.CodeInput, AuthStep.Authenticated -> 3
        else -> 1
    }

    val showBackButton: Boolean
        get() = step in listOf(AuthStep.PhoneInput, AuthStep.CodeInput)
}

sealed interface AuthStep {
    data object Initial : AuthStep
    data object SignIn : AuthStep
    data object PhoneInput : AuthStep
    data object CodeInput : AuthStep
    data object NameInput : AuthStep
    data object Authenticated : AuthStep
}

sealed interface AuthSideEffect : UiSideEffect {
    data object ExitApp : AuthSideEffect
    data object NavigateToPair : AuthSideEffect
    data class NavigateToStatus(
        val partnerUid: String,
        val partnerName: String,
    ) : AuthSideEffect
}

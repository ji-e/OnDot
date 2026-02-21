package com.jie.ondot.feature.auth

import androidx.lifecycle.viewModelScope
import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.StatusRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val statusRepository: StatusRepository,
) : BaseViewModel<AuthUiState>() {
    val authState = authRepository.authState

    override val initialState: AuthUiState = AuthUiState.Initial

    init {
        viewModelScope.launch {
            delay(2000)
            if (container.uiState.value == AuthUiState.Initial) {
                reduceState { AuthUiState.Login }
            }
        }
    }

    fun sendCode(phoneNumber: String) {
        viewModelScope.launch {
            reduceState { AuthUiState.Loading }
            // 한국 번호 자동 포맷팅
            val formatted = formatKoreanNumber(phoneNumber)
            authRepository.sendVerificationCode(formatted)
                .onSuccess { verificationId ->
                    reduceState { AuthUiState.CodeInput(verificationId) }
                }
                .onFailure { e ->
                    reduceState { AuthUiState.Error(e.message ?: "코드 전송 실패") }
                }
        }
    }

    fun verifyCode(verificationId: String, code: String) {
        viewModelScope.launch {
            reduceState { AuthUiState.Loading }
            authRepository.verifyCode(verificationId, code)
                .onSuccess {
                    val uid = authRepository.getCurrentUid() ?: ""
                    reduceState { AuthUiState.Authenticated(uid) }
                    postSideEffect { AuthSideEffect.NavigateToJoin }

                    // FCM 토큰 저장
                    val token = statusRepository.getFcmToken()
                    if (token != null) {
                        statusRepository.saveFcmToken(token)
                    }
                }
                .onFailure { e ->
                    reduceState { AuthUiState.Error(e.message ?: "인증 실패") }
                }
        }
    }

    fun onBack() {
        val currentState = container.uiState.value
        when (currentState) {
            is AuthUiState.PhoneInput -> {
                reduceState { AuthUiState.Login }
            }

            is AuthUiState.CodeInput -> {
                reduceState { AuthUiState.PhoneInput }
            }

            is AuthUiState.Error -> {
                reduceState { AuthUiState.Login }
            }

            else -> { /* No back action for other states */
            }
        }
    }

    fun startLogin() {
        reduceState { AuthUiState.PhoneInput }
    }

    fun resetState() {
        reduceState { AuthUiState.Login }
    }

    private fun formatKoreanNumber(number: String): String {
        val digits = number.filter { it.isDigit() }
        return if (digits.startsWith("0")) "+82${digits.drop(1)}" else "+82$digits"
    }
}

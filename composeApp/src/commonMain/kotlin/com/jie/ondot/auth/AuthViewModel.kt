package com.jie.ondot.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jie.ondot.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    val authState = authRepository.authState

    // 인증 단계 관리
    sealed class UiState {
        data object PhoneInput : UiState()
        data class CodeInput(val verificationId: String) : UiState()
        data object Loading : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.PhoneInput)
    val uiState = _uiState.asStateFlow()

    fun sendCode(phoneNumber: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            // 한국 번호 자동 포맷팅
            val formatted = formatKoreanNumber(phoneNumber)
            authRepository.sendVerificationCode(formatted)
                .onSuccess { verificationId ->
                    _uiState.value = UiState.CodeInput(verificationId)
                }
                .onFailure { e ->
                    _uiState.value = UiState.Error(e.message ?: "코드 전송 실패")
                }
        }
    }

    fun verifyCode(verificationId: String, code: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            authRepository.verifyCode(verificationId, code)
                .onSuccess {
                    // 인증 성공 시 추가 작업이 필요할 수 있음

                }
                .onFailure { e ->
                    _uiState.value = UiState.Error(e.message ?: "인증 실패")
                }
        }
    }

    fun resetState() {
        _uiState.value = UiState.PhoneInput
    }

    private fun formatKoreanNumber(number: String): String {
        val digits = number.filter { it.isDigit() }
        return if (digits.startsWith("0")) "+82${digits.drop(1)}" else "+82$digits"
    }
}

package com.jie.ondot.feature.pair

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jie.ondot.repository.PairRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PairViewModel(
    private val pairRepository: PairRepository,
) : ViewModel() {

    val myPair = pairRepository.observeMyPair()

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState = _uiState.asStateFlow()

    private val _inviteCode = MutableStateFlow<String?>(null)
    val inviteCode = _inviteCode.asStateFlow()

    sealed class UiState {
        data object Idle : UiState()
        data object Loading : UiState()
        data object Success : UiState()
        data class Error(val message: String) : UiState()
    }

    fun createInvite() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            pairRepository.createInviteCode()
                .onSuccess { code ->
                    _inviteCode.value = code
                    _uiState.value = UiState.Idle
                }
                .onFailure {
                    _uiState.value = UiState.Error(it.message ?: "생성 실패")
                }
        }
    }

    fun acceptInvite(code: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            pairRepository.acceptInvite(code)
                .onSuccess { _uiState.value = UiState.Success }
                .onFailure { _uiState.value = UiState.Error(it.message ?: "연결 실패") }
        }
    }
}
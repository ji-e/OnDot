package com.jie.ondot.feature.join

import com.jie.ondot.base.BaseUiState

sealed class JoinUiState : BaseUiState {
    data object Initial : JoinUiState()
    data object Loading : JoinUiState()
    data object Success : JoinUiState()
    data class Error(val message: String) : JoinUiState()
}

package com.jie.ondot.feature.us

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.base.UiSideEffect

data class UsUiState(
    val isLoading: Boolean = false,
) : BaseUiState

sealed interface UsSideEffect : UiSideEffect {
}

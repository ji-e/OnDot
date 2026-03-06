package com.jie.ondot.feature.more

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.base.UiSideEffect

data class MoreUiState(
    val isLoading: Boolean = false,
) : BaseUiState

sealed interface MoreSideEffect : UiSideEffect {
    data object NavigateToSignIn : MoreSideEffect
}

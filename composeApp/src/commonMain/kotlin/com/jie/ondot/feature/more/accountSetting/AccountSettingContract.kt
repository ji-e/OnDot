package com.jie.ondot.feature.more.accountSetting

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.base.UiSideEffect

data class AccountSettingUiState(
    val isLoading: Boolean = false,
) : BaseUiState

sealed interface AccountSettingSideEffect : UiSideEffect {
    data object NavigateBack : AccountSettingSideEffect
}

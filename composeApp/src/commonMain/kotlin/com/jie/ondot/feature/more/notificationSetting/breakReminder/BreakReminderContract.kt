package com.jie.ondot.feature.more.notificationSetting.breakReminder

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.base.UiSideEffect
import com.jie.ondot.model.BreakReminderSetting

data class BreakReminderUiState(
    val settings: BreakReminderSetting? = null,
    val isLoading: Boolean = false,
) : BaseUiState

sealed interface BreakReminderSideEffect : UiSideEffect {
    data object NavigateBack : BreakReminderSideEffect
    data class ShowError(val message: String) : BreakReminderSideEffect
}

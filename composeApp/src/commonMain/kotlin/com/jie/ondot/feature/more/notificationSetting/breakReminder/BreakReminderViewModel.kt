package com.jie.ondot.feature.more.notificationSetting.breakReminder

import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.model.BreakReminderSetting

class BreakReminderViewModel : BaseViewModel<BreakReminderUiState>() {

    override val initialState: BreakReminderUiState = BreakReminderUiState()

    init {
        // TODO: Load settings from repository
        reduceState { state -> state.copy(settings = BreakReminderSetting()) }
    }

    fun navigateBack() {
        postSideEffect { BreakReminderSideEffect.NavigateBack }
    }

    fun updateSetting(
        enabled: Boolean,
        startDate: Long,
        endDate: Long,
    ) {
        val newSettings = BreakReminderSetting(
            enabled = enabled,
            startDate = startDate,
            endDate = endDate
        )
        // TODO: Save to repository
        reduceState { state -> state.copy(settings = newSettings) }
        navigateBack()
    }
}

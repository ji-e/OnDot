package com.jie.ondot.feature.more.notificationSetting.safetyNotificationSetting

import com.jie.ondot.base.BaseViewModel

class SafetyNotificationSettingViewModel : BaseViewModel<SafetyNotificationSettingUiState>() {

    override val initialState: SafetyNotificationSettingUiState = SafetyNotificationSettingUiState()

    fun navigateBack() {
        postSideEffect { SafetyNotificationSettingSideEffect.NavigateBack }
    }

    fun onSafetyNotificationToggle(enabled: Boolean) {
        reduceState { state ->
            state.copy(isSafetyNotificationEnabled = enabled)
        }
    }

    fun onMinutesSelected(minutes: Int) {
        reduceState { state ->
            state.copy(selectedMinutes = minutes)
        }
    }

    fun onGuardianInfoClick() {
        postSideEffect { SafetyNotificationSettingSideEffect.OpenContactPicker }
    }
}

package com.jie.ondot.feature.more.notificationSetting

import com.jie.ondot.base.BaseViewModel

class NotificationSettingViewModel : BaseViewModel<NotificationSettingUiState>() {

    override val initialState: NotificationSettingUiState = NotificationSettingUiState()

    fun navigateBack() {
        postSideEffect { NotificationSettingSideEffect.NavigateBack }
    }

    fun navigateToSafetyNotificationSetting() {
        postSideEffect { NotificationSettingSideEffect.NavigateToSafetyNotificationSetting }
    }

    fun navigateToDnDNotificationSetting() {
        postSideEffect { NotificationSettingSideEffect.NavigateToDnDNotificationSetting }
    }

    fun navigateToBreakReminder() {
        postSideEffect { NotificationSettingSideEffect.NavigateToBreakReminder }
    }
}

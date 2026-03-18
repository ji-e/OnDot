package com.jie.ondot.feature.more.notificationSetting

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.base.UiSideEffect

data class NotificationSettingUiState(
    val isLoading: Boolean = false,
    val isReliefNotificationEnabled: Boolean = true,
    val isDoNotDisturbEnabled: Boolean = false,
) : BaseUiState

sealed interface NotificationSettingSideEffect : UiSideEffect {
    data object NavigateBack : NotificationSettingSideEffect
    data object NavigateToSafetyNotificationSetting : NotificationSettingSideEffect
    data object NavigateToDnDNotificationSetting : NotificationSettingSideEffect
    data object NavigateToBreakReminder : NotificationSettingSideEffect
}

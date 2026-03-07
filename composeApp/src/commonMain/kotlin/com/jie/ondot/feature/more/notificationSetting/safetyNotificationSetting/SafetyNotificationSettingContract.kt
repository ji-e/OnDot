package com.jie.ondot.feature.more.notificationSetting.safetyNotificationSetting

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.base.UiSideEffect

data class SafetyNotificationSettingUiState(
    val isLoading: Boolean = false,
    val isSafetyNotificationEnabled: Boolean = true,
    val selectedMinutes: Int = 30,
    val guardianName: String = "김철수",
    val guardianPhoneNumber: String = "010-1234-5678"
) : BaseUiState

sealed interface SafetyNotificationSettingSideEffect : UiSideEffect {
    data object NavigateBack : SafetyNotificationSettingSideEffect
    data object OpenContactPicker : SafetyNotificationSettingSideEffect
}

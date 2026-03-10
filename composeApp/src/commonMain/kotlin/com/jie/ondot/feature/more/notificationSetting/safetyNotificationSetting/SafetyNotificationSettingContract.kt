package com.jie.ondot.feature.more.notificationSetting.safetyNotificationSetting

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.base.UiSideEffect
import com.jie.ondot.model.FamilyMember
import com.jie.ondot.model.SafetySetting

data class SafetyNotificationSettingUiState(
    val isLoading: Boolean = false,
    val familyId: String? = null,
    val myUid: String? = null,
    val members: List<FamilyMember> = emptyList(),
    val settings: Map<String, SafetySetting> = emptyMap(),
    val isUsagePermissionGranted: Boolean = true, // 안드로이드 사용 기록 접근 권한 여부
) : BaseUiState

sealed interface SafetyNotificationSettingSideEffect : UiSideEffect {
    data object NavigateBack : SafetyNotificationSettingSideEffect
    data class ShowError(val message: String) : SafetyNotificationSettingSideEffect
    data object OpenUsageSettings : SafetyNotificationSettingSideEffect
}

package com.jie.ondot.feature.more.notificationSetting.dndNotificationSetting

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.base.UiSideEffect
import com.jie.ondot.model.DnDNotificationSetting

data class DnDNotificationSettingUiState(
    val familyId: String? = null,
    val myUid: String? = null,
    val settings: DnDNotificationSetting? = null,
) : BaseUiState

sealed interface DnDNotificationSettingSideEffect : UiSideEffect {
    data object NavigateBack : DnDNotificationSettingSideEffect
    data class ShowError(val message: String) : DnDNotificationSettingSideEffect
}

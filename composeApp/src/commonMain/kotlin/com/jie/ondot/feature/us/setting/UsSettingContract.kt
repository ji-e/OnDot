package com.jie.ondot.feature.us.setting

import androidx.compose.ui.text.input.TextFieldValue
import com.jie.ondot.base.BaseUiState
import com.jie.ondot.base.UiSideEffect

data class UsSettingUiState(
    val name: TextFieldValue = TextFieldValue(),
    val initialName: String = "",
    val originName: String = "",
    val isMe: Boolean = false,
    val fromAccountSetting: Boolean = false,
) : BaseUiState {
    val isChanged: Boolean
        get() = name.text.isNotBlank() && name.text != initialName
}

sealed interface UsSettingSideEffect : UiSideEffect {
    data object Back : UsSettingSideEffect
    data object NavigateToInvite : UsSettingSideEffect
}

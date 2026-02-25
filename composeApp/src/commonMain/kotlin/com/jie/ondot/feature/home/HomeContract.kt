package com.jie.ondot.feature.home

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.base.UiSideEffect
import com.jie.ondot.model.Emoji
import com.jie.ondot.model.FamilyMember

data class HomeUiState(
    val statusEmoji: Emoji? = null,
    val emojiList: List<Emoji> = emptyList(),
    val familyMemberList: List<FamilyMember> = emptyList(),
    val partnerUid: String = "",
    val partnerName: String = "",
    val sendState: SendState = SendState.Idle,
) : BaseUiState

sealed interface SendState {
    data object Idle : SendState
    data object Success : SendState
}

sealed interface HomeSideEffect : UiSideEffect {
    data object NavigateToSignIn : HomeSideEffect
}

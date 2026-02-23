package com.jie.ondot.feature.pair

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.base.UiSideEffect

data class PairUiState(
    val pairSection: PairSection = PairSection.CreateInviteCode,
    val inviteCode: String? = null,
    val codeInputError: String? = null,
) : BaseUiState

sealed interface PairSection {
    data object CreateInviteCode: PairSection
    data object ReceivedInviteCode: PairSection
}

sealed interface PairSideEffect : UiSideEffect {
    data class NavigateToStatus(
        val partnerUid: String,
        val partnerName: String,
    ) : PairSideEffect
}

package com.jie.ondot.feature.invite

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.base.UiSideEffect
import com.jie.ondot.model.FamilyMember

data class InviteUiState(
    val inviteSection: InviteSection = InviteSection.CreateInviteCode,
    val inviteCode: String? = null,
    val codeInputError: String? = null,
    val members: List<FamilyMember> = emptyList(),
) : BaseUiState

sealed interface InviteSection {
    data object CreateInviteCode : InviteSection
    data object ReceivedInviteCode : InviteSection
}

sealed interface InviteSideEffect : UiSideEffect {
    data class NavigateToHome(
        val myUid: String,
    ) : InviteSideEffect
}

package com.jie.ondot.feature.more.memberManagement

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.base.UiSideEffect
import com.jie.ondot.model.FamilyMember

data class MemberManagementUiState(
    val isLoading: Boolean = false,
    val members: List<FamilyMember> = emptyList(),
    val inviteCode: String? = null,
    val isInviteDialogVisible: Boolean = false,
) : BaseUiState

sealed interface MemberManagementSideEffect : UiSideEffect {
    data object NavigateBack : MemberManagementSideEffect
}

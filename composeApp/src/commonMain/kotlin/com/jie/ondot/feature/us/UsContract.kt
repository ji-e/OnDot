package com.jie.ondot.feature.us

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.base.UiSideEffect
import com.jie.ondot.feature.us.component.DayAttendance
import com.jie.ondot.model.FamilyMember

data class UsUiState(
    val isLoading: Boolean = false,
    val familyCount: Int = 0,
    val weeklyAttendance: List<DayAttendance> = emptyList(),
    val familyMemberList: List<FamilyMember> = emptyList(),
    val inviteCode: String? = null,
    val isInviteCodeVisible: Boolean = false,
) : BaseUiState

sealed interface UsSideEffect : UiSideEffect {
}

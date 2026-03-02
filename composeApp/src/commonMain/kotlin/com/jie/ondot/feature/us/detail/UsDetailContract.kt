package com.jie.ondot.feature.us.detail

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.base.UiSideEffect
import com.jie.ondot.model.FamilyMember
import com.jie.ondot.model.Status

data class UsDetailUiState(
    val isLoading: Boolean = false,
    val member: FamilyMember? = null,
    val statusHistory: List<Status> = emptyList(),
) : BaseUiState

sealed interface UsDetailSideEffect : UiSideEffect {
    data object Back : UsDetailSideEffect
}

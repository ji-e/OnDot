package com.jie.ondot.feature.us.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.repository.FamilyRepository
import com.jie.ondot.repository.StatusRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class UsDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val familyRepository: FamilyRepository,
    private val statusRepository: StatusRepository,
) : BaseViewModel<UsDetailUiState>() {

    private val memberUid: String = checkNotNull(savedStateHandle["uid"])

    override val initialState: UsDetailUiState = UsDetailUiState()

    init {
        observeMemberDetail()
    }

    private fun observeMemberDetail() {
        viewModelScope.launch {
            combine(
                familyRepository.observeMembersStatus(listOf(memberUid), includeMe = true),
                statusRepository.observeMemberHistory(memberUid)
            ) { members, history ->
                val member = members.firstOrNull()
                member to history
            }.collectLatest { (member, history) ->
                reduceState { it.copy(member = member, statusHistory = history) }
            }
        }
    }
}

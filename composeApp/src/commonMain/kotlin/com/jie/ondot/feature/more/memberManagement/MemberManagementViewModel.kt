package com.jie.ondot.feature.more.memberManagement

import androidx.lifecycle.viewModelScope
import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.FamilyRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

class MemberManagementViewModel(
    private val familyRepository: FamilyRepository,
    private val authRepository: AuthRepository,
) : BaseViewModel<MemberManagementUiState>() {

    override val initialState: MemberManagementUiState = MemberManagementUiState()

    init {
        observeMembers()
    }

    private fun observeMembers() {
        val myUid = authRepository.getCurrentUid() ?: ""
        viewModelScope.launch {
            familyRepository.observeMyFamily().flatMapLatest { family ->
                if (family == null || family.members.isEmpty()) {
                    flowOf(emptyList())
                } else {
                    familyRepository.observeMembersStatus(family.members, includeMe = true)
                }
            }.collectLatest { members ->
                reduceState { state ->
                    state.copy(
                        members = members.map {
                            if (it.uid == myUid) it.copy(name = "${it.name} (나)") else it
                        }
                    )
                }
            }
        }
    }

    fun createInviteCode() {
        launchWithLoading {
            familyRepository.createInviteCode().handleResult { code ->
                reduceState { state ->
                    state.copy(
                        inviteCode = code,
                        isInviteDialogVisible = true
                    )
                }
            }
        }
    }

    fun hideInviteDialog() {
        reduceState { state ->
            state.copy(isInviteDialogVisible = false)
        }
    }

    fun leaveFamily() {
        launchWithLoading {
            familyRepository.leaveFamily().handleResult {
                postSideEffect { MemberManagementSideEffect.NavigateBack }
            }
        }
    }
    
    fun navigateBack() {
        postSideEffect { MemberManagementSideEffect.NavigateBack }
    }
}

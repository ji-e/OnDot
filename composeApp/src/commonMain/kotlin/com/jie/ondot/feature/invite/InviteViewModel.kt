package com.jie.ondot.feature.invite

import androidx.lifecycle.viewModelScope
import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.FamilyRepository
import com.jie.ondot.utils.default
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

class InviteViewModel(
    private val familyRepository: FamilyRepository,
    private val authRepository: AuthRepository,
) : BaseViewModel<InviteUiState>() {

    override val initialState: InviteUiState = InviteUiState()

    val myFamily = familyRepository.observeMyFamily()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        observePairStatus()
    }

    private fun observePairStatus() {
        myFamily.onEach { family ->
            if (family != null) {
                navigateToNextScreen(family.members)
            }
        }.launchIn(viewModelScope)
    }

    private suspend fun navigateToNextScreen(members: List<String>) {
        val uid = authRepository.getCurrentUid().default()
        postSideEffect {
            InviteSideEffect.NavigateToHome(uid)
        }
    }

    fun createInvite() {
        launchWithLoading {
            familyRepository.createInviteCode().handleResult { code ->
                reduceState { state ->
                    state.copy(inviteCode = code)
                }
            }
        }
    }

    fun joinFamily(code: String) {
        if (code.isBlank()) return
        launchWithLoading {
            familyRepository.joinFamily(code).handleResult(
                onError = {
                    reduceState { state ->
                        state.copy(codeInputError = it.message)
                    }
                }
            ) {
                // 연결 성공 시 observePairStatus에서 감지하여 이동
            }
        }
    }


    fun toggleInviteSection() {
        reduceState { state ->
            val nextSection =
                if (state.inviteSection == InviteSection.CreateInviteCode) InviteSection.ReceivedInviteCode
                else InviteSection.CreateInviteCode

            state.copy(
                inviteSection = nextSection,
                codeInputError = null
            )
        }
    }
}

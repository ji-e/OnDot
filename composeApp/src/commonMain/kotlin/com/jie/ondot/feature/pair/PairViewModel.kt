package com.jie.ondot.feature.pair

import androidx.lifecycle.viewModelScope
import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.FamilyRepository
import com.jie.ondot.utils.default
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

class PairViewModel(
    private val familyRepository: FamilyRepository,
    private val authRepository: AuthRepository,
) : BaseViewModel<PairUiState>() {

    override val initialState: PairUiState = PairUiState()

    private val myPair = familyRepository.observeMyFamily()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        observePairStatus()
    }

    private fun observePairStatus() {
        myPair.onEach { pair ->
            if (pair != null) {
                navigateToNextScreen(pair.members)
            }
        }.launchIn(viewModelScope)
    }

    private suspend fun navigateToNextScreen(members: List<String>) {
        val uid = authRepository.getCurrentUid().default()
        val partnerUid = members.firstOrNull { it != uid } ?: return

        familyRepository.getPartnerName(partnerUid).handleResult { partnerName ->
            postSideEffect {
                PairSideEffect.NavigateToStatus(
                    partnerUid = partnerUid,
                    partnerName = partnerName
                )
            }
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

    fun acceptInvite(code: String) {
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

    fun togglePairSection() {
        reduceState { state ->
            val nextSection =
                if (state.pairSection == PairSection.CreateInviteCode) PairSection.ReceivedInviteCode
                else PairSection.CreateInviteCode

            state.copy(
                pairSection = nextSection,
                codeInputError = null
            )
        }
    }
}
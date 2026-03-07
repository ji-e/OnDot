package com.jie.ondot.feature.more.accountSetting

import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.FamilyRepository
import com.jie.ondot.utils.default

class AccountSettingViewModel(
    private val authRepository: AuthRepository,
    private val familyRepository: FamilyRepository,
) : BaseViewModel<AccountSettingUiState>() {

    override val initialState: AccountSettingUiState = AccountSettingUiState()

    init {
        val uid = authRepository.getCurrentUid().default()
        reduceState { state ->
            state.copy(
                uid = uid
            )
        }
    }

    fun logout() {
        launchWithLoading {
            authRepository.signOut().handleResult {
                postSideEffect { AccountSettingSideEffect.NavigateToAuth }
            }
        }
    }

    fun deleteAccount() {
        launchWithLoading {
            // 1. 가족 그룹에서 먼저 탈퇴 처리 (가족 그룹이 없는 경우 에러 무시)
            familyRepository.leaveFamily()
            
            // 2. 계정 삭제 진행
            authRepository.deleteAccount().handleResult {
                postSideEffect { AccountSettingSideEffect.NavigateToAuth }
            }
        }
    }

    fun navigateBack() {
        postSideEffect { AccountSettingSideEffect.NavigateBack }
    }
}

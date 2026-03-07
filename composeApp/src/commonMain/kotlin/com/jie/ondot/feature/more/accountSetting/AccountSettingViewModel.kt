package com.jie.ondot.feature.more.accountSetting

import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.utils.default

class AccountSettingViewModel(
    private val authRepository: AuthRepository,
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
            authRepository.deleteAccount().handleResult {
                postSideEffect { AccountSettingSideEffect.NavigateToAuth }
            }
        }
    }

    fun navigateBack() {
        postSideEffect { AccountSettingSideEffect.NavigateBack }
    }
}

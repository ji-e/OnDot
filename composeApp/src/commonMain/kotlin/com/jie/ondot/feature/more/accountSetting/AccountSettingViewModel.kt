package com.jie.ondot.feature.more.accountSetting

import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.repository.AuthRepository

class AccountSettingViewModel(
    private val authRepository: AuthRepository,
) : BaseViewModel<AccountSettingUiState>() {

    override val initialState: AccountSettingUiState = AccountSettingUiState()

    fun logout() {
        launchWithLoading {
            authRepository.signOut().handleResult {
                postSideEffect { AccountSettingSideEffect.NavigateBack }
            }
        }
    }

    fun deleteAccount() {
        launchWithLoading {
            authRepository.deleteAccount().handleResult {
                postSideEffect { AccountSettingSideEffect.NavigateBack }
            }
        }
    }

    fun navigateBack() {
        postSideEffect { AccountSettingSideEffect.NavigateBack }
    }
}

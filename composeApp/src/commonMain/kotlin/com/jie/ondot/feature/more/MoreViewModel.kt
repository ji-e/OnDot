package com.jie.ondot.feature.more

import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.getPlatform
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.FamilyRepository

class MoreViewModel(
    private val authRepository: AuthRepository,
    private val familyRepository: FamilyRepository,
) : BaseViewModel<MoreUiState>() {

    override val initialState: MoreUiState = MoreUiState(
        appVersion = getPlatform().appVersion
    )

    fun logout() {
        launchWithLoading {
            authRepository.signOut()
            postSideEffect { MoreSideEffect.NavigateToSignIn }
        }
    }

    fun leaveFamily() {
        launchWithLoading {
            familyRepository.leaveFamily().handleResult {
                postSideEffect { MoreSideEffect.NavigateToSignIn }
            }
        }
    }
}

package com.jie.ondot.feature.more.policy

import com.jie.ondot.base.BaseViewModel

class PolicyViewModel : BaseViewModel<PolicyUiState>() {
    override val initialState: PolicyUiState = PolicyUiState()

    fun navigateBack() {
        postSideEffect { PolicySideEffect.NavigateBack }
    }
}

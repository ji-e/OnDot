package com.jie.ondot.feature.more.notice

import com.jie.ondot.base.BaseViewModel

class NoticeViewModel : BaseViewModel<NoticeUiState>() {
    override val initialState: NoticeUiState = NoticeUiState()

    fun navigateBack() {
        postSideEffect { NoticeSideEffect.NavigateBack }
    }
}

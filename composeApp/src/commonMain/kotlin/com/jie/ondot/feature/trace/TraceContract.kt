package com.jie.ondot.feature.trace

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.base.UiSideEffect
import com.jie.ondot.model.Status

data class TraceUiState(
    val historyList: List<Status> = emptyList(),
) : BaseUiState

sealed interface TraceSideEffect : UiSideEffect {
}

package com.jie.ondot.feature.trace

import androidx.lifecycle.viewModelScope
import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.repository.StatusRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TraceViewModel(
    private val statusRepository: StatusRepository,
) : BaseViewModel<TraceUiState>() {

    override val initialState: TraceUiState = TraceUiState()

    init {
        observeHistory()
    }

    private fun observeHistory() {
        viewModelScope.launch {
            statusRepository.observeMyHistory().collectLatest { history ->
                reduceState { state ->
                    state.copy(historyList = history)
                }
            }
        }
    }
}

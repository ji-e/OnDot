package com.jie.ondot.feature.join

import androidx.lifecycle.viewModelScope
import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.repository.UserRepository
import kotlinx.coroutines.launch


class JoinViewModel(
    private val userRepository: UserRepository,
) : BaseViewModel<JoinUiState>() {

    override val initialState: JoinUiState = JoinUiState.Initial

    fun saveName(uid: String, name: String) {
        if (name.isBlank()) {
            reduceState { JoinUiState.Error("이름을 입력해주세요") }
            return
        }

        viewModelScope.launch {
            reduceState { JoinUiState.Loading }

            userRepository.saveName(uid, name.trim())
                .onSuccess {
                    reduceState { JoinUiState.Success }
                }
                .onFailure { e ->
                    reduceState { JoinUiState.Error(e.message ?: "저장 실패") }
                }
        }
    }

    fun resetError() {
        reduceState { JoinUiState.Initial }
    }
}

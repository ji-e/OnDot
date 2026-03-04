package com.jie.ondot.feature.us.setting

import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.SavedStateHandle
import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.UserRepository
import com.jie.ondot.utils.default

class UsSettingViewModel(
    savedStateHandle: SavedStateHandle,
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
) : BaseViewModel<UsSettingUiState>() {

    private val targetUid: String = savedStateHandle["uid"] ?: ""
    private val myUid: String = authRepository.getCurrentUid() ?: ""

    override val initialState: UsSettingUiState = UsSettingUiState()

    init {
        loadNickname()
    }

    private fun loadNickname() {
        if (myUid.isBlank() || targetUid.isBlank()) return

        launchWithLoading {
            val nickname = userRepository.getNickname(myUid, targetUid).getOrNull()
            val originName = userRepository.getName(targetUid).getOrNull().default()
            val finalName = if (!nickname.isNullOrBlank()) {
                nickname
            } else {
                originName
            }

            reduceState {
                it.copy(
                    name = TextFieldValue(finalName),
                    initialName = finalName,
                    originName = originName,
                )
            }
        }
    }

    fun onNameChange(newName: TextFieldValue) {
        reduceState { it.copy(name = newName) }
    }

    fun saveNickname() {
        if (myUid.isBlank() || targetUid.isBlank()) return
        val currentNickname = container.uiState.value.name.text
        if (currentNickname.isBlank()) return

        launchWithLoading {
            userRepository.saveNickname(myUid, targetUid, currentNickname).handleResult {
                postSideEffect { UsSettingSideEffect.Back }
            }
        }
    }
}

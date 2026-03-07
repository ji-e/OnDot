package com.jie.ondot.feature.us.setting

import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.SavedStateHandle
import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.FamilyRepository
import com.jie.ondot.repository.UserRepository
import com.jie.ondot.utils.default

class UsSettingViewModel(
    savedStateHandle: SavedStateHandle,
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
    private val familyRepository: FamilyRepository,
) : BaseViewModel<UsSettingUiState>() {

    private val targetUid: String = savedStateHandle["uid"] ?: ""
    private val fromAccountSetting: Boolean = savedStateHandle["fromAccountSetting"] ?: false
    private val myUid: String = authRepository.getCurrentUid() ?: ""

    override val initialState: UsSettingUiState = UsSettingUiState(
        fromAccountSetting = fromAccountSetting
    )

    init {
        loadNickname()
    }

    private fun loadNickname() {
        if (myUid.isBlank() || targetUid.isBlank()) return

        launchWithLoading {
            val nickname = userRepository.getNickname(myUid, targetUid).getOrNull()
            val originName = userRepository.getName(targetUid).getOrNull().default()
            val isMe = targetUid == myUid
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
                    isMe = isMe
                )
            }
        }
    }

    fun onNameChange(newName: TextFieldValue) {
        reduceState { it.copy(name = newName) }
    }

    fun saveNickname() {
        if (myUid.isBlank() || targetUid.isBlank()) return
        val currentNickname = currentNickname
        if (currentNickname.isBlank()) return

        launchWithLoading {
            userRepository.saveNickname(myUid, targetUid, currentNickname).handleResult {
                postSideEffect { UsSettingSideEffect.Back }
            }
        }
    }

    private val currentNickname: String
        get() = container.uiState.value.name.text

    fun leaveFamily() {
        launchWithLoading {
            familyRepository.leaveFamily().handleResult {
                postSideEffect { UsSettingSideEffect.NavigateToInvite }
            }
        }
    }
}

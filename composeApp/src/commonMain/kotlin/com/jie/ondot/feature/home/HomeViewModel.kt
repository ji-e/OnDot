package com.jie.ondot.feature.home

import androidx.lifecycle.viewModelScope
import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.model.Emoji
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.FamilyRepository
import com.jie.ondot.repository.StatusRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HomeViewModel(
    private val statusRepository: StatusRepository,
    private val authRepository: AuthRepository,
    private val familyRepository: FamilyRepository,
) : BaseViewModel<HomeUiState>() {

    override val initialState: HomeUiState = HomeUiState()

    init {
        getEmojiList()
        observeFamilyInfo()
    }

    fun updateStatusEmoji(emoji: Emoji) {
        reduceState { state ->
            state.copy(statusEmoji = emoji)
        }

        sendStatus(emoji.emoji)
    }

    private fun sendStatus(emoji: String) {
        launchWithLoading {
            statusRepository.sendStatus(emoji).handleResult {
                showSnackbar("전송되었습니다.")

                reduceState {
                    it.copy(
                        message = "오늘도 따뜻한 점을 찍었어요.",
                        sendState = SendState.Success
                    )
                }
                // 3초 후 Idle로 복구
                delay(3000)
                reduceState { it.copy(sendState = SendState.Idle) }
            }
        }
    }

    fun logout() {
        launchWithLoading {
            authRepository.signOut()
            postSideEffect { HomeSideEffect.NavigateToSignIn }
        }
    }

    private fun getEmojiList() {
        launchWithLoading {
            statusRepository.getEmojiList().handleResult { emojiList ->
                reduceState { state ->
                    state.copy(emojiList = emojiList)
                }
            }
        }
    }

    private fun observeFamilyInfo() {
        viewModelScope.launch {
            familyRepository.observeMyFamily().collectLatest { family ->
                family?.let {
                    observeMembersStatus(it.members)
                }
            }
        }
    }

    private fun observeMembersStatus(memberUids: List<String>) {
        viewModelScope.launch {
            familyRepository.observeMembersStatus(memberUids)
                .collect { memberList ->
                    reduceState { state ->
                        state.copy(familyMemberList = memberList)
                    }
                }
        }
    }

    fun leaveFamily() {
        launchWithLoading {
            familyRepository.leaveFamily().handleResult {
                postSideEffect { HomeSideEffect.NavigateToSignIn }
            }
        }
    }
}

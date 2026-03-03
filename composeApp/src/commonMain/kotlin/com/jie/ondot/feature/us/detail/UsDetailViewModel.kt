package com.jie.ondot.feature.us.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.model.Emoji
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.FamilyRepository
import com.jie.ondot.repository.StatusRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class UsDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val familyRepository: FamilyRepository,
    private val statusRepository: StatusRepository,
    private val authRepository: AuthRepository,
) : BaseViewModel<UsDetailUiState>() {

    private val memberUid: String = checkNotNull(savedStateHandle["uid"])

    override val initialState: UsDetailUiState = UsDetailUiState()

    init {
        checkIfMe()
        observeMemberDetail()
        getEmojiList()
    }

    private fun checkIfMe() {
        val currentUid = authRepository.getCurrentUid()
        reduceState { it.copy(isMe = currentUid == memberUid) }
    }

    private fun observeMemberDetail() {
        viewModelScope.launch {
            combine(
                familyRepository.observeMembersStatus(listOf(memberUid), includeMe = true),
                statusRepository.observeMemberHistory(memberUid)
            ) { members, history ->
                val member = members.firstOrNull()
                member to history
            }.collectLatest { (member, history) ->
                reduceState { it.copy(member = member, statusHistory = history) }
            }
        }
    }

    private fun getEmojiList() {
        launchWithLoading {
            statusRepository.getEmojiList().handleResult { emojiList ->
                reduceState { it.copy(emojiList = emojiList) }
            }
        }
    }

    fun sendStatus(emoji: Emoji) {
        launchWithLoading {
            statusRepository.sendStatus(emoji).handleResult {
                showSnackbar("전송되었습니다.")
            }
        }
    }
}

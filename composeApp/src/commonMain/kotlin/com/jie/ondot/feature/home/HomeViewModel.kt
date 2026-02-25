package com.jie.ondot.feature.home

import androidx.lifecycle.viewModelScope
import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.model.Emoji
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.FamilyRepository
import com.jie.ondot.repository.StatusRepository
import io.github.aakira.napier.Napier
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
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

    private val _sendState = MutableStateFlow<HomeViewModel.SendState>(SendState.Idle)
    val sendState = _sendState.asStateFlow()

    sealed class SendState {
        data object Idle : HomeViewModel.SendState()
        data object Loading : HomeViewModel.SendState()
        data object Success : HomeViewModel.SendState()
        data class Error(val message: String) : HomeViewModel.SendState()
    }

    fun sendStatus(emoji: String = "alive") {
        viewModelScope.launch {
            _sendState.value = SendState.Loading
            statusRepository.sendStatus(emoji)
                .onSuccess {
                    _sendState.value = SendState.Success
                    // 3초 후 Idle로
                    delay(3000)
                    _sendState.value = SendState.Idle
                }
                .onFailure {
                    _sendState.value = SendState.Error(it.message ?: "전송 실패")
                }
        }
    }

    fun observePartner(partnerUid: String) =
        statusRepository.observePartnerStatus(partnerUid)

    fun logout() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }
    
    private fun getEmojiList() {
        launchWithLoading {
            statusRepository.getEmojiList().handleResult { emojiList ->
                Napier.e(emojiList.toString())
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
                    Napier.e(memberList.size.toString())
                    Napier.e(memberList.toString())
                    reduceState { state ->
                        state.copy(familyMemberList = memberList)
                    }
                }
        }
    }


    fun leaveFamily() {
        launchWithLoading {
            familyRepository.leaveFamily().handleResult {
                // 나가기 성공 시 처리
            }
        }
    }
}

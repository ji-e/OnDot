package com.jie.ondot.status

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.StatusRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class StatusViewModel(
    private val statusRepository: StatusRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {


    private val _sendState = MutableStateFlow<SendState>(SendState.Idle)
    val sendState = _sendState.asStateFlow()

    sealed class SendState {
        data object Idle : SendState()
        data object Loading : SendState()
        data object Success : SendState()
        data class Error(val message: String) : SendState()
    }

    fun sendStatus(emoji: String = "alive") {
        viewModelScope.launch {
            _sendState.value = SendState.Loading
            statusRepository.sendStatus(emoji)
                .onSuccess {
                    _sendState.value = SendState.Success
                    // 3초 후 Idle로
                    kotlinx.coroutines.delay(3000)
                    _sendState.value = SendState.Idle
                }
                .onFailure {
                    _sendState.value = SendState.Error(it.message ?: "전송 실패")
                }
        }
    }

    fun observePartner(partnerUid: String) =
        statusRepository.observePartnerStatus(partnerUid)

    fun logout(){
        viewModelScope.launch {
            authRepository.signOut()
        }
    }
}

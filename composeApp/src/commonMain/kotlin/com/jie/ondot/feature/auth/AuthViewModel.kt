package com.jie.ondot.feature.auth

import androidx.lifecycle.viewModelScope
import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.model.AuthState
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.PairRepository
import com.jie.ondot.repository.StatusRepository
import com.jie.ondot.repository.UserRepository
import com.jie.ondot.usecase.CheckAuthStateUseCase
import com.jie.ondot.utils.default
import io.github.aakira.napier.Napier
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val statusRepository: StatusRepository,
    private val pairRepository: PairRepository,
    private val userRepository: UserRepository,
    private val checkAuthStateUseCase: CheckAuthStateUseCase,
) : BaseViewModel<AuthUiState>() {

    override val initialState: AuthUiState = AuthUiState()

    private val myPair = pairRepository.observeMyPair()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(500), null)

    init {
        checkInitialStatus()
    }

    private fun checkInitialStatus() {
        launchWithLoading(shouldHideKeyboard = false) {
            val authStatus = checkAuthStateUseCase()
            // 최소 스플래시 노출 시간 보장
            delay(1500)

            Napier.e(authStatus.toString())

            when (authStatus) {
                is AuthState.Authenticated -> {
                    handleAuthenticatedUser(authStatus.uid, authStatus.hasName)
                }

                else -> {
                    reduceState { state ->
                        state.copy(step = AuthStep.SignIn)
                    }
                }
            }
        }
    }

    private suspend fun handleAuthenticatedUser(uid: String, hasName: Boolean) {
        if (hasName) {
            navigateToNextScreen(uid)
        } else {
            reduceState { state ->
                state.copy(
                    step = AuthStep.NameInput,
                    uid = uid
                )
            }
        }
    }

    private suspend fun navigateToNextScreen(uid: String) {
        val currentPair = myPair.first()
        val partnerUid = currentPair?.members?.firstOrNull { it != uid }

        if (currentPair == null || partnerUid == null) {
            postSideEffect { AuthSideEffect.NavigateToPair }
            return
        }

        pairRepository.getPartnerName(partnerUid).handleResult(
            onError = { postSideEffect { AuthSideEffect.NavigateToPair } }
        ) { partnerName ->
            postSideEffect {
                AuthSideEffect.NavigateToStatus(
                    partnerUid = partnerUid,
                    partnerName = partnerName
                )
            }
        }
    }

    fun changeToPhoneInputSection() {
        reduceState { state ->
            state.copy(
                step = AuthStep.PhoneInput,
                phone = ""
            )
        }
    }

    fun sendCode(phoneNumber: String) {
        if (phoneNumber.isBlank()) return

        launchWithLoading {
            val formattedPhoneNumber = formatKoreanNumber(phoneNumber)
            authRepository.sendVerificationCode(formattedPhoneNumber)
                .handleResult { verificationId ->
                    reduceState { state ->
                        state.copy(
                            step = AuthStep.CodeInput,
                            verificationId = if (verificationId == "AUTO_VERIFIED") "" else verificationId,
                            phone = phoneNumber,
                            codeInputError = null
                        )
                    }
                }
        }
    }

    fun verifyCode(verificationId: String, code: String) {
        if (code.isBlank()) return

        launchWithLoading {
            authRepository.verifyCode(verificationId, code).handleResult(
                onError = {
                    reduceState { state ->
                        state.copy(codeInputError = "인증 코드가 일치하지 않습니다.")
                    }
                }
            ) {
                val uid = authRepository.getCurrentUid().default()
                statusRepository.getFcmToken()?.let { token ->
                    statusRepository.saveFcmToken(token)
                }

                val authStatus = checkAuthStateUseCase()
                val hasName = (authStatus as? AuthState.Authenticated)?.hasName.default()
                handleAuthenticatedUser(uid, hasName)
            }
        }
    }

    fun clearCodeError() {
        reduceState { state ->
            state.copy(codeInputError = null)
        }
    }

    fun saveName(name: String) {
        if (name.isBlank()) return

        launchWithLoading {
            val uid = container.uiState.value.uid
            userRepository.saveName(uid, name.trim()).handleResult {
                navigateToNextScreen(uid)
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()

            reduceState { state ->
                state.copy(
                    step = AuthStep.Initial,
                    uid = "",
                    phone = "",
                    verificationId = "",
                    codeInputError = null
                )
            }
            delay(900)
            showLoading(true)
            delay(800)

            reduceState { state ->
                state.copy(step = AuthStep.SignIn)
            }
            showLoading(false)
        }
    }

    fun handleBack() {
        val currentState = container.uiState.value
        if (currentState.showBackButton) {
            reduceState {
                when (it.step) {
                    AuthStep.PhoneInput -> it.copy(step = AuthStep.SignIn)
                    AuthStep.CodeInput -> it.copy(step = AuthStep.PhoneInput)
                    else -> it
                }
            }
        } else {
            postSideEffect { AuthSideEffect.ExitApp }
        }
    }

    private fun formatKoreanNumber(number: String): String {
        val digits = number.filter { it.isDigit() }
        return if (digits.startsWith("0")) "+82${digits.drop(1)}" else "+82$digits"
    }
}

package com.jie.ondot.repository

import cocoapods.FirebaseAuth.FIRAuth
import cocoapods.FirebaseAuth.FIRPhoneAuthProvider
import com.jie.ondot.model.AuthState
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSUserDefaults
import kotlin.coroutines.resume

@OptIn(ExperimentalForeignApi::class)
class AuthRepositoryImpl(
    private val userRepository: UserRepository
) : AuthRepository {
    private val auth by lazy { FIRAuth.auth() }
    private val provider by lazy { FIRPhoneAuthProvider.provider() }
    private val repositoryScope = CoroutineScope(Dispatchers.Main)

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        checkInitialAuthState()
    }

    private fun checkInitialAuthState() {
        val currentUser = auth.currentUser()
        if (currentUser != null) {
            val uid = currentUser.uid()
            repositoryScope.launch {
                val hasName = userRepository.hasName(uid)
                _authState.value = AuthState.Authenticated(
                    uid = uid,
                    hasName = hasName
                )
            }
        } else {
            _authState.value = AuthState.Unauthenticated
        }
    }

    override suspend fun sendVerificationCode(
        phoneNumber: String,
    ): Result<String> = suspendCancellableCoroutine { cont ->

        provider.verifyPhoneNumber(
            phoneNumber = phoneNumber,
            UIDelegate = null
        ) { verificationId, error ->
            if (error != null) {
                cont.resume(Result.failure(Exception(error.localizedDescription)))
            } else if (verificationId != null) {
                NSUserDefaults.standardUserDefaults.setObject(
                    verificationId,
                    forKey = "authVerificationID"
                )
                cont.resume(Result.success(verificationId))
            } else {
                cont.resume(Result.failure(Exception("verificationId 없음")))
            }
        }
    }

    override suspend fun verifyCode(
        verificationId: String,
        code: String,
    ): Result<Unit> = suspendCancellableCoroutine { cont ->

        val credential = provider
            .credentialWithVerificationID(verificationId, verificationCode = code)

        auth.signInWithCredential(credential) { result, error ->
            if (error != null) {
                val errorMsg = error.localizedDescription
                _authState.value = AuthState.Error(errorMsg)
                cont.resume(Result.failure(Exception(errorMsg)))
            } else {
                val uid = result?.user()?.uid() ?: ""
                
                repositoryScope.launch {
                    val hasName = userRepository.hasName(uid)
                    _authState.value = AuthState.Authenticated(
                        uid = uid,
                        hasName = hasName
                    )
                    cont.resume(Result.success(Unit))
                }
            }
        }
    }

    override suspend fun signOut() {
        try {
            auth.signOut(null)
            _authState.value = AuthState.Unauthenticated
        } catch (e: Exception) {
            _authState.value = AuthState.Error(e.message ?: "로그아웃 실패")
        }
    }

    override fun getCurrentUid(): String? = auth.currentUser()?.uid()
}

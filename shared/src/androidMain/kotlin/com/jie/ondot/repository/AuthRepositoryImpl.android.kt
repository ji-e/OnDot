package com.jie.ondot.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.jie.ondot.model.AuthState
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class AuthRepositoryImpl(
    private val activity: android.app.Activity,
    private val userRepository: UserRepository,
) : AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val repositoryScope = CoroutineScope(Dispatchers.Main)

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        checkInitialAuthState()
    }

    private fun checkInitialAuthState() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            repositoryScope.launch {
                val hasName = userRepository.hasName(currentUser.uid)
                _authState.value = AuthState.Authenticated(
                    uid = currentUser.uid,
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
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, java.util.concurrent.TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    signInWithCredential(credential)
                }

                override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
                    cont.resume(Result.failure(e))
                }

                override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                    cont.resume(Result.success(verificationId))
                }
            }).build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    override suspend fun verifyCode(
        verificationId: String,
        code: String,
    ): Result<Unit> = suspendCancellableCoroutine { cont ->
        val credential = PhoneAuthProvider.getCredential(verificationId, code)
        signInWithCredential(credential, cont)
    }

    private fun signInWithCredential(
        credential: PhoneAuthCredential,
        cont: CancellableContinuation<Result<Unit>>? = null,
    ) {
        auth.signInWithCredential(credential)
            .addOnSuccessListener { result ->
                val uid = auth.currentUser?.uid ?: ""
                
                repositoryScope.launch {
                    val hasName = userRepository.hasName(uid)
                    _authState.value = AuthState.Authenticated(
                        uid = uid,
                        hasName = hasName
                    )
                    cont?.resume(Result.success(Unit))
                }
            }
            .addOnFailureListener { e ->
                _authState.value = AuthState.Error(e.message ?: "인증 실패")
                cont?.resume(Result.failure(e))
            }
    }

    override suspend fun signOut() {
        auth.signOut()
        _authState.value = AuthState.Unauthenticated
    }

    override fun getCurrentUid() = auth.currentUser?.uid
}

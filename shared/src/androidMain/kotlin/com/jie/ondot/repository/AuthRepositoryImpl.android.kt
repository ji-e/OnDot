package com.jie.ondot.repository

import com.jie.ondot.model.AuthState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.coroutines.resume

class AuthRepositoryImpl(
    private val activity: android.app.Activity,
) : AuthRepository {

    private val auth = com.google.firebase.auth.FirebaseAuth.getInstance()

    private val _authState = kotlinx.coroutines.flow.MutableStateFlow<AuthState>(
        if (auth.currentUser != null)
            AuthState.Authenticated(auth.currentUser!!.uid)
        else
            AuthState.Unauthenticated
    )
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    override suspend fun sendVerificationCode(
        phoneNumber: String,
    ): Result<String> = kotlinx.coroutines.suspendCancellableCoroutine { cont ->

        val options = com.google.firebase.auth.PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)          // +82 형식
            .setTimeout(60L, java.util.concurrent.TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(object :
                com.google.firebase.auth.PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                override fun onVerificationCompleted(
                    credential: com.google.firebase.auth.PhoneAuthCredential,
                ) {
                    // 자동 인증 (Android만 가능)
                    signInWithCredential(credential)
                }

                override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
                    cont.resume(Result.failure(e))
                }

                override fun onCodeSent(
                    verificationId: String,
                    token: com.google.firebase.auth.PhoneAuthProvider.ForceResendingToken,
                ) {
                    cont.resume(Result.success(verificationId))
                }
            }).build()

        com.google.firebase.auth.PhoneAuthProvider.verifyPhoneNumber(options)
    }

    override suspend fun verifyCode(
        verificationId: String,
        code: String,
    ): Result<Unit> = kotlinx.coroutines.suspendCancellableCoroutine { cont ->
        val credential = com.google.firebase.auth.PhoneAuthProvider
            .getCredential(verificationId, code)
        signInWithCredential(credential, cont)
    }

    private fun signInWithCredential(
        credential: com.google.firebase.auth.PhoneAuthCredential,
        cont: kotlinx.coroutines.CancellableContinuation<Result<Unit>>? = null,
    ) {
        auth.signInWithCredential(credential)
            .addOnSuccessListener {
                _authState.value = AuthState.Authenticated(auth.currentUser!!.uid)
                cont?.resume(Result.success(Unit))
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

package com.jie.ondot.repository

import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.jie.ondot.model.AuthState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class AuthRepositoryImpl(
    private val activity: android.app.Activity,
    private val userRepository: UserRepository,
) : BaseRepository(), AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override val authState: StateFlow<AuthState> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            // launch를 통해 비동기로 처리하여 Listener가 차단되지 않도록 함
            repositoryScope.launch {
                if (user == null) {
                    trySend(AuthState.Unauthenticated)
                } else {
                    val hasName = userRepository.hasName(user.uid)
                    trySend(AuthState.Authenticated(uid = user.uid, hasName = hasName))
                }
            }
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.stateIn(
        scope = repositoryScope,
        started = SharingStarted.WhileSubscribed(500),
        initialValue = AuthState.Init
    )

    override suspend fun sendVerificationCode(
        phoneNumber: String,
    ): Result<String> = safeCallbackCall(
        callName = "sendVerificationCode",
        "phoneNumber" to phoneNumber
    ) { cont ->
        val alreadyResumed = AtomicBoolean(false)
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                if (alreadyResumed.compareAndSet(false, true)) {
                    repositoryScope.launch {
                        try {
                            auth.signInWithCredential(credential).await()
                            if (cont.isActive) cont.resume("AUTO_VERIFIED")
                        } catch (e: Exception) {
                            if (cont.isActive) cont.resumeWithException(e)
                        }
                    }
                }
            }

            override fun onVerificationFailed(e: FirebaseException) {
                if (alreadyResumed.compareAndSet(false, true)) {
                    if (cont.isActive) cont.resumeWithException(e)
                }
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken,
            ) {
                if (alreadyResumed.compareAndSet(false, true)) {
                    if (cont.isActive) cont.resume(verificationId)
                }
            }
        }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    override suspend fun verifyCode(
        verificationId: String,
        code: String,
    ): Result<Unit> = safeSuspendCall(
        callName = "verifyCode",
        "verificationId" to verificationId,
        "code" to code
    ) {
        val credential = PhoneAuthProvider.getCredential(verificationId, code)
        auth.signInWithCredential(credential).await()
        Unit
    }

    override suspend fun signOut(): Result<Unit> = safeSuspendCall("signOut") {
        auth.signOut()
    }

    override suspend fun deleteAccount(): Result<Unit> = safeSuspendCall("deleteAccount") {
        auth.currentUser?.delete()?.await()
        Unit
    }

    override fun getCurrentUid(): String? = auth.currentUser?.uid
}

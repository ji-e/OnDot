package com.jie.ondot.repository

import cocoapods.FirebaseAuth.FIRAuth
import cocoapods.FirebaseAuth.FIRPhoneAuthProvider
import cocoapods.FirebaseAuth.FIRUser
import com.jie.ondot.model.AuthState
import com.jie.ondot.utils.default
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import platform.Foundation.NSUserDefaults
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@OptIn(ExperimentalForeignApi::class)
class AuthRepositoryImpl(
    private val userRepository: UserRepository,
) : BaseRepository(), AuthRepository {

    private val auth by lazy { FIRAuth.auth() }
    private val provider by lazy { FIRPhoneAuthProvider.provider() }
    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override val authState: StateFlow<AuthState> = callbackFlow {
        val handle = auth.addAuthStateDidChangeListener { _, user: FIRUser? ->
            repositoryScope.launch {
                if (user == null) {
                    trySend(AuthState.Unauthenticated)
                } else {
                    val uid = user.uid().default()
                    val hasName = userRepository.hasName(uid)
                    trySend(AuthState.Authenticated(uid = uid, hasName = hasName))
                }
            }
        }
        awaitClose { auth.removeAuthStateDidChangeListener(handle) }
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
        provider.verifyPhoneNumber(
            phoneNumber = phoneNumber,
            UIDelegate = null
        ) { verificationId, error ->
            if (error != null) {
                if (cont.isActive) cont.resumeWithException(Exception(error.localizedDescription))
            } else if (verificationId != null) {
                NSUserDefaults.standardUserDefaults.setObject(
                    verificationId,
                    forKey = "authVerificationID"
                )
                if (cont.isActive) cont.resume(verificationId)
            } else {
                if (cont.isActive) cont.resumeWithException(Exception("verificationId is null"))
            }
        }
    }

    override suspend fun verifyCode(
        verificationId: String,
        code: String,
    ): Result<Unit> = safeCallbackCall(
        callName = "verifyCode",
        "verificationId" to verificationId,
        "code" to code
    ) { cont ->
        val credential = provider.credentialWithVerificationID(
            verificationId,
            verificationCode = code
        )

        auth.signInWithCredential(credential) { _, error ->
            if (error != null) {
                if (cont.isActive) cont.resumeWithException(Exception(error.localizedDescription))
            } else {
                if (cont.isActive) cont.resume(Unit)
            }
        }
    }

    override suspend fun signOut(): Result<Unit> = safeSuspendCall("signOut") {
        auth.signOut(null)
    }

    override suspend fun deleteAccount(): Result<Unit> = safeCallbackCall("deleteAccount") { cont ->
        auth.currentUser()?.deleteWithCompletion { error ->
            if (error != null) {
                if (cont.isActive) cont.resumeWithException(Exception(error.localizedDescription))
            } else {
                if (cont.isActive) cont.resume(Unit)
            }
        }
    }

    override fun getCurrentUid(): String? = auth.currentUser()?.uid()
}

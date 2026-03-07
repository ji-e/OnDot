package com.jie.ondot.repository

import com.jie.ondot.model.AuthState
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val authState: Flow<AuthState>

    // 1단계: 번호 입력 → 인증 코드 발송
    suspend fun sendVerificationCode(phoneNumber: String): Result<String>

    // 2단계: 코드 입력 → 로그인 완료
    suspend fun verifyCode(verificationId: String, code: String): Result<Unit>

    suspend fun signOut(): Result<Unit>

    suspend fun deleteAccount(): Result<Unit>

    fun getCurrentUid(): String?
}

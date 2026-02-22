package com.jie.ondot.usecase

import com.jie.ondot.model.AuthState
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.UserRepository

class CheckAuthStateUseCase(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
) {
    suspend operator fun invoke(): AuthState {
        val uid = authRepository.getCurrentUid()
        return if (uid != null) {
            val hasName = userRepository.hasName(uid)
            AuthState.Authenticated(
                uid = uid,
                hasName = hasName
            )
        } else {
            AuthState.Unauthenticated
        }
    }
}

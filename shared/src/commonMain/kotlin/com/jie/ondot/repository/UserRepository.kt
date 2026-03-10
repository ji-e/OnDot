package com.jie.ondot.repository

import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun saveName(uid: String, name: String): Result<Unit>
    suspend fun getName(uid: String): Result<String?>
    suspend fun hasName(uid: String): Boolean
    // 닉네임 추가
    suspend fun saveNickname(myUid: String, targetUid: String, nickname: String): Result<Unit>
    suspend fun getNickname(myUid: String, targetUid: String): Result<String?>
    fun observeNicknames(myUid: String): Flow<Map<String, String>>  // uid → 닉네임

    // 마지막 폰 사용 시간 업데이트
    suspend fun updateLastPhoneUsedAt(uid: String, lastUsedAt: Long): Result<Unit>
}
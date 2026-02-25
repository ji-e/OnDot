package com.jie.ondot.repository

import com.jie.ondot.model.Emoji
import com.jie.ondot.model.Status
import kotlinx.coroutines.flow.Flow

interface StatusRepository {
    // 내 상태 전송
    suspend fun sendStatus(emoji: String): Result<Unit>

    // 상대방 최신 상태 구독 (실시간)
    fun observePartnerStatus(partnerUid: String): Flow<Status?>

    fun observeMyHistory(): Flow<List<Status>>

    fun observeMemberHistory(uid: String): Flow<List<Status>>

    // FCM 토큰 저장
    suspend fun saveFcmToken(token: String): Result<Unit>
    
    // FCM 토큰 가져오기
    suspend fun getFcmToken(): String?

    suspend fun getEmojiList(): Result<List<Emoji>>
}

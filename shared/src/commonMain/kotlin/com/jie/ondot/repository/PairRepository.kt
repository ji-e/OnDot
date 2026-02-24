package com.jie.ondot.repository

import com.jie.ondot.model.Family
import kotlinx.coroutines.flow.Flow

interface PairRepository {
    // 초대 코드 생성
    suspend fun createInviteCode(): Result<String>

    // 초대 코드로 연결
    suspend fun acceptInvite(code: String): Result<Unit>

    // 현재 연결된 pair 구독
    fun observeMyFamily(): Flow<Family?>

    // 상대방 이름 가져오기
    suspend fun getPartnerName(partnerUid: String): Result<String>
}
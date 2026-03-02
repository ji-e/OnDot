package com.jie.ondot.repository

import com.jie.ondot.model.Family
import com.jie.ondot.model.FamilyMember
import kotlinx.coroutines.flow.Flow

interface FamilyRepository {
    // 초대 코드 생성
    suspend fun createInviteCode(): Result<String>

    // 초대 코드로 연결
    suspend fun joinFamily(code: String): Result<Unit>

    // 현재 연결된 pair 구독
    fun observeMyFamily(): Flow<Family?>

    // 가족 전체 멤버 상태 구독
    // includeMe: true이면 나를 포함한 모든 멤버 정보를, false이면 나를 제외한 다른 멤버들의 정보만 가져옴
    fun observeMembersStatus(
        memberUids: List<String>,
        includeMe: Boolean = false,
    ): Flow<List<FamilyMember>>

    // family 나가기
    suspend fun leaveFamily(): Result<Unit>
}
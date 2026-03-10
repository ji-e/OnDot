package com.jie.ondot.repository

import com.jie.ondot.model.SafetySetting
import kotlinx.coroutines.flow.Flow

interface SafetySettingsRepository {
    // 특정 멤버에 대한 안심 알림 설정
    suspend fun setSafetySetting(
        familyId: String,
        myUid: String,
        targetUid: String,
        enabled: Boolean,
        thresholdHours: Int
    ): Result<Unit>

    // 내가 설정한 안심 알림 목록 구독
    fun observeMySafetySettings(
        familyId: String,
        myUid: String
    ): Flow<Map<String, SafetySetting>>
}
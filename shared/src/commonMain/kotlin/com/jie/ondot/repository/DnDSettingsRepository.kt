package com.jie.ondot.repository

import com.jie.ondot.model.DnDNotificationSetting
import kotlinx.coroutines.flow.Flow

interface DnDSettingsRepository {
    suspend fun setDnDSetting(
        familyId: String,
        myUid: String,
        enabled: Boolean,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        days: List<Int>
    ): Result<Unit>

    fun observeDnDSetting(
        familyId: String,
        myUid: String
    ): Flow<DnDNotificationSetting?>
}

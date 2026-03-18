package com.jie.ondot.repository

import com.jie.ondot.model.BreakReminderSetting
import kotlinx.coroutines.flow.Flow

interface BreakReminderRepository {
    suspend fun setBreakReminderSetting(
        familyId: String,
        myUid: String,
        enabled: Boolean,
        startDate: Long,
        endDate: Long
    ): Result<Unit>

    fun observeBreakReminderSetting(
        familyId: String,
        myUid: String
    ): Flow<BreakReminderSetting?>
}

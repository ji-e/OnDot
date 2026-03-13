package com.jie.ondot.model

import kotlinx.serialization.Serializable
import kotlin.time.Clock

@Serializable
data class BreakReminderSetting(
    val enabled: Boolean = false,
    val startDate: Long = Clock.System.now().toEpochMilliseconds(),
    val endDate: Long = Clock.System.now().toEpochMilliseconds(),
)

package com.jie.ondot.model

import kotlinx.serialization.Serializable

@Serializable
data class DnDNotificationSetting(
    val enabled: Boolean = false,
    val startHour: Int = 22,
    val startMinute: Int = 0,
    val endHour: Int = 7,
    val endMinute: Int = 0,
    val days: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7) // 1: Monday, 7: Sunday
)

package com.jie.ondot.model

import kotlinx.serialization.Serializable

@Serializable
data class Family(
    val familyId: String = "",
    val name: String = "",
    val members: List<String> = emptyList(),
    val alertHours: Int = 24,
    val createdAt: Long = 0L,
)

@Serializable
data class FamilyMember(
    val uid: String = "",
    val name: String = "",
    val status: Status? = null,
    val lastSeen: Long = 0L,
    val breakReminderSetting: BreakReminderSetting? = null
)
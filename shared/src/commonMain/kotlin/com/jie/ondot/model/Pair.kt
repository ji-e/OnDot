package com.jie.ondot.model

import kotlinx.serialization.Serializable

@Serializable
data class Pair(
    val pairId: String = "",
    val members: List<String> = emptyList(),
    val alertHours: Int = 24,
    val createdAt: Long = 0L,
)
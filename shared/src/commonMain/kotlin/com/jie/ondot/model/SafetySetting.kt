package com.jie.ondot.model

data class SafetySetting(
    val targetUid: String = "",
    val enabled: Boolean = false,
    val thresholdHours: Int = 12
)
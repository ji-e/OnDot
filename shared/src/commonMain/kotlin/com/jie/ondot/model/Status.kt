package com.jie.ondot.model

import kotlinx.serialization.Serializable

enum class StatusEmoji(val value: String, val label: String) {
    ALIVE("alive", "살아있어요"),
    GOOD("good", "😊 괜찮아요"),
    NEUTRAL("neutral", "😐 그냥 그래요"),
    TIRED("tired", "😴 피곤해요"),
    SICK("sick", "🤒 아파요"),
    MISS("miss", "❤️ 보고 싶어요")
}

@Serializable
data class Status(
    val uid: String = "",
    val emoji: String = StatusEmoji.ALIVE.value,
    val sentAt: Long = 0L,
    val seenAt: Long? = null,
)
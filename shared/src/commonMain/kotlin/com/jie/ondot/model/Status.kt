package com.jie.ondot.model

import kotlinx.serialization.Serializable

enum class StatusEmoji(val value: String, val emoji: String, val label: String) {
    ALIVE(
        value = "alive",
        emoji = "●",
        label = "나 잘 있어요"
    ),
    GOOD(
        value = "good",
        emoji = "😊",
        label = "괜찮아요"
    ),
    NEUTRAL(
        value = "neutral",
        emoji = "😐",
        label = "그냥 그래요"
    ),
    TIRED(
        value = "tired",
        emoji = "😴",
        label = "피곤해요"
    ),
    SICK(
        value = "sick",
        emoji = "🤒",
        label = "아파요"
    ),
    MISS(
        value = "miss",
        emoji = "❤️",
        label = "보고 싶어요"
    );

    companion object {
        val emojiItems = values().toList().map {
            Emoji(
                value = it.value,
                emoji = it.emoji,
                label = it.label
            )
        }
    }
}

@Serializable
data class Status(
    val uid: String = "",
    val emoji: String = StatusEmoji.ALIVE.value,
    val sentAt: Long = 0L,
    val seenAt: Long? = null,
)
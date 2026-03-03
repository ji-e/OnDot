package com.jie.ondot.feature.us.detail

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.base.UiSideEffect
import com.jie.ondot.model.Emoji
import com.jie.ondot.model.FamilyMember
import com.jie.ondot.model.Status
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

data class UsDetailUiState(
    val isLoading: Boolean = false,
    val member: FamilyMember? = null,
    val statusHistory: List<Status> = emptyList(),
    val emojiList: List<Emoji> = emptyList(),
    val isMe: Boolean = false,
) : BaseUiState {
    val displayName: String
        get() = if (isMe) "나" else member?.name ?: ""

    val todayStatus: Status?
        get() {
            val systemTZ = TimeZone.currentSystemDefault()
            val today = Clock.System.now().toLocalDateTime(systemTZ).date
            return statusHistory.firstOrNull { status ->
                status.sentAt?.let { sentAt ->
                    Instant.fromEpochMilliseconds(sentAt).toLocalDateTime(systemTZ).date == today
                } ?: false
            }
        }
}

sealed interface UsDetailSideEffect : UiSideEffect {
    data object Back : UsDetailSideEffect
}

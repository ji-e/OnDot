package com.jie.ondot.feature.us.detail.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jie.ondot.component.ODText
import com.jie.ondot.model.Status
import com.jie.ondot.theme.OnDotTheme
import com.jie.ondot.theme.gangwonFontFamily
import com.jie.ondot.utils.default
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

@Composable
fun UsDetailHeader(
    modifier: Modifier = Modifier,
    status: Status?,
    isMe: Boolean = false,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (status == null) {
            EmptyStatus(isMe = isMe)
        } else {
            ExistStatus(status = status)
        }
    }
}

@Composable
private fun ExistStatus(
    status: Status,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ODText(
            text = status.emoji.default(),
            style = MaterialTheme.typography.displayMedium,
            fontFamily = gangwonFontFamily(),
        )
        ODText(
            text = status.emojiLabel.default(),
            style = MaterialTheme.typography.titleMedium,
            fontSize = 20.sp,
            fontFamily = gangwonFontFamily(),
            fontWeight = FontWeight.SemiBold,
        )
        ODText(
            text = formatDateTime(status.sentAt.default()),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

private fun formatDateTime(sentAt: Long): String {
    if (sentAt == 0L) return ""
    val now = Clock.System.now()
    val instant = Instant.fromEpochMilliseconds(sentAt)
    val duration = now - instant
    val minutes = duration.inWholeMinutes

    val relativeTime = when {
        minutes < 1 -> "방금 전"
        minutes < 60 -> "${minutes}분 전"
        minutes < 1440 -> "${minutes / 60}시간 전"
        else -> "${minutes / 1440}일 전"
    }

    val dt = instant.toLocalDateTime(TimeZone.currentSystemDefault())
    val month = dt.month.number
    val day = dt.day
    val hour = dt.hour.toString().padStart(2, '0')
    val minute = dt.minute.toString().padStart(2, '0')

    return "${month}월 ${day}일 $hour:$minute ($relativeTime)"
}

@Composable
private fun EmptyStatus(isMe: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ODText(
            text = if (isMe) "아직 온점을 보내지 않았어요." else "아직 소식이 없어요.",
            style = MaterialTheme.typography.titleMedium,
            fontSize = 20.sp,
            fontFamily = gangwonFontFamily(),
            fontWeight = FontWeight.SemiBold,
        )
        ODText(
            text = if (isMe) "오늘 하루는 어떠신가요?" else "온점을 보내볼까요?",
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = gangwonFontFamily(),
        )
    }
}

@Preview
@Composable
private fun UsDetailHeaderWithExistStatusPreview() {
    OnDotTheme {
        UsDetailHeader(
            status = Status(
                emoji = "😊",
                emojiLabel = "나 잘 있어요",
                sentAt = Clock.System.now().toEpochMilliseconds()
            )
        )
    }
}

@Preview
@Composable
private fun UsDetailHeaderWithEmptyStatusPreview() {
    OnDotTheme {
        UsDetailHeader(status = null)
    }
}

@Preview
@Composable
private fun UsDetailHeaderWithMeEmptyStatusPreview() {
    OnDotTheme {
        UsDetailHeader(status = null, isMe = true)
    }
}

package com.jie.ondot.feature.us.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jie.ondot.component.ODText
import com.jie.ondot.model.Status
import com.jie.ondot.theme.ColorBackground
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.OnDotTheme
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.Instant

@Composable
fun ThisWeekStatus(
    modifier: Modifier = Modifier,
    weeklyStatus: List<Status>,
) {
    val dayStatuses = remember(weeklyStatus) {
        val timeZone = TimeZone.currentSystemDefault()
        val today = Clock.System.todayIn(timeZone)

        val statusMap = weeklyStatus.associateBy { status ->
            status.sentAt?.let {
                Instant.fromEpochMilliseconds(it).toLocalDateTime(timeZone).date
            }
        }

        (6 downTo 0).map { daysAgo ->
            val date = today.minus(daysAgo, DateTimeUnit.DAY)
            val isToday = daysAgo == 0
            val statusForDay = statusMap[date]

            val dayOfWeekLabel = if (isToday) "오늘" else date.dayOfWeek.toKorean()

            DayStatus(
                dayOfWeekLabel = dayOfWeekLabel,
                emoji = statusForDay?.emoji,
                isToday = isToday,
                dateKey = date.toString()
            )
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(ColorBackground.Background_600)
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        dayStatuses.forEach { dayStatus ->
            key(dayStatus.dateKey) {
                DayStatusItem(
                    modifier = Modifier.weight(1f),
                    dayStatus = dayStatus
                )
            }
        }
    }
}

@Composable
private fun DayStatusItem(
    dayStatus: DayStatus,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (dayStatus.isToday) ColorBackground.Background_400 else Color.Transparent)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ODText(
            text = dayStatus.dayOfWeekLabel,
            color = if (dayStatus.isToday) ColorGray.Gray_700 else ColorGray.Gray_500,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (dayStatus.isToday) FontWeight.SemiBold else FontWeight.Medium
        )

        Box(
            modifier = Modifier.size(28.dp),
            contentAlignment = Alignment.Center
        ) {
            if (dayStatus.emoji != null) {
                ODText(
                    text = dayStatus.emoji,
                    fontSize = 20.sp
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(ColorGray.Gray_400, CircleShape)
                )
            }
        }
    }
}

private data class DayStatus(
    val dayOfWeekLabel: String,
    val emoji: String?,
    val isToday: Boolean,
    val dateKey: String,
)

private fun DayOfWeek.toKorean(): String = when (this) {
    DayOfWeek.MONDAY -> "월"
    DayOfWeek.TUESDAY -> "화"
    DayOfWeek.WEDNESDAY -> "수"
    DayOfWeek.THURSDAY -> "목"
    DayOfWeek.FRIDAY -> "금"
    DayOfWeek.SATURDAY -> "토"
    DayOfWeek.SUNDAY -> "일"
}

@Preview
@Composable
private fun ThisWeekStatusPreview() {
    val now = Clock.System.now().toEpochMilliseconds()
    val timeZone = TimeZone.currentSystemDefault()
    val twoDaysAgo = Clock.System.now().minus(2, DateTimeUnit.DAY, timeZone)
        .toEpochMilliseconds()

    OnDotTheme {
        ThisWeekStatus(
            weeklyStatus = listOf(
                Status(emoji = "😊", sentAt = now),
                Status(emoji = "😴", sentAt = twoDaysAgo)
            )
        )
    }
}

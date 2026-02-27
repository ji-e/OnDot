package com.jie.ondot.feature.trace.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODIconButton
import com.jie.ondot.component.ODText
import com.jie.ondot.model.Status
import com.jie.ondot.theme.OnDotTheme
import com.jie.ondot.theme.gangwonFontFamily
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import ondot.composeapp.generated.resources.Res
import ondot.composeapp.generated.resources.ic_arrow_left
import ondot.composeapp.generated.resources.ic_arrow_right
import kotlin.time.Clock
import kotlin.time.Instant


@Composable
fun TraceHeader(
    modifier: Modifier = Modifier,
    currentMonth: LocalDate,
    historyList: List<Status> = emptyList(),
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
) {
    val streakDays = calculateStreak(historyList)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ODIconButton(
            iconRes = Res.drawable.ic_arrow_left,
            onClick = onPrevMonth,
            modifier = Modifier.size(32.dp)
        )
        ODText(
            text = "${currentMonth.year}년 ${currentMonth.month.number}월",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        ODIconButton(
            iconRes = Res.drawable.ic_arrow_right,
            onClick = onNextMonth,
            modifier = Modifier.size(32.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        if (streakDays > 0) {
            ODText(
                text = "${streakDays}일째 온점 찍는 중",
                style = MaterialTheme.typography.titleMedium,
                fontFamily = gangwonFontFamily(),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun calculateStreak(historyList: List<Status>): Int {
    if (historyList.isEmpty()) return 0

    val timeZone = TimeZone.currentSystemDefault()
    val today = Clock.System.todayIn(timeZone)

    // emoji가 있는 날짜들만 추출 (중복 제거)
    val dateSet = historyList.filter { it.emoji.isNullOrBlank().not() }.mapNotNull { status ->
        status.sentAt?.let {
            Instant.fromEpochMilliseconds(it)
                .toLocalDateTime(timeZone)
                .date
        }
    }.toSet()

    if (dateSet.isEmpty()) return 0

    var streak = 0
    // 오늘 찍었으면 오늘부터, 안 찍었으면 어제부터 거슬러 올라감
    var checkDate = if (dateSet.contains(today)) today else today.minus(1, DateTimeUnit.DAY)

    while (dateSet.contains(checkDate)) {
        streak++
        checkDate = checkDate.minus(1, DateTimeUnit.DAY)
    }

    return streak
}

@Preview
@Composable
private fun TraceHeaderPreview() {
    val timeZone = TimeZone.currentSystemDefault()
    val today = Clock.System.todayIn(timeZone)
    val now = today.atStartOfDayIn(timeZone)

    val historyList = listOf(
        Status(emoji = "😊", sentAt = now.toEpochMilliseconds()),
        Status(
            emoji = "😊",
            sentAt = now.minus(1, DateTimeUnit.DAY, timeZone).toEpochMilliseconds()
        ),
        Status(
            emoji = "😊",
            sentAt = now.minus(2, DateTimeUnit.DAY, timeZone).toEpochMilliseconds()
        )
    )

    OnDotTheme {
        TraceHeader(
            currentMonth = today,
            historyList = historyList,
            onPrevMonth = {},
            onNextMonth = {}
        )
    }
}
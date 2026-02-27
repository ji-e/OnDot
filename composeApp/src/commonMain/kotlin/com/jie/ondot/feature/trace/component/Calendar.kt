package com.jie.ondot.feature.trace.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.jie.ondot.component.ODText
import com.jie.ondot.model.Status
import com.jie.ondot.theme.ColorBackground
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
import com.jie.ondot.utils.default
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.Instant

@Composable
fun Calendar(
    modifier: Modifier = Modifier,
    currentMonth: LocalDate,
    historyList: List<Status> = emptyList(),
    selectedDate: LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault()),
    onDateSelected: (LocalDate) -> Unit = {},
) {
    val daysInMonth = currentMonth.month.numberOfDays(currentMonth.year)
    val firstDayOfMonth = LocalDate(currentMonth.year, currentMonth.month, 1)
    val firstDayOfWeek = firstDayOfMonth.dayOfWeek.isoDayNumber // 1 (Mon) to 7 (Sun)

    // 일요일을 첫 번째 열(인덱스 0)로 배치하기 위한 오프셋 설정
    val startOffset = if (firstDayOfWeek == 7) 0 else firstDayOfWeek

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(320.dp)
            .padding(horizontal = 16.dp)
    ) {
        // Weekdays
        WeekdaysHeader()

        Spacer(modifier = Modifier.height(8.dp))

        // Days Grid
        CalendarGrid(
            modifier = Modifier.weight(1f),
            currentMonth = currentMonth,
            startOffset = startOffset,
            daysInMonth = daysInMonth,
            selectedDate = selectedDate,
            historyList = historyList,
            onDateSelected = onDateSelected
        )
    }
}

@Composable
fun WeekdaysHeader() {
    val weekdays = listOf("일", "월", "화", "수", "목", "금", "토")
    Row(modifier = Modifier.fillMaxWidth()) {
        weekdays.forEach { day ->
            ODText(
                text = day,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall,
                color = ColorGray.Gray_500,
                fontWeight = FontWeight.Medium

            )
        }
    }
}

@Composable
fun CalendarGrid(
    modifier: Modifier = Modifier,
    currentMonth: LocalDate,
    startOffset: Int,
    daysInMonth: Int,
    selectedDate: LocalDate,
    historyList: List<Status>,
    onDateSelected: (LocalDate) -> Unit,
) {
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
    val totalCells = startOffset + daysInMonth
    val rowCount = (totalCells + 6) / 7
    val displayRows = maxOf(5, rowCount)
    val firstDayOfMonth = LocalDate(currentMonth.year, currentMonth.month, 1)

    Column(modifier = modifier) {
        for (row in 0 until displayRows) {
            Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
                for (col in 0 until 7) {
                    val index = row * 7 + col
                    val date = firstDayOfMonth.plus(index - startOffset, DateTimeUnit.DAY)
                    val isCurrentMonth = date.month == currentMonth.month

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        val isSelected = date == selectedDate
                        val isToday = date == today

                        val statusForDate = historyList.find { status ->
                            status.sentAt?.let { timestamp ->
                                Instant.fromEpochMilliseconds(timestamp)
                                    .toLocalDateTime(TimeZone.currentSystemDefault())
                                    .date == date
                            } ?: false
                        }

                        DayItem(
                            dayNumber = date.dayOfMonth,
                            isSelected = isSelected,
                            isToday = isToday,
                            isCurrentMonth = isCurrentMonth,
                            emoji = statusForDate?.emoji,
                            onClick = { onDateSelected(date) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DayItem(
    dayNumber: Int,
    isSelected: Boolean,
    isToday: Boolean,
    isCurrentMonth: Boolean = true,
    emoji: String? = null,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected && isCurrentMonth) ColorBackground.Background_600 else Color.Transparent)
            .clickable(
                enabled = isCurrentMonth,
                onClick = onClick,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ODText(
                text = dayNumber.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    isToday -> Color.White
                    !isCurrentMonth -> ColorGray.Gray_300
                    else -> ColorGray.Gray_700
                },
                fontWeight = if (isSelected || isToday) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier
                    .background(
                        color = if (isToday) ColorPrimary.Primary_700 else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emoji.default(),
                    style = TextStyle(
                        fontSize = TextUnit.Unspecified,
                        lineHeight = 1.em,
                        textAlign = TextAlign.Center,
                        color = if (isCurrentMonth) Color.Unspecified else ColorGray.Gray_300
                    ),
                    maxLines = 1,
                    softWrap = false,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = 8.sp,
                        maxFontSize = 32.sp,
                        stepSize = 1.sp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .alpha(if (isCurrentMonth) 1f else 0.3f)
                )
            }
        }
    }
}

// Extension to get number of days in month for kotlinx.datetime.Month
fun Month.numberOfDays(year: Int): Int {
    return when (this) {
        Month.FEBRUARY -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
        Month.APRIL, Month.JUNE, Month.SEPTEMBER, Month.NOVEMBER -> 30
        else -> 31
    }
}

@Preview
@Composable
fun CalendarPreview() {
    val timeZone = TimeZone.currentSystemDefault()
    val previewMonth = LocalDate(2026, 5, 1)
    val now = previewMonth.atStartOfDayIn(timeZone)
    val historyList = listOf(
        Status(emoji = "😊", sentAt = now.toEpochMilliseconds()),
        Status(
            emoji = "😴",
            sentAt = now.minus(1, DateTimeUnit.DAY, timeZone).toEpochMilliseconds()
        ),
        Status(
            emoji = "🤒",
            sentAt = now.minus(3, DateTimeUnit.DAY, timeZone).toEpochMilliseconds()
        ),
        Status(
            emoji = "•",
            sentAt = now.minus(5, DateTimeUnit.DAY, timeZone).toEpochMilliseconds()
        )

    )

    MaterialTheme {
        Box(modifier = Modifier.background(Color.White)) {
            Calendar(
                currentMonth = previewMonth,
                historyList = historyList,
                selectedDate = previewMonth
            )
        }
    }
}

package com.jie.ondot.feature.more.notificationSetting.breakReminder.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODText
import com.jie.ondot.theme.ColorBackground
import com.jie.ondot.theme.ColorGray
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

@Composable
fun BreakReminderDate(
    modifier: Modifier = Modifier,
    enabled: Boolean,
    startDate: Long,
    endDate: Long,
) {
    val startLocalDate = Instant.fromEpochMilliseconds(startDate)
        .toLocalDateTime(TimeZone.currentSystemDefault()).date
    val endLocalDate = Instant.fromEpochMilliseconds(endDate)
        .toLocalDateTime(TimeZone.currentSystemDefault()).date

    AnimatedVisibility(
        modifier = modifier.fillMaxWidth(),
        visible = enabled,
        label = "BreakReminderDateVisibility"
    ) {
        Column {
            ODText(
                text = "휴식 기간",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
            Spacer(Modifier.height(4.dp))

            ODText(
                text = "${formatDateDescription(startLocalDate)} ~ ${
                    formatDateDescription(
                        endLocalDate
                    )
                } 동안 알림을 받지 않아요.",
                style = MaterialTheme.typography.labelSmall,
                color = ColorGray.Gray_500,
                modifier = Modifier.padding(horizontal = 32.dp)
            )

            Spacer(Modifier.height(16.dp))

            DateRow(
                label = "시작",
                date = startLocalDate,
            )

            Spacer(Modifier.height(4.dp))

            DateRow(
                label = "종료",
                date = endLocalDate,
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DateRow(
    label: String,
    date: LocalDate,
) {
    Row(
        modifier = Modifier
            .padding(horizontal = 32.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(ColorBackground.Background_400)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ODText(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        ODText(
            text = "${date.year}. ${
                date.monthNumber.toString().padStart(2, '0')
            }. ${date.dayOfMonth.toString().padStart(2, '0')}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(end = 8.dp)
        )
    }
}

private fun formatDateDescription(date: LocalDate): String {
    return "${date.year}년 ${date.monthNumber}월 ${date.dayOfMonth}일"
}

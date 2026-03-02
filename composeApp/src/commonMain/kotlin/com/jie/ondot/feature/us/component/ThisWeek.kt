package com.jie.ondot.feature.us.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODText
import com.jie.ondot.theme.ColorBackground
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
import com.jie.ondot.theme.OnDotTheme

data class DayAttendance(
    val dayOfWeek: String,
    val count: Int,
)

@Composable
fun ThisWeek(
    modifier: Modifier = Modifier,
    totalFamilyCount: Int,
    weeklyAttendance: List<DayAttendance>,
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(ColorBackground.Background_600)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            weeklyAttendance.forEach { attendance ->
                DayAttendanceItem(
                    attendance = attendance,
                    totalFamilyCount = totalFamilyCount
                )
            }
        }
    }
}

@Composable
private fun DayAttendanceItem(
    attendance: DayAttendance,
    totalFamilyCount: Int,
) {
    val isToday = remember(attendance.dayOfWeek) { attendance.dayOfWeek == "오늘" }

    val attendanceInfo = remember(attendance.count, totalFamilyCount) {
        val count = attendance.count
        val hasNoAttendance = count == 0
        val isFullAttendance = totalFamilyCount in 1..count

        val minDotSize = 8f
        val maxDotSize = 20f
        val progress = (count.toFloat() / totalFamilyCount.coerceAtLeast(1)).coerceAtMost(1f)
        val dotSize = (minDotSize + (progress * (maxDotSize - minDotSize))).dp

        AttendanceInfo(hasNoAttendance, isFullAttendance, dotSize)
    }

    Column(
        modifier = Modifier
            .width(44.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(if (isToday) ColorBackground.Background_400 else ColorBackground.Background_600)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ODText(
            text = attendance.dayOfWeek,
            color = if (isToday) ColorGray.Gray_700 else ColorGray.Gray_500,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Medium
        )

        Box(
            modifier = Modifier.size(28.dp),
            contentAlignment = Alignment.Center
        ) {
            if (attendanceInfo.hasNoAttendance) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(ColorGray.Gray_400, CircleShape)
                )
            } else {
                if (attendanceInfo.isFullAttendance) {
                    Box(
                        modifier = Modifier
                            .size(attendanceInfo.dotSize + 6.dp)
                            .background(ColorPrimary.Primary_700.copy(alpha = 0.24f), CircleShape)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(attendanceInfo.dotSize)
                        .background(ColorPrimary.Primary_700, CircleShape)
                )
            }
        }

        ODText(
            text = attendance.count.toString(),
            color = if (attendanceInfo.hasNoAttendance) ColorGray.Gray_400 else ColorGray.Gray_700,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

private data class AttendanceInfo(
    val hasNoAttendance: Boolean,
    val isFullAttendance: Boolean,
    val dotSize: androidx.compose.ui.unit.Dp,
)

@Preview
@Composable
private fun ThisWeekPreview() {
    OnDotTheme {
        ThisWeek(
            modifier = Modifier.padding(20.dp),
            totalFamilyCount = 3,
            weeklyAttendance = listOf(
                DayAttendance("토", 0),
                DayAttendance("일", 1),
                DayAttendance("월", 2),
                DayAttendance("화", 3),
                DayAttendance("수", 0),
                DayAttendance("목", 1),
                DayAttendance("오늘", 2)
            )
        )
    }
}

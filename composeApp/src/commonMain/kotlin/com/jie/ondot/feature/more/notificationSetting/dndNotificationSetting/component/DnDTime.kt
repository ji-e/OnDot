package com.jie.ondot.feature.more.notificationSetting.dndNotificationSetting.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODText
import com.jie.ondot.model.DnDNotificationSetting
import com.jie.ondot.theme.ColorBackground
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
import com.jie.ondot.utils.default
import ondot.composeapp.generated.resources.Res
import ondot.composeapp.generated.resources.ic_keyboard_arrow_right
import org.jetbrains.compose.resources.painterResource

private val QuickTimeOptions = listOf(
    "취침" to DnDNotificationSetting(
        startHour = 22,
        startMinute = 0,
        endHour = 7,
        endMinute = 0,
    ),
    "업무" to DnDNotificationSetting(
        startHour = 9,
        startMinute = 0,
        endHour = 18,
        endMinute = 0,
    ),
    "오전" to DnDNotificationSetting(
        startHour = 0,
        startMinute = 0,
        endHour = 12,
        endMinute = 0,
    ),
    "오후" to DnDNotificationSetting(
        startHour = 12,
        startMinute = 0,
        endHour = 23,
        endMinute = 59,
    ),
)
private val ItemShape = RoundedCornerShape(8.dp)

private val Days = listOf(
    1 to "월",
    2 to "화",
    3 to "수",
    4 to "목",
    5 to "금",
    6 to "토",
    7 to "일"
)

@Composable
fun DnDTime(
    modifier: Modifier = Modifier,
    setting: DnDNotificationSetting?,
    onTimeClick: (isStart: Boolean) -> Unit,
    onQuickTimeClick: (DnDNotificationSetting) -> Unit,
    onDaysChange: (List<Int>) -> Unit,
) {
    val startHour = setting?.startHour ?: 22
    val startMinute = setting?.startMinute ?: 0
    val endHour = setting?.endHour ?: 7
    val endMinute = setting?.endMinute ?: 0
    val selectedDays = setting?.days ?: listOf(1, 2, 3, 4, 5, 6, 7)

    val startTimeText = formatTime(startHour, startMinute)
    val endTimeText = formatTime(endHour, endMinute)

    val daysText = if (selectedDays.size == 7) "매일"
    else selectedDays.sorted().joinToString(", ") { dayInt ->
        Days.find { it.first == dayInt }?.second ?: ""
    }

    AnimatedVisibility(
        modifier = modifier.fillMaxWidth(),
        visible = setting?.enabled.default(),
        label = "DnDMemberTimeVisibility"
    ) {
        Column {
            ODText(
                text = "방해 금지 시간",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 32.dp),
            )
            Spacer(Modifier.height(4.dp))

            ODText(
                text = "$daysText $startTimeText ~ $endTimeText 동안 알림을 받지 않아요.",
                style = MaterialTheme.typography.labelSmall,
                color = ColorGray.Gray_500,
                modifier = Modifier.padding(horizontal = 32.dp),
            )
            Spacer(Modifier.height(16.dp))

            // 요일 선택
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Days.forEach { (dayInt, dayStr) ->
                    val isSelected = selectedDays.contains(dayInt)
                    DayItem(
                        text = dayStr,
                        isSelected = isSelected,
                        onClick = {
                            if (isSelected) {
                                if (selectedDays.size > 1) {
                                    onDaysChange(selectedDays.filter { it != dayInt })
                                }
                            } else {
                                onDaysChange((selectedDays + dayInt).sorted())
                            }
                        }
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .padding(horizontal = 32.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(ColorBackground.Background_400, RoundedCornerShape(8.dp))
                    .clickable(onClick = { onTimeClick(true) })
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ODText(
                    text = "시작",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .weight(1f)
                )
                TimeDisplayBox(
                    hour = startHour,
                    minute = startMinute,
                )
                Icon(
                    painter = painterResource(Res.drawable.ic_keyboard_arrow_right),
                    contentDescription = "시작",
                    modifier = Modifier.size(24.dp),
                    tint = ColorGray.Gray_500
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .padding(horizontal = 32.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(ColorBackground.Background_400, RoundedCornerShape(8.dp))
                    .clickable(onClick = { onTimeClick(false) })
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ODText(
                    text = "종료",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .weight(1f)
                )

                TimeDisplayBox(
                    hour = endHour,
                    minute = endMinute,
                )
                Icon(
                    painter = painterResource(Res.drawable.ic_keyboard_arrow_right),
                    contentDescription = "종료",
                    modifier = Modifier.size(24.dp),
                    tint = ColorGray.Gray_500
                )
            }
            Spacer(Modifier.height(16.dp))
            DnDQuickTime(
                currentSetting = setting,
                onQuickTimeChange = onQuickTimeClick
            )
        }
    }
}

@Composable
private fun DayItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(
                color = if (isSelected) ColorPrimary.Primary_700 else ColorBackground.Background_400
            )
            .border(
                width = 1.dp,
                color = if (isSelected) ColorPrimary.Primary_700 else ColorBackground.Background_500,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        ODText(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isSelected) Color.White else ColorGray.Gray_700,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

private fun formatTime(hour: Int, minute: Int): String {
    val period = if (hour < 12) "오전" else "오후"
    val displayHour = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return "$period ${displayHour.toString().padStart(2, '0')}:${
        minute.toString().padStart(2, '0')
    }"
}

@Composable
private fun TimeDisplayBox(
    hour: Int,
    minute: Int,
    modifier: Modifier = Modifier,
) {
    val timeText = formatTime(hour, minute)

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        ODText(
            text = timeText,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun DnDQuickTime(
    modifier: Modifier = Modifier,
    currentSetting: DnDNotificationSetting?,
    onQuickTimeChange: (DnDNotificationSetting) -> Unit,
) {
    Column {
        ODText(
            text = "빠른 설정",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
        Spacer(Modifier.height(8.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 32.dp)
        ) {
            items(
                items = QuickTimeOptions,
                key = { it.first }
            ) { time ->
                val isSelected = currentSetting?.let {
                    it.startHour == time.second.startHour &&
                            it.startMinute == time.second.startMinute &&
                            it.endHour == time.second.endHour &&
                            it.endMinute == time.second.endMinute
                } ?: false

                QuickTimeItem(
                    time = time,
                    selected = isSelected,
                    onClick = { onQuickTimeChange(time.second) }
                )
            }
        }
    }
}

@Composable
private fun QuickTimeItem(
    time: Pair<String, DnDNotificationSetting>,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clip(ItemShape)
            .background(
                color = if (selected) ColorPrimary.Primary_700
                else ColorBackground.Background_400
            )
            .border(
                width = 1.dp,
                color = if (selected) ColorPrimary.Primary_700
                else ColorBackground.Background_500,
                shape = ItemShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        ODText(
            text = time.first,
            style = MaterialTheme.typography.bodySmall,
            color = if (selected) Color.White else ColorGray.Gray_700,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )

        ODText(
            text = formatTime(time.second.startHour, time.second.startMinute) + " ~ " +
                    formatTime(time.second.endHour, time.second.endMinute),
            color = if (selected) Color.White else ColorGray.Gray_700,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

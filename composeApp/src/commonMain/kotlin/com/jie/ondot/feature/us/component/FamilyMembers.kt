package com.jie.ondot.feature.us.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jie.ondot.component.ODText
import com.jie.ondot.model.FamilyMember
import com.jie.ondot.model.Status
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
import com.jie.ondot.theme.OnDotTheme
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import ondot.composeapp.generated.resources.Res
import ondot.composeapp.generated.resources.ic_keyboard_arrow_right
import org.jetbrains.compose.resources.painterResource
import kotlin.time.Clock
import kotlin.time.Instant

@Composable
fun FamilyMemberList(
    familyMemberList: List<FamilyMember>,
    modifier: Modifier = Modifier,
    onMemberClick: (String) -> Unit = {},
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
    ) {
        items(
            items = familyMemberList,
            key = { it.uid }
        ) { member ->
            FamilyMemberItem(
                member = member,
                onClick = { onMemberClick(member.uid) }
            )
        }
    }
}

@Composable
private fun FamilyMemberItem(
    member: FamilyMember,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val displayInfo = remember(member) {
        val systemTZ = TimeZone.currentSystemDefault()
        val now = Clock.System.now()
        val today = now.toLocalDateTime(systemTZ).date

        val sentAt = member.status?.sentAt
        val sentDate =
            sentAt?.let { Instant.fromEpochMilliseconds(it).toLocalDateTime(systemTZ).date }

        val isToday = sentDate == today
        val timeLabel = when {
            isToday && sentAt != null -> formatTodayTime(sentAt)
            else -> "아직 소식이 없어요"
        }
        val emoji = if (isToday) member.status?.emoji ?: "∙" else "∙"
        val hasEmoji = isToday && member.status?.emoji != null

        val isResting = member.breakReminderSetting?.enabled == true
        val restPeriodLabel = if (isResting) {
            val start = member.breakReminderSetting?.startDate ?: 0L
            val end = member.breakReminderSetting?.endDate ?: 0L
            "${formatDate(start)} ~ ${formatDate(end)}"
        } else null

        object {
            val isToday = isToday
            val timeLabel = timeLabel
            val emoji = emoji
            val hasEmoji = hasEmoji
            val isResting = isResting
            val restPeriodLabel = restPeriodLabel
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 32.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier.size(44.dp),
            contentAlignment = Alignment.Center
        ) {
            ODText(
                text = displayInfo.emoji,
                style = MaterialTheme.typography.headlineLarge,
                fontSize = 34.sp,
                color = if (displayInfo.hasEmoji) ColorGray.Gray_700 else ColorGray.Gray_300
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ODText(
                    text = member.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorGray.Gray_700
                )

                if (displayInfo.isResting) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = ColorPrimary.Primary_700,
                                shape = CircleShape
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        ODText(
                            text = "휴식중",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = ColorGray.White
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ODText(
                    text = displayInfo.timeLabel,
                    fontSize = 12.sp,
                    color = if (displayInfo.isToday) ColorGray.Gray_700 else ColorGray.Gray_400
                )

                if (displayInfo.isResting && displayInfo.restPeriodLabel != null) {
                    ODText(
                        text = "• 휴식 기간 ",
                        fontSize = 12.sp,
                        color = ColorGray.Gray_400
                    )
                    ODText(
                        text = displayInfo.restPeriodLabel,
                        fontSize = 12.sp,
                        color = ColorGray.Gray_400
                    )
                }
            }
        }

        Icon(
            painter = painterResource(Res.drawable.ic_keyboard_arrow_right),
            contentDescription = null,
            tint = ColorGray.Gray_500,
            modifier = Modifier.size(24.dp)
        )
    }
}

private fun formatTodayTime(sentAt: Long): String {
    val instant = Instant.fromEpochMilliseconds(sentAt)
    val localDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
    val hour = localDateTime.hour
    val minute = localDateTime.minute
    val amPm = if (hour < 12) "오전" else "오후"
    val formattedHour = if (hour % 12 == 0) 12 else hour % 12
    return "오늘 $amPm ${formattedHour}:${minute.toString().padStart(2, '0')}"
}

private fun formatDate(timestamp: Long): String {
    if (timestamp == 0L) return ""
    val instant = Instant.fromEpochMilliseconds(timestamp)
    val localDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
    return "${localDateTime.monthNumber}/${localDateTime.dayOfMonth}"
}

@Preview(showBackground = true)
@Composable
private fun FamilyMemberListPreview() {
    OnDotTheme {
        FamilyMemberList(
            familyMemberList = listOf(
                FamilyMember(
                    uid = "1",
                    name = "아빠",
                    status = Status(emoji = "😊", sentAt = Clock.System.now().toEpochMilliseconds())
                ),
                FamilyMember(
                    uid = "2",
                    name = "엄마",
                    status = Status(emoji = "😴", sentAt = 1739841600000L) // 과거 시간
                ),
                FamilyMember(
                    uid = "3",
                    name = "동생",
                    status = Status(emoji = null)
                )
            )
        )
    }
}

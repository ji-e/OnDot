package com.jie.ondot.feature.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODText
import com.jie.ondot.model.FamilyMember
import com.jie.ondot.model.Status
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

@Composable
fun FamilyMemberList(
    familyMemberList: List<FamilyMember>,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(0.dp, Alignment.CenterHorizontally),
        contentPadding = PaddingValues(horizontal = 32.dp)
    ) {
        items(
            items = familyMemberList,
            key = { it.uid },
        ) { member ->
            FamilyMemberItem(member = member)
        }
    }
}

@Composable
private fun FamilyMemberItem(
    member: FamilyMember,
    modifier: Modifier = Modifier,
) {
    val isToday = remember(member.status?.sentAt) {
        val sentAt = member.status?.sentAt ?: return@remember false
        val systemTZ = TimeZone.currentSystemDefault()
        val today = Clock.System.now().toLocalDateTime(systemTZ).date
        val sentDate = Instant.fromEpochMilliseconds(sentAt).toLocalDateTime(systemTZ).date
        sentDate == today
    }

    Column(
        modifier = modifier.width(52.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val hasStatus = isToday && member.status?.emoji != null
        val emoji = if (hasStatus) member.status?.emoji ?: "∙" else "∙"

        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center
        ) {
            ODText(
                text = emoji,
                style = MaterialTheme.typography.headlineLarge,
                color = if (hasStatus) ColorPrimary.Primary_700 else ColorGray.Gray_300
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        ODText(
            text = member.name,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (member.breakReminderSetting?.enabled == true) {
            ODText(
                text = "휴식중",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = ColorPrimary.Primary_700
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FamilyMemberListPreview() {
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
            ),
            FamilyMember(
                uid = "3",
                name = "동생",
                status = Status(emoji = "•", sentAt = 0L)
            )
        )
    )
}

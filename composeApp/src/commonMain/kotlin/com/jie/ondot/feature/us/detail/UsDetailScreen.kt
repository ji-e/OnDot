package com.jie.ondot.feature.us.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.ODText
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.model.FamilyMember
import com.jie.ondot.model.Status
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.OnDotTheme
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Instant

@Composable
fun UsDetailScreen(
    navController: NavController,
    viewModel: UsDetailViewModel = koinViewModel(),
) {
    BaseScreen(
        viewModel = viewModel,
    ) { uiState ->
        UsDetailScreenContent(
            uiState = uiState,
            onBack = {navController.popBackStack()}
        )
    }
}

@Composable
fun UsDetailScreenContent(
    uiState: UsDetailUiState,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ODTopBar(
            title = TopBarItem.Title(uiState.member?.name ?: ""),
            readingItem = TopBarItem.ReadingItem(action = onBack),
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ODText(
                    text = "히스토리",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
                )
            }

            items(uiState.statusHistory) { status ->
                HistoryItem(status = status)
            }
        }
    }
}

@Composable
private fun HistoryItem(
    status: Status,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ODText(
            text = status.emoji ?: "∙",
            fontSize = 24.sp,
        )

        Column {
            ODText(
                text = formatDateTime(status.sentAt ?: 0L),
                fontSize = 14.sp,
                color = ColorGray.Gray_700
            )
        }
    }
}

private fun formatDateTime(sentAt: Long): String {
    if (sentAt == 0L) return ""
    val instant = Instant.fromEpochMilliseconds(sentAt)
    val dt = instant.toLocalDateTime(TimeZone.currentSystemDefault())
    val month = dt.month.number
    val day = dt.day
    val hour = dt.hour.toString().padStart(2, '0')
    val minute = dt.minute.toString().padStart(2, '0')
    return "${month}월 ${day}일 $hour:$minute"
}

@Preview
@Composable
fun UsDetailScreenPreview() {
    OnDotTheme {
        UsDetailScreenContent(
            uiState = UsDetailUiState(
                member = FamilyMember(name = "홍길동"),
                statusHistory = listOf(
                    Status(emoji = "😊", sentAt = 1715821200000L), // 2024-05-16 10:00 KST
                    Status(emoji = "😴", sentAt = 1715734800000L), // 2024-05-15 10:00 KST
                    Status(emoji = "😐", sentAt = 1715648400000L)  // 2024-05-14 10:00 KST
                )
            ),
            onBack = {}
        )
    }
}

package com.jie.ondot.feature.us.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.jie.ondot.base.BackHandlerWrapper
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.ODButton
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.feature.home.component.EmojiSelectList
import com.jie.ondot.feature.trace.component.TraceLazyColumn
import com.jie.ondot.feature.us.detail.component.ThisWeekStatus
import com.jie.ondot.feature.us.detail.component.UsDetailHeader
import com.jie.ondot.model.FamilyMember
import com.jie.ondot.model.Status
import com.jie.ondot.theme.OnDotTheme
import kotlinx.coroutines.delay
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.todayIn
import ondot.composeapp.generated.resources.Res
import ondot.composeapp.generated.resources.ic_setting
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock

@Composable
fun UsDetailScreen(
    navController: NavController,
    viewModel: UsDetailViewModel = koinViewModel(),
) {
    var isEmojiSelectListVisible by remember { mutableStateOf(false) }

    LaunchedEffect(isEmojiSelectListVisible) {
        if (isEmojiSelectListVisible) {
            delay(5000)
            isEmojiSelectListVisible = false
        }
    }

    BackHandlerWrapper(enabled = isEmojiSelectListVisible) {
        isEmojiSelectListVisible = false
    }

    BaseScreen(
        viewModel = viewModel,
    ) { uiState ->
        Box(modifier = Modifier.fillMaxSize()) {
            UsDetailScreenContent(
                uiState = uiState,
                onClickSendStatus = { isEmojiSelectListVisible = true },
                onBack = { navController.popBackStack() },
                onSetting = {
                    uiState.member?.uid?.let { uid ->
                        navController.navigate("us/setting/$uid")
                    }
                }
            )

            // Dim Layer
            AnimatedVisibility(
                visible = isEmojiSelectListVisible,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            isEmojiSelectListVisible = false
                        }
                )
            }

            // Bottom Sheet 느낌의 EmojiSelectList
            AnimatedVisibility(
                modifier = Modifier.align(Alignment.BottomCenter),
                visible = isEmojiSelectListVisible,
                enter = slideInVertically { it },
                exit = slideOutVertically { it }
            ) {
                EmojiSelectList(
                    selectedEmoji = uiState.emojiList.firstOrNull(),
                    emojiList = uiState.emojiList,
                    onSelect = {
                        viewModel.sendStatus(it)
                        isEmojiSelectListVisible = false
                    }
                )
            }
        }
    }
}

@Composable
fun UsDetailScreenContent(
    uiState: UsDetailUiState,
    onClickSendStatus: () -> Unit = {},
    onBack: () -> Unit,
    onSetting: () -> Unit = {},
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ODTopBar(
            title = TopBarItem.Title(uiState.displayName),
            readingItem = TopBarItem.ReadingItem(action = onBack),
            trailingItem = listOf(
                TopBarItem.TrailingItem(
                    iconRes = Res.drawable.ic_setting,
                    action = onSetting
                )
            )
        )

        Spacer(modifier = Modifier.height(4.dp))

        UsDetailHeader(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            status = uiState.todayStatus,
            isMe = uiState.isMe
        )

        Spacer(modifier = Modifier.height(20.dp))

        ThisWeekStatus(
            modifier = Modifier.padding(horizontal = 32.dp),
            weeklyStatus = uiState.statusHistory
        )

        Spacer(modifier = Modifier.height(32.dp))

        Box(modifier = Modifier.weight(1f)) {
            TraceLazyColumn(
                name = uiState.displayName,
                historyList = uiState.statusHistory,
                listState = rememberLazyListState()
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        ODButton(
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .fillMaxWidth(),
            label = "온점 보내기",
            onClick = onClickSendStatus
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Preview
@Composable
private fun UsDetailScreenWithExistStatusPreview() {
    val timeZone = TimeZone.currentSystemDefault()
    val today = Clock.System.todayIn(timeZone)
    val now = today.atStartOfDayIn(timeZone)
    OnDotTheme {
        UsDetailScreenContent(
            uiState = UsDetailUiState(
                member = FamilyMember(name = "홍길동"),
                statusHistory = listOf(
                    Status(
                        emoji = "•",
                        emojiLabel = "나 잘 있어요",
                        sentAt = now.toEpochMilliseconds()
                    ), //오늘
                    Status(emoji = "😴", sentAt = 1715734800000L), // 2024-05-15 10:00 KST
                    Status(emoji = "😐", sentAt = 1715648400000L)  // 2024-05-14 10:00 KST
                )
            ),
            onBack = {}
        )
    }
}

@Preview
@Composable
private fun UsDetailScreenWithMePreview() {
    val timeZone = TimeZone.currentSystemDefault()
    val today = Clock.System.todayIn(timeZone)
    val now = today.atStartOfDayIn(timeZone)
    OnDotTheme {
        UsDetailScreenContent(
            uiState = UsDetailUiState(
                isMe = true,
                member = FamilyMember(name = "홍길동"),
                statusHistory = listOf(
                    Status(
                        emoji = "•",
                        emojiLabel = "나 잘 있어요",
                        sentAt = now.toEpochMilliseconds()
                    ), //오늘
                    Status(emoji = "😴", sentAt = 1715734800000L), // 2024-05-15 10:00 KST
                    Status(emoji = "😐", sentAt = 1715648400000L)  // 2024-05-14 10:00 KST
                )
            ),
            onBack = {}
        )
    }
}

@Preview
@Composable
private fun UsDetailScreenWithEmptyStatusPreview() {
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

@Preview
@Composable
private fun UsDetailScreenWithEmptyTracePreview() {
    OnDotTheme {
        UsDetailScreenContent(
            uiState = UsDetailUiState(
                member = FamilyMember(name = "홍길동"),
                statusHistory = emptyList()
            ),
            onBack = {}
        )
    }
}

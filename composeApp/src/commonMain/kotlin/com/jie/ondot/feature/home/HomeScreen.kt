package com.jie.ondot.feature.home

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.jie.ondot.base.BackHandlerWrapper
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.feature.home.component.EmojiSelectList
import com.jie.ondot.feature.home.component.FamilyMemberList
import com.jie.ondot.feature.home.component.SendOnDot
import com.jie.ondot.feature.invite.InviteSideEffect
import kotlinx.coroutines.delay
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock
import kotlin.time.Instant

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = koinViewModel(),
    onShowBottomBar: (Boolean) -> Unit = {},
) {
    var isEmojiSelectListVisible by remember { mutableStateOf(false) }

    LaunchedEffect(isEmojiSelectListVisible) {
        onShowBottomBar(isEmojiSelectListVisible.not())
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
        onSideEffect = { sideEffect ->
            when (sideEffect) {
                is InviteSideEffect.NavigateToHome -> {
                    navController.navigate("main/${sideEffect.myUid}") {
                        popUpTo("pair") { inclusive = true }
                    }
                }
            }
        }
    ) { uiState ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ODTopBar(
                    title = TopBarItem.Title(""),
                    readingItem = null
                )
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    FamilyMemberList(
                        modifier = Modifier.align(Alignment.TopCenter),
                        familyMemberList = uiState.familyMemberList
                    )

                    SendOnDot(
                        modifier = Modifier
                            .padding(horizontal = 32.dp)
                            .padding(bottom = 80.dp)
                            .align(Alignment.Center),
                        statusEmoji = uiState.statusEmoji ?: uiState.emojiList.firstOrNull(),
                        message = uiState.message,
                        onTap = {
                            isEmojiSelectListVisible = isEmojiSelectListVisible.not()
                        }
                    )
                }
            }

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
                    selectedEmoji = uiState.statusEmoji ?: uiState.emojiList.firstOrNull(),
                    emojiList = uiState.emojiList,
                    onSelect = {
                        viewModel.updateStatusEmoji(it)
                        isEmojiSelectListVisible = false
                    }
                )
            }
        }
    }
}

fun Long.toRelativeTime(): String {
    val now = Clock.System.now()
    val instant = Instant.fromEpochMilliseconds(this)
    val zone = TimeZone.currentSystemDefault()
    val nowLocalDateTime = now.toLocalDateTime(zone)
    val targetLocalDateTime = instant.toLocalDateTime(zone)
    
    val today = nowLocalDateTime.date
    val targetDate = targetLocalDateTime.date
    val time = "${targetLocalDateTime.hour.toString().padStart(2, '0')}:${targetLocalDateTime.minute.toString().padStart(2, '0')}"

    val dayOfWeek = when (targetDate.dayOfWeek.name.take(3)) {
        "MON" -> "월"
        "TUE" -> "화"
        "WED" -> "수"
        "THU" -> "목"
        "FRI" -> "금"
        "SAT" -> "토"
        "SUN" -> "일"
        else -> ""
    }

    return when {
        today == targetDate -> {
            val diff = now.toEpochMilliseconds() - this
            val minutes = diff / 60000
            when {
                minutes < 1 -> "방금 전"
                minutes < 60 -> "${minutes}분 전"
                else -> "${minutes / 60}시간 전"
            }
        }
        today.minus(1, DateTimeUnit.DAY) == targetDate -> "어제 ($dayOfWeek) $time"
        else -> {
            val yearStr = if (today.year != targetDate.year) "${targetDate.year}년 " else ""
            val monthDay = "${targetDate.month.number}월 ${targetDate.day}일"
            "$yearStr$monthDay ($dayOfWeek) $time"
        }
    }
}

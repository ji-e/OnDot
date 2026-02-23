package com.jie.ondot.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jie.ondot.model.StatusEmoji
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock

@Composable
fun HomeScreen(
    partnerUid: String,
    partnerName: String,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val sendState by viewModel.sendState.collectAsState()
    val partnerStatus by viewModel
        .observePartner(partnerUid)
        .collectAsState(initial = null)

    var showEmojiPicker by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding() // 하단 내비게이션 바만 겹치지 않도록 수정
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ── 상단 앱바
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "온점",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E2E2E)
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { viewModel.logout() }
                        .background(Color(0xFFF0EBE1), CircleShape)
                )
            }

            // ── 상대방 상태 카드
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .background(Color(0xFFF0EBE1), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = partnerStatus?.emoji?.toDisplayEmoji() ?: "·",
                    fontSize = 28.sp
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = partnerName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF2E2E2E)
                    )
                    Text(
                        text = partnerStatus?.sentAt?.toRelativeTime() ?: "아직 기록 없음",
                        fontSize = 13.sp,
                        color = Color(0xFFA0A0A0)
                    )
                }
                Spacer(Modifier.weight(1f))
                // 온라인 점
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(Color(0xFF6A9B82), CircleShape)
                )
            }

            Spacer(Modifier.weight(1f))

            // ── 메인 버튼
            val buttonScale by animateFloatAsState(
                targetValue = if (sendState is HomeViewModel.SendState.Loading) 0.92f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            )

            Box(
                modifier = Modifier
                    .size(160.dp)
                    .scale(buttonScale)
                    .background(
                        color = when (sendState) {
                            is HomeViewModel.SendState.Success -> Color(0xFF3D6B57)
                            else -> Color(0xFFC97D5B)
                        },
                        shape = CircleShape
                    )
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        viewModel.sendStatus()
                        showEmojiPicker = true
                    },
                contentAlignment = Alignment.Center
            ) {
                when (sendState) {
                    is HomeViewModel.SendState.Success -> Text(
                        "✓",
                        fontSize = 36.sp,
                        color = Color.White
                    )

                    is HomeViewModel.SendState.Loading -> CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(32.dp),
                        strokeWidth = 2.dp
                    )

                    else -> Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(Color(0xFFFAF8F4), CircleShape)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = when (sendState) {
                    is HomeViewModel.SendState.Success -> "전달됐어요 ✓"
                    else -> "오늘 기분을 전해보세요"
                },
                fontSize = 14.sp,
                color = Color(0xFF8B7355)
            )

            Spacer(Modifier.weight(1f))

            // ── 이모티콘 선택
            AnimatedVisibility(
                visible = showEmojiPicker,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                EmojiPickerRow(
                    onSelect = { emoji ->
                        viewModel.sendStatus(emoji)
                        showEmojiPicker = false
                    },
                    onDismiss = { showEmojiPicker = false }
                )
            }

            // ── 최근 기록
            if (!showEmojiPicker) {
                RecentHistorySection()
            }
        }
    }
}

@Composable
private fun EmojiPickerRow(
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF0EBE1), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "오늘 기분은?",
            fontSize = 14.sp,
            color = Color(0xFF8B7355)
        )
        Spacer(Modifier.height(16.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatusEmoji.entries.forEach { status ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onSelect(status.value) }
                ) {
                    Text(text = status.value.toDisplayEmoji(), fontSize = 32.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(text = status.label, fontSize = 10.sp, color = Color(0xFF8B7355))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "그냥 넘어가기",
            fontSize = 13.sp,
            color = Color(0xFFA0A0A0),
            modifier = Modifier.clickable { onDismiss() }
        )
    }
}

@Composable
private fun RecentHistorySection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Text(
            text = "나의 최근 기록",
            fontSize = 13.sp,
            color = Color(0xFF8B7355),
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))
        // TODO: 실제 히스토리 연결
        listOf("오늘 14:23" to "😊", "어제 09:11" to "😐", "2일 전" to "😴")
            .forEach { (time, emoji) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = time, fontSize = 13.sp, color = Color(0xFF5C5C5C))
                    Text(text = emoji, fontSize = 16.sp)
                }
            }
    }
}

// ── 확장 함수
fun String.toDisplayEmoji() = when (this) {
    "alive" -> "·"
    "good" -> "😊"
    "neutral" -> "😐"
    "tired" -> "😴"
    "sick" -> "🤒"
    "miss" -> "❤️"
    else -> "·"
}

fun Long.toRelativeTime(): String {
    val diff = Clock.System.now()
        .toEpochMilliseconds() - this
    val minutes = diff / 60000
    return when {
        minutes < 1 -> "방금 전"
        minutes < 60 -> "${minutes}분 전"
        minutes < 1440 -> "${minutes / 60}시간 전"
        else -> "${minutes / 1440}일 전"
    }
}

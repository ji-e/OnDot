package com.jie.ondot.feature.home.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jie.ondot.component.ODButton
import com.jie.ondot.component.ODText
import com.jie.ondot.model.Emoji
import com.jie.ondot.model.StatusEmoji
import com.jie.ondot.theme.ColorBackground
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
import com.jie.ondot.theme.OnDotTheme
import com.jie.ondot.theme.bounceClickable

@Composable
fun EmojiSelectList(
    selectedEmoji: Emoji?,
    emojiList: List<Emoji>,
    onSelect: (Emoji) -> Unit,
    modifier: Modifier = Modifier,
) {
    var progress by remember { mutableStateOf(1.0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 5000),
        label = "progressAnimation"
    )

    LaunchedEffect(Unit) {
        progress = 0f
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(ColorBackground.Background_400),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))

        ODText(
            text = "오늘 하루, 어떻게 보내고 계시나요?",
            style = MaterialTheme.typography.titleMedium,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
        )

        Spacer(Modifier.height(8.dp))

        ODText(
            text = "5초 뒤에 '나 잘 있어요'라고 보낼게요.",
            style = MaterialTheme.typography.bodySmall,
            color = ColorGray.Gray_600,
        )

        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .height(4.dp)
                .background(ColorBackground.Background_500, CircleShape)
        ) {
            if (animatedProgress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .background(ColorPrimary.Primary_700, CircleShape)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(
                items = emojiList.drop(1),
                key = { it.emoji }
            ) { emoji ->
                EmojiSelectItem(
                    emoji = emoji,
                    isSelected = selectedEmoji?.emoji == emoji.emoji,
                    onClick = { onSelect(emoji) }
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        ODButton(
            label = "그냥 온점만 찍기",
            onClick = { onSelect(emojiList.first()) },
            isHapticFeedback = true,
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun EmojiSelectItem(
    emoji: Emoji,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .padding(vertical = 4.dp)
            .background(
                color = if (isSelected) ColorBackground.Background_600 else ColorBackground.Background_400,
                shape = CircleShape
            )
            .size(60.dp)
            .bounceClickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        ODText(
            text = emoji.emoji,
            style = MaterialTheme.typography.displaySmall,
            color = ColorPrimary.Primary_700
        )
    }
}

@Preview
@Composable
private fun EmojiSelectListPreview() {
    OnDotTheme {
        EmojiSelectList(
            selectedEmoji = StatusEmoji.emojiList.first(),
            emojiList = StatusEmoji.emojiList,
            onSelect = {}
        )
    }
}

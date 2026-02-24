package com.jie.ondot.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODText
import com.jie.ondot.model.Emoji
import com.jie.ondot.model.StatusEmoji
import com.jie.ondot.theme.ColorBackground
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
import com.jie.ondot.theme.bounceClickable
import com.jie.ondot.theme.gangwonFontFamily

@Composable
fun EmojiSelectList(
    selectedEmoji: Emoji?,
    emojiList: List<Emoji>,
    onSelect: (Emoji) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(ColorBackground.Background_400),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(20.dp))
        ODText(
            text = "오늘의 기분을 함께 전해보세요.",
            style = MaterialTheme.typography.titleMedium,
            fontFamily = gangwonFontFamily(),
            fontWeight = FontWeight.SemiBold,
            color = ColorGray.Gray_500,
        )
        Spacer(Modifier.height(16.dp))
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(
                items = emojiList,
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
    EmojiSelectList(
        selectedEmoji = StatusEmoji.emojiList.first(),
        emojiList = StatusEmoji.emojiList,
        onSelect = {}
    )
}

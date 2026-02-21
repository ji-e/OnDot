package com.jie.ondot.feature.auth.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.jie.ondot.theme.ColorPrimary
import kotlin.math.roundToInt

/**
 * 인증 단계 진행 상태를 나타내는 점 애니메이션
 */
@Composable
fun AuthDots(dotCount: Int, bounceOffset: Float) {
    var displayedDotCount by remember { mutableStateOf(dotCount) }
    val dotSpacing = remember { Animatable(8f) }

    LaunchedEffect(dotCount) {
        if (dotCount != displayedDotCount) {
            // 점 개수가 바뀔 때 간격을 좁혔다가 다시 넓히는 애니메이션
            dotSpacing.animateTo(
                targetValue = -12f,
                animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing)
            )

            displayedDotCount = dotCount

            dotSpacing.animateTo(
                targetValue = 8f,
                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
            )
        }
    }

    Row(
        modifier = Modifier.offset { IntOffset(x = 0, y = (bounceOffset * density).roundToInt()) },
        horizontalArrangement = Arrangement.spacedBy(dotSpacing.value.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(displayedDotCount) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(ColorPrimary.Primary_700, CircleShape)
            )
        }
    }
}

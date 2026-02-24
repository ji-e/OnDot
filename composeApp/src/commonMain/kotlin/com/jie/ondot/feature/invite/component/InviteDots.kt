package com.jie.ondot.feature.invite.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jie.ondot.theme.ColorPrimary
import com.jie.ondot.theme.ColorSecondary
import kotlin.math.abs

@Composable
fun InviteDots() {
    val infiniteTransition = rememberInfiniteTransition(label = "PairDotsTransition")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "LineAnimation"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(ColorPrimary.Primary_700, CircleShape)
        )

        Canvas(
            modifier = Modifier
                .width(48.dp)
                .height(12.dp)
        ) {
            val dotCount = 3
            val spacing = size.width / (dotCount + 1)

            for (i in 0 until dotCount) {
                val dotPosition = (i + 1).toFloat() / (dotCount + 1)
                val currentProgress = if (progress < 1f) progress else 2f - progress
                val distance = abs(currentProgress - dotPosition)
                val activeIntensity = (1f - (distance * 3f)).coerceIn(0f, 1f)

                val alpha = 0.3f + (0.7f * activeIntensity)
                val radius = 2.dp.toPx() + (1.dp.toPx() * activeIntensity)

                val color =
                    lerp(
                        start = ColorPrimary.Primary_700,
                        stop = ColorSecondary.Secondary_700,
                        fraction = dotPosition
                    )

                drawCircle(
                    color = color,
                    alpha = alpha,
                    radius = radius,
                    center = Offset(spacing * (i + 1), size.height / 2)
                )
            }
        }
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(ColorSecondary.Secondary_700, CircleShape)
        )
    }
}

@Preview
@Composable
fun InviteDotsPreview() {
    InviteDots()
}

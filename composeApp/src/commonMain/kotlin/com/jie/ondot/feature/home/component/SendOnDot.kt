package com.jie.ondot.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jie.ondot.component.ODText
import com.jie.ondot.model.Emoji
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
import com.jie.ondot.theme.bounceClickable
import com.jie.ondot.theme.gangwonFontFamily
import com.jie.ondot.utils.default

@Composable
fun SendOnDot(
    statusEmoji: Emoji?,
    message: String,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OnDotCircleButton(
            emoji = statusEmoji?.emoji.default(),
            label = statusEmoji?.label.default(),
            message = message,
            onTap = onTap
        )

        Spacer(modifier = Modifier.height(4.dp))

        ODText(
            modifier = Modifier.height(80.dp),
            text = message,
            style = MaterialTheme.typography.headlineSmall,
            fontFamily = gangwonFontFamily(),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold,
            autoSize = TextAutoSize.StepBased(
                minFontSize = 20.sp,
                maxFontSize = 24.sp,
                stepSize = 1.sp
            )
        )
    }
}

@Composable
private fun OnDotCircleButton(
    emoji: String,
    label: String,
    message: String,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shadowColor = ColorPrimary.Primary_700

    Column(
        modifier = modifier
            .padding(20.dp)
            .bounceClickable(onClick = onTap)
            .size(180.dp)
            .drawBehind {
                val buttonRadius = size.minDimension / 2
                val shadowSpread = 16.dp.toPx()
                val totalRadius = buttonRadius + shadowSpread

                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to shadowColor.copy(alpha = 0.4f),
                        (buttonRadius / totalRadius) to shadowColor.copy(alpha = 0.3f),
                        1.0f to Color.Transparent,
                        center = center,
                        radius = totalRadius
                    ),
                    radius = totalRadius
                )
            }
            .background(ColorPrimary.Primary_700, CircleShape),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        ODText(
            text = emoji,
            color = ColorGray.White,
            style = MaterialTheme.typography.displayMedium,
            fontFamily = gangwonFontFamily(),
        )
        Spacer(modifier = Modifier.height(4.dp))
        ODText(
            text = label,
            color = ColorGray.White,
            style = MaterialTheme.typography.titleMedium,
            fontSize = 20.sp,
            fontFamily = gangwonFontFamily(),
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun SendOnDotPreview() {
    SendOnDot(
        statusEmoji = Emoji(
            emoji = "•",
            label = "나 잘 있어요"
        ),
        message = "오늘 하루도, 무사히",
        onTap = {}
    )
}
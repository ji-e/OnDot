@file:OptIn(ExperimentalMaterial3Api::class)

package com.jie.ondot.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Density

@Composable
fun OnDotTheme(
    content: @Composable () -> Unit,
) {
    val colorScheme = if (isSystemInDarkTheme()) {
        // todo 다크모드 정의 필요
        darkColorScheme(
            primary = ColorPrimary.Primary_700,
            onPrimary = ColorPrimary.Primary_500,
            primaryContainer = ColorGray.Gray_700,
            onPrimaryContainer = ColorGray.Gray_700,
            outlineVariant = ColorGray.Gray_300,
            onSurface = ColorGray.Gray_300,
            surface = ColorBackground.Background_700,
            background = ColorBackground.Background_700
        )
    } else {
        lightColorScheme(
            primary = ColorPrimary.Primary_700,
            onPrimary = ColorPrimary.Primary_500,
            primaryContainer = ColorGray.Gray_700,
            onPrimaryContainer = ColorGray.Gray_700,
            outlineVariant = ColorGray.Gray_300,
            onSurface = ColorGray.Gray_300,
            surface = ColorBackground.Background_700,
            background = ColorBackground.Background_700
        )
    }

    val focusManager = LocalFocusManager.current
    val currentDensity = LocalDensity.current
    val fixedDensity = remember(currentDensity) {
        Density(
            density = currentDensity.density,
            fontScale = 1f
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
    ) {
        CompositionLocalProvider(
            LocalRippleConfiguration provides RippleConfiguration(color = ColorPrimary.Primary_500),
            LocalDensity provides fixedDensity,
        ) {
            Column(
                modifier = Modifier
                    .background(ColorBackground.Background_700)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = {
                                focusManager.clearFocus()
                            }
                        )
                    }
            ) {
                content()
            }
        }
    }
}

fun Modifier.noRippleClickable(
    enabled: Boolean = true,
    role: Role? = null,
    onClick: () -> Unit,
) = composed {
    clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        enabled = enabled,
        onClick = onClick,
        role = role
    )
}

fun Modifier.bounceClickable(
    enabled: Boolean = true,
    onClick: () -> Unit,
) = composed {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        label = "bounceClickableScale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
        )
}

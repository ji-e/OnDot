package com.jie.ondot.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
import com.jie.ondot.theme.OnDotTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun ODButton(
    modifier: Modifier = Modifier,
    label: String,
    buttonStyle: ButtonStyle = ButtonStyle.FILLED,
    buttonSize: ButtonSize = ButtonSize.LARGE,
    enabled: Boolean = true,
    isRounded: Boolean = false,
    isHapticFeedback: Boolean = false,
    colors: ButtonColors? = null,
    onClick: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current

    val clickAction = {
        focusManager.clearFocus()
        if (enabled && isHapticFeedback) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        onClick()
    }

    val defaultColor = ColorGray.Gray_700
    val disabledColor = ColorGray.Gray_400

    when (buttonStyle) {
        ButtonStyle.ELEVATED -> {
            ElevatedButton(
                onClick = clickAction,
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = modifier.height(buttonSize.buttonHeight),
                shape = if (isRounded) ButtonDefaults.elevatedShape else RoundedCornerShape(8.dp),
                colors = colors ?: ButtonDefaults.elevatedButtonColors().copy(
                    contentColor = defaultColor,
                    disabledContentColor = disabledColor,
                    containerColor = ColorPrimary.Primary_600
                )
            ) {
                ODText(
                    text = label,
                    style = buttonSize.textStyle,
                    color = if (enabled) defaultColor else disabledColor
                )
            }
        }

        ButtonStyle.FILLED -> {
            Button(
                onClick = clickAction,
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = modifier.height(buttonSize.buttonHeight),
                shape = if (isRounded) ButtonDefaults.shape else RoundedCornerShape(8.dp),
                colors = colors ?: ButtonDefaults.buttonColors().copy(
                    contentColor = ColorGray.White,
                    disabledContentColor = disabledColor
                )
            ) {
                ODText(
                    text = label,
                    style = buttonSize.textStyle,
                    color = if (enabled) ColorGray.White else disabledColor
                )
            }
        }

        ButtonStyle.TONAL -> {
            FilledTonalButton(
                onClick = clickAction,
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = modifier.height(buttonSize.buttonHeight),
                shape = if (isRounded) ButtonDefaults.filledTonalShape else RoundedCornerShape(8.dp),
                colors = colors ?: ButtonDefaults.filledTonalButtonColors().copy(
                    contentColor = defaultColor,
                    disabledContentColor = disabledColor,
                    containerColor = ColorPrimary.Primary_600
                )
            ) {
                ODText(
                    text = label,
                    style = buttonSize.textStyle,
                    color = if (enabled) defaultColor else disabledColor
                )
            }
        }

        ButtonStyle.OUTLINED -> {
            OutlinedButton(
                onClick = clickAction,
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = modifier.height(buttonSize.buttonHeight),
                shape = if (isRounded) ButtonDefaults.outlinedShape else RoundedCornerShape(8.dp),
                colors = colors ?: ButtonDefaults.outlinedButtonColors().copy(
                    contentColor = defaultColor,
                    disabledContentColor = disabledColor
                )
            ) {
                ODText(
                    text = label,
                    style = buttonSize.textStyle,
                    color = if (enabled) defaultColor else disabledColor
                )
            }
        }

        ButtonStyle.TEXT -> {
            TextButton(
                onClick = clickAction,
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = modifier.height(buttonSize.buttonHeight),
                colors = colors ?: ButtonDefaults.textButtonColors().copy(
                    contentColor = defaultColor,
                    disabledContentColor = disabledColor
                )
            ) {
                ODText(
                    text = label,
                    style = buttonSize.textStyle,
                    color = if (enabled) defaultColor else disabledColor
                )
            }
        }
    }
}

@Composable
fun ODIconButton(
    iconButtonModifier: Modifier = Modifier,
    modifier: Modifier = Modifier,
    iconRes: DrawableResource,
    contentDescription: String? = null,
    enabled: Boolean = true,
    isHapticFeedback: Boolean = false,
    tint: Color = ColorGray.Gray_700,
    onClick: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current

    IconButton(
        onClick = {
            focusManager.clearFocus()
            if (enabled && isHapticFeedback) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            onClick()
        },
        modifier = iconButtonModifier,
        enabled = enabled
    ) {
        Icon(
            painter = painterResource(iconRes),
            modifier = modifier.size(24.dp),
            contentDescription = contentDescription,
            tint = if(enabled) tint else ColorGray.Gray_400
        )
    }

}

@Composable
fun ODFloatingButton(
    modifier: Modifier = Modifier.fillMaxWidth(),
    label: String,
    buttonStyle: ButtonStyle = ButtonStyle.FILLED,
    buttonSize: ButtonSize = ButtonSize.MEDIUM,
    enabled: Boolean = true,
    isRounded: Boolean = false,
    isHapticFeedback: Boolean = false,
    onClick: () -> Unit,
) {
    Column {
        Spacer(modifier = Modifier.height(20.dp))

        ODButton(
            modifier = modifier,
            label = label,
            buttonStyle = buttonStyle,
            buttonSize = buttonSize,
            enabled = enabled,
            isRounded = isRounded,
            isHapticFeedback = isHapticFeedback,
            onClick = onClick
        )
    }
}

@Composable
@Preview(showBackground = true)
fun ODButtonPreview() {
    OnDotTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ODButton(
                    label = "ELEVATED",
                    buttonStyle = ButtonStyle.ELEVATED,
                    buttonSize = ButtonSize.X_SMALL,
                    onClick = {}
                )
                ODButton(
                    label = "FILLED",
                    buttonStyle = ButtonStyle.FILLED,
                    buttonSize = ButtonSize.SMALL,
                    onClick = {}
                )
                ODButton(
                    label = "TONAL",
                    buttonStyle = ButtonStyle.TONAL,
                    buttonSize = ButtonSize.MEDIUM,
                    onClick = {}
                )
                ODButton(
                    label = "OUTLINED",
                    buttonStyle = ButtonStyle.OUTLINED,
                    buttonSize = ButtonSize.LARGE,
                    onClick = {}
                )
                ODButton(
                    label = "FILLED",
                    buttonStyle = ButtonStyle.FILLED,
                    buttonSize = ButtonSize.X_LARGE,
                    onClick = {}
                )
                ODButton(
                    label = "TEXT",
                    buttonStyle = ButtonStyle.TEXT,
                    onClick = {}
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ODButton(
                    label = "ELEVATED",
                    buttonStyle = ButtonStyle.ELEVATED,
                    buttonSize = ButtonSize.X_SMALL,
                    enabled = false,
                    isRounded = true,
                    onClick = {}
                )
                ODButton(
                    label = "FILLED",
                    buttonStyle = ButtonStyle.FILLED,
                    buttonSize = ButtonSize.SMALL,
                    enabled = false,
                    isRounded = true,
                    onClick = {}
                )
                ODButton(
                    label = "TONAL",
                    buttonStyle = ButtonStyle.TONAL,
                    buttonSize = ButtonSize.MEDIUM,
                    enabled = false,
                    isRounded = true,
                    onClick = {}
                )
                ODButton(
                    label = "OUTLINED",
                    buttonStyle = ButtonStyle.OUTLINED,
                    buttonSize = ButtonSize.LARGE,
                    enabled = false,
                    isRounded = true,
                    onClick = {}
                )
                ODButton(
                    label = "FILLED",
                    buttonStyle = ButtonStyle.FILLED,
                    buttonSize = ButtonSize.X_LARGE,
                    enabled = false,
                    isRounded = true,
                    onClick = {}
                )
                ODButton(
                    label = "TEXT",
                    buttonStyle = ButtonStyle.TEXT,
                    enabled = false,
                    isRounded = true,
                    onClick = {}
                )
            }
        }
    }
}


enum class ButtonStyle {
    ELEVATED,
    FILLED,
    TONAL,
    OUTLINED,
    TEXT
}

enum class ButtonSize(
    val buttonHeight: Dp,
    val textStyle: TextStyle,
) {
    X_SMALL(
        buttonHeight = 32.dp,
        textStyle = Typography().bodySmall.copy(fontWeight = FontWeight.Medium)
    ),
    SMALL(
        buttonHeight = 40.dp,
        textStyle = Typography().bodyMedium.copy(fontWeight = FontWeight.Medium)
    ),
    MEDIUM(
        buttonHeight = 48.dp,
        textStyle = Typography().bodyLarge.copy(fontWeight = FontWeight.Medium)
    ),
    LARGE(
        buttonHeight = 56.dp,
        textStyle = Typography().bodyLarge.copy(fontWeight = FontWeight.Medium)
    ),
    X_LARGE(
        buttonHeight = 60.dp,
        textStyle = Typography().bodyLarge.copy(fontWeight = FontWeight.Medium)
    )
}
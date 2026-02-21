package com.jie.ondot.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
import com.jie.ondot.theme.wantedSansFontFamily

@Composable
fun ODText(
    text: AnnotatedString,
    style: TextStyle = Typography().bodyMedium,
    color: Color = ColorGray.Gray_700,
    fontFamily: FontFamily? = null,
    fontWeight: FontWeight? = null,
    fontSize: TextUnit? = null,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    textAlign: TextAlign? = null,
    textDecoration: TextDecoration? = null,
) {
    val lineHeight =
        if (style.lineHeight != TextUnit.Unspecified) style.lineHeight
        else TextUnit.Unspecified

    Text(
        text = text,
        modifier = modifier,
        style = style.copy(
            lineHeight = lineHeight,
            color = color,
            fontWeight = fontWeight ?: style.fontWeight,
            fontSize = fontSize ?: style.fontSize
        ),
        maxLines = maxLines,
        overflow = overflow,
        textAlign = textAlign,
        fontFamily = fontFamily ?: wantedSansFontFamily(),
        textDecoration = textDecoration,
    )
}

@Composable
fun ODText(
    text: String,
    style: TextStyle = Typography().bodyMedium,
    color: Color = ColorGray.Gray_700,
    fontFamily: FontFamily? = null,
    fontWeight: FontWeight? = null,
    fontSize: TextUnit? = null,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    textAlign: TextAlign? = null,
    textDecoration: TextDecoration? = null,
    autoSize: TextAutoSize? = null,
) {
    val lineHeight =
        if (style.lineHeight != TextUnit.Unspecified) style.lineHeight
        else TextUnit.Unspecified

    Text(
        text = text,
        modifier = modifier,
        style = style.copy(
            lineHeight = lineHeight,
            color = color,
            fontWeight = fontWeight ?: style.fontWeight,
            fontSize = fontSize ?: style.fontSize
        ),
        maxLines = maxLines,
        overflow = overflow,
        textAlign = textAlign,
        textDecoration = textDecoration,
        fontFamily = fontFamily ?: wantedSansFontFamily(),
        autoSize = autoSize
    )
}


@Composable
fun HeadLineText(
    modifier: Modifier = Modifier,
    text: String,
) {
    ODText(
        text = text,
        style = Typography().titleMedium.copy(lineHeight = 32.sp),
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
    )
}

@Composable
fun InfoText(
    modifier: Modifier = Modifier,
    text: String,
    maxLines: Int = Int.MAX_VALUE,
) {
    ODText(
        text = text,
        style = Typography().bodyMedium,
        color = ColorGray.Gray_500,
        modifier = modifier,
        maxLines = maxLines
    )
}

@Composable
fun LabelText(
    modifier: Modifier = Modifier,
    text: String,
    textColor: Color = ColorGray.Gray_700,
    isRequire: Boolean = false,

    ) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ODText(
            text = text,
            style = Typography().titleSmall.copy(
                color = textColor,
                fontWeight = FontWeight.SemiBold
            ),
        )

        if (isRequire) {
            ODText(
                text = "*",
                style = Typography().titleSmall.copy(
                    color = ColorPrimary.Primary_700,
                    fontWeight = FontWeight.SemiBold,
                )
            )
        }
    }
}

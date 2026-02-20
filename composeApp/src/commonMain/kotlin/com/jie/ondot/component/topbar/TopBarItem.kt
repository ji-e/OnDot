package com.jie.ondot.component.topbar

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.jie.ondot.theme.ColorGray
import ondot.composeapp.generated.resources.Res
import ondot.composeapp.generated.resources.ic_arrow_back
import ondot.composeapp.generated.resources.ic_close
import org.jetbrains.compose.resources.DrawableResource

/**
 * TopBar 항목을 정의하는 sealed class
 */
sealed class TopBarItem {
    data class Title(
        val title: String,
    ) : TopBarItem()

    data class ReadingItem(
        val iconRes: DrawableResource = Res.drawable.ic_arrow_back,
        val tint: Color = ColorGray.Gray_700,
        val action: () -> Unit = {},
    ) : TopBarItem()

    data class TrailingItem(
        val iconRes: DrawableResource = Res.drawable.ic_close,
        val tint: Color = ColorGray.Gray_700,
        val action: () -> Unit = {},
    ) : TopBarItem()

    data class TrailingCustomItem(
        val content: @Composable () -> Unit,
    ) : TopBarItem()

}
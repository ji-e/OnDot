package com.jie.ondot.component.topbar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODIconButton
import com.jie.ondot.component.ODText
import com.jie.ondot.theme.ColorBackground
import com.jie.ondot.theme.ColorGray

val topBarHeight = 60.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ODTopBar(
    title: TopBarItem.Title,
    readingItem: TopBarItem.ReadingItem? = TopBarItem.ReadingItem(),
    trailingItem: List<TopBarItem.TrailingItem>? = null,
    trailingCustomItem: TopBarItem.TrailingCustomItem? = null,
) {
    val focusManager = LocalFocusManager.current

    TopAppBar(
        modifier = Modifier.padding(horizontal = 10.dp),
        title = {
            ODText(
                text = title.title,
                style = Typography().titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = ColorGray.Gray_700,
            )
        },
        navigationIcon = {
            if (readingItem == null) {
                Box(modifier = Modifier.width(8.dp))
            } else {
                ODIconButton(
                    iconRes = readingItem.iconRes,
                    tint = readingItem.tint,
                    onClick = {
                        focusManager.clearFocus()
                        readingItem.action()
                    }
                )
            }
        },
        actions = {
            trailingCustomItem?.content()
            trailingItem?.forEach {
                ODIconButton(
                    iconRes = it.iconRes,
                    tint = it.tint,
                    onClick = {
                        focusManager.clearFocus()
                        it.action()
                    }
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors().copy(
            containerColor = ColorBackground.Background_700,
            navigationIconContentColor = ColorGray.Gray_700
        )
    )
}
package com.jie.ondot.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun ODWebView(
    modifier: Modifier = Modifier,
    url: String
)

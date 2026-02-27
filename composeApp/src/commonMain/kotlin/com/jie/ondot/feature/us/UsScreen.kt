package com.jie.ondot.feature.us

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.theme.OnDotTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun UsScreen(
    navController: NavController,
    viewModel: UsViewModel = koinViewModel(),
) {
    BaseScreen(
        viewModel = viewModel,
    ) { uiState ->
        UsScreenContent(
            uiState = uiState
        )
    }
}

@Composable
fun UsScreenContent(
    uiState: UsUiState,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ODTopBar(
            title = TopBarItem.Title("우리"),
            readingItem = null
        )
        Box(modifier = Modifier.fillMaxSize()) {
            // TODO: UI 구현
        }
    }
}

@Preview
@Composable
private fun UsScreenPreview() {
    OnDotTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            UsScreenContent(
                uiState = UsUiState()
            )
        }
    }
}


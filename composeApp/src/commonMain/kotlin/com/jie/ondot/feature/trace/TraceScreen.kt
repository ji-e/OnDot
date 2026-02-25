package com.jie.ondot.feature.trace

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.feature.trace.component.TraceLazyColumn
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TraceScreen(
    navController: NavController,
    viewModel: TraceViewModel = koinViewModel(),
) {
    BaseScreen(
        viewModel = viewModel,
    ) { uiState ->
        Column(modifier = Modifier.fillMaxSize()) {
            ODTopBar(
                title = TopBarItem.Title("흔적"),
                readingItem = null
            )

            TraceLazyColumn(historyList = uiState.historyList)
        }
    }
}

package com.jie.ondot.feature.more.notice

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.ODWebView
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NoticeScreen(
    navController: NavController,
    viewModel: NoticeViewModel = koinViewModel(),
) {
    BaseScreen(
        viewModel = viewModel,
        onSideEffect = { sideEffect ->
            when (sideEffect) {
                is NoticeSideEffect.NavigateBack -> {
                    navController.popBackStack()
                }
            }
        }
    ) { state ->
        NoticeContent(
            state = state,
            onBackClick = { viewModel.navigateBack() }
        )
    }
}

@Composable
private fun NoticeContent(
    state: NoticeUiState,
    onBackClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ODTopBar(
            title = TopBarItem.Title("공지사항"),
            readingItem = TopBarItem.ReadingItem().copy { onBackClick() }
        )
        ODWebView(
            modifier = Modifier.weight(1f),
            url = state.url
        )
    }
}

package com.jie.ondot.feature.more.notificationSetting.breakReminder

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.ODButton
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.model.BreakReminderSetting
import com.jie.ondot.theme.ColorBackground
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BreakReminderScreen(
    navController: NavController,
    viewModel: BreakReminderViewModel = koinViewModel(),
) {
    BaseScreen(
        viewModel = viewModel,
        onSideEffect = { sideEffect ->
            when (sideEffect) {
                is BreakReminderSideEffect.NavigateBack -> navController.popBackStack()
                is BreakReminderSideEffect.ShowError -> {}
            }
        }
    ) { state ->
        BreakReminderContent(
            state = state,
            onBackClick = viewModel::navigateBack,
            onSaveSetting = viewModel::updateSetting
        )
    }
}

@Composable
private fun BreakReminderContent(
    state: BreakReminderUiState,
    onBackClick: () -> Unit,
    onSaveSetting: (Boolean, Long, Long) -> Unit,
) {
    var localSettings by remember { mutableStateOf<BreakReminderSetting?>(null) }
    var isInitialized by remember { mutableStateOf(false) }

    LaunchedEffect(state.settings) {
        if (state.settings != null && !isInitialized) {
            localSettings = state.settings
            isInitialized = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorBackground.Background_700)
    ) {
        ODTopBar(
            title = TopBarItem.Title("휴식 알림 설정"),
            readingItem = TopBarItem.ReadingItem().copy { onBackClick() }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

        }

        ODButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            label = "저장하기",
            onClick = {
                localSettings?.let {
                    onSaveSetting(it.enabled, it.startDate, it.endDate)
                }
            }
        )
    }
}

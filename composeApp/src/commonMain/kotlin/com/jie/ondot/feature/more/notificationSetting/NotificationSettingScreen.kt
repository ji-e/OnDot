package com.jie.ondot.feature.more.notificationSetting

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.feature.more.component.MoreMenu
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NotificationSettingScreen(
    navController: NavController,
    viewModel: NotificationSettingViewModel = koinViewModel(),
) {
    BaseScreen(
        viewModel = viewModel,
        onSideEffect = { sideEffect ->
            when (sideEffect) {
                is NotificationSettingSideEffect.NavigateBack -> navController.popBackStack()
                is NotificationSettingSideEffect.NavigateToSafetyNotificationSetting -> {
                    navController.navigate("more/notificationSetting/safety")
                }
                is NotificationSettingSideEffect.NavigateToDnDNotificationSetting -> {
                    navController.navigate("more/notificationSetting/dnd")
                }
                is NotificationSettingSideEffect.NavigateToBreakReminder -> {
                    navController.navigate("more/notificationSetting/breakReminder")
                }
            }
        }
    ) { state ->
        NotificationSettingContent(
            onBackClick = viewModel::navigateBack,
            onSafetyNotificationClick = viewModel::navigateToSafetyNotificationSetting,
            onDoNotDisturbClick = viewModel::navigateToDnDNotificationSetting,
            onBreakReminderClick = viewModel::navigateToBreakReminder
        )
    }
}

@Composable
private fun NotificationSettingContent(
    onBackClick: () -> Unit,
    onSafetyNotificationClick: () -> Unit,
    onDoNotDisturbClick: () -> Unit,
    onBreakReminderClick: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        ODTopBar(
            title = TopBarItem.Title("알림 설정"),
            readingItem = TopBarItem.ReadingItem().copy { onBackClick() }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                MoreMenu(
                    label = "안심 알림 설정",
                    onClick = onSafetyNotificationClick
                )
                MoreMenu(
                    label = "방해 금지 설정",
                    onClick = onDoNotDisturbClick
                )
                MoreMenu(
                    label = "휴식 알림 설정",
                    onClick = onBreakReminderClick
                )
            }
        }
    }
}

package com.jie.ondot.feature.more.notificationSetting

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.ODText
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.feature.more.component.MoreMenu
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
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
            }
        }
    ) { state ->
        NotificationSettingContent(
            onBackClick = viewModel::navigateBack,
            onSafetyNotificationClick = viewModel::navigateToSafetyNotificationSetting,
            onDoNotDisturbClick = {}
        )
    }
}

@Composable
private fun NotificationSettingContent(
    onBackClick: () -> Unit,
    onSafetyNotificationClick: () -> Unit,
    onDoNotDisturbClick: () -> Unit,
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
            }
        }
    }
}

@Composable
private fun NotificationToggleMenu(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .padding(start = 32.dp, end = 30.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ODText(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f)
        )

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ColorGray.White,
                checkedTrackColor = ColorPrimary.Primary_700,
                uncheckedThumbColor = ColorGray.White,
                uncheckedTrackColor = ColorGray.Gray_300,
                uncheckedBorderColor = ColorGray.Transparent
            )
        )
    }
}

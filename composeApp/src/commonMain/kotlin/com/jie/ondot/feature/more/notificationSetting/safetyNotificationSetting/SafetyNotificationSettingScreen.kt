package com.jie.ondot.feature.more.notificationSetting.safetyNotificationSetting

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.ODButton
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.feature.more.notificationSetting.safetyNotificationSetting.component.SafetyMemberRow
import com.jie.ondot.feature.more.notificationSetting.safetyNotificationSetting.component.SafetyNotificationPermissionBanner
import com.jie.ondot.feature.more.notificationSetting.safetyNotificationSetting.component.SafetyNotificationSettingHeader
import com.jie.ondot.model.SafetySetting
import com.jie.ondot.utils.PhoneUsageTracker
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SafetyNotificationSettingScreen(
    navController: NavController,
    viewModel: SafetyNotificationSettingViewModel = koinViewModel(),
) {
    val phoneUsageTracker: PhoneUsageTracker = koinInject()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.updatePermissionStatus(phoneUsageTracker.hasUsagePermission())
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BaseScreen(
        viewModel = viewModel,
        onSideEffect = { sideEffect ->
            when (sideEffect) {
                is SafetyNotificationSettingSideEffect.NavigateBack -> navController.popBackStack()
                is SafetyNotificationSettingSideEffect.OpenUsageSettings -> {
                    phoneUsageTracker.openUsageSettings()
                }
                is SafetyNotificationSettingSideEffect.ShowError -> {
                    // Error Handling
                }
            }
        }
    ) { state ->
        SafetyNotificationSettingContent(
            state = state,
            onBackClick = viewModel::navigateBack,
            onSaveSettings = viewModel::saveAllSettings,
            onRequestPermission = viewModel::requestUsagePermission
        )
    }
}

@Composable
private fun SafetyNotificationSettingContent(
    state: SafetyNotificationSettingUiState,
    onBackClick: () -> Unit,
    onSaveSettings: (Map<String, SafetySetting>) -> Unit,
    onRequestPermission: () -> Unit,
) {
    var localSettings by remember { mutableStateOf<Map<String, SafetySetting>>(emptyMap()) }
    var isInitialized by remember { mutableStateOf(false) }

    LaunchedEffect(state.settings) {
        if (state.settings.isNotEmpty() && !isInitialized) {
            localSettings = state.settings
            isInitialized = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAF8F4))
    ) {
        ODTopBar(
            title = TopBarItem.Title("안심 알림 설정"),
            readingItem = TopBarItem.ReadingItem().copy { onBackClick() }
        )

        Column(modifier = Modifier.weight(1f)) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                if (!state.isUsagePermissionGranted) {
                    item(key = "permission_banner") {
                        SafetyNotificationPermissionBanner(
                            modifier = Modifier.padding(horizontal = 32.dp),
                            onRequestPermission = onRequestPermission
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }

                item(key = "header") {
                    SafetyNotificationSettingHeader(
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                    Spacer(Modifier.height(24.dp))
                }

                val otherMembers = state.members.filter { it.uid != state.myUid }
                items(
                    items = otherMembers,
                    key = { it.uid }
                ) { member ->
                    val setting = localSettings[member.uid] ?: SafetySetting(targetUid = member.uid)

                    SafetyMemberRow(
                        modifier = Modifier.fillMaxWidth(),
                        name = member.name,
                        setting = setting,
                        onToggle = { enabled ->
                            localSettings = localSettings + (member.uid to setting.copy(enabled = enabled))
                        },
                        onThresholdChange = { hours ->
                            localSettings = localSettings + (member.uid to setting.copy(thresholdHours = hours))
                        }
                    )
                }
            }
        }

        ODButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            label = "저장하기",
            onClick = { onSaveSettings(localSettings) }
        )
    }
}

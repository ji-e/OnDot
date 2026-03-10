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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.feature.more.notificationSetting.safetyNotificationSetting.component.SafetyMemberRow
import com.jie.ondot.feature.more.notificationSetting.safetyNotificationSetting.component.SafetyNotificationPermissionBanner
import com.jie.ondot.feature.more.notificationSetting.safetyNotificationSetting.component.SafetyNotificationSettingHeader
import com.jie.ondot.model.FamilyMember
import com.jie.ondot.model.SafetySetting
import com.jie.ondot.theme.OnDotTheme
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
            onUpdateSetting = viewModel::updateSetting,
            onRequestPermission = viewModel::requestUsagePermission
        )
    }
}

@Composable
private fun SafetyNotificationSettingContent(
    state: SafetyNotificationSettingUiState,
    onBackClick: () -> Unit,
    onUpdateSetting: (String, Boolean, Int) -> Unit,
    onRequestPermission: () -> Unit,
) {
    val otherMembers = remember(state.members, state.myUid) {
        state.members.filter { it.uid != state.myUid }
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

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            if (state.isUsagePermissionGranted.not()) {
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

            items(
                items = otherMembers,
                key = { it.uid },
                contentType = { "member_row" }
            ) { member ->
                val setting = state.settings[member.uid] ?: remember(member.uid) {
                    SafetySetting(targetUid = member.uid)
                }

                SafetyMemberRow(
                    modifier = Modifier.fillMaxWidth(),
                    name = member.name,
                    setting = setting,
                    onToggle = { enabled ->
                        onUpdateSetting(member.uid, enabled, setting.thresholdHours)
                    },
                    onThresholdChange = { hours ->
                        onUpdateSetting(member.uid, setting.enabled, hours)
                    }
                )
            }
        }
    }
}

@Preview
@Composable
private fun SafetyNotificationSettingContentPreview() {
    OnDotTheme {
        SafetyNotificationSettingContent(
            state = SafetyNotificationSettingUiState(
                myUid = "my_uid",
                members = listOf(
                    FamilyMember(uid = "my_uid", name = "나"),
                    FamilyMember(uid = "member1", name = "아빠"),
                    FamilyMember(uid = "member2", name = "엄마")
                ),
                settings = mapOf(
                    "member1" to SafetySetting(
                        targetUid = "member1",
                        enabled = true,
                        thresholdHours = 12
                    ),
                    "member2" to SafetySetting(
                        targetUid = "member2",
                        enabled = false,
                        thresholdHours = 24
                    )
                ),
                isUsagePermissionGranted = false
            ),
            onBackClick = {},
            onUpdateSetting = { _, _, _ -> },
            onRequestPermission = {}
        )
    }
}

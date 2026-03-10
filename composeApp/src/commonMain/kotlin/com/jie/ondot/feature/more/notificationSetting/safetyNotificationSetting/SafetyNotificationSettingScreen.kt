package com.jie.ondot.feature.more.notificationSetting.safetyNotificationSetting

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.ODText
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.model.SafetySetting
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
import com.jie.ondot.utils.PhoneUsageTracker
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SafetyNotificationSettingScreen(
    navController: NavController,
    viewModel: SafetyNotificationSettingViewModel = koinViewModel(),
) {
    // 안드로이드에서만 사용되는 권한 체크 로직 (실제 commonMain에서는 expect/actual 또는 주입 필요)
    // 여기서는 간단히 inject와 DisposableEffect로 구현 예시를 보여줍니다.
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
            modifier = Modifier.fillMaxSize()
        ) {
            // 권한 배너 (안드로이드 전용이며 권한이 없을 때만 표시)
            // iOS에서는 PhoneUsageTracker.hasUsagePermission()이 항상 true를 반환하도록 actual 구현 필요
            if (!state.isUsagePermissionGranted) {
                item {
                    UsagePermissionBanner(onRequestPermission = onRequestPermission)
                    Spacer(Modifier.height(8.dp))
                }
            }

            item {
                // 안내 문구
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                        .background(Color(0xFFF0EBE1), RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    ODText(
                        text = "상대방이 설정한 시간 동안 폰을 사용하지 않으면\n자동으로 안심 알림이 나에게 와요.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF8B7355),
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            // 멤버별 설정 (나 제외)
            val otherMembers = state.members.filter { it.uid != state.myUid }
            items(otherMembers) { member ->
                val setting = state.settings[member.uid] ?: SafetySetting(targetUid = member.uid)

                SafetyMemberRow(
                    name = member.name,
                    setting = setting,
                    onToggle = { enabled ->
                        onUpdateSetting(member.uid, enabled, setting.thresholdHours)
                    },
                    onThresholdChange = { hours ->
                        onUpdateSetting(member.uid, setting.enabled, hours)
                    }
                )

                HorizontalDivider(
                    color = Color(0xFFEEEEEE),
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        }
    }
}

@Composable
private fun UsagePermissionBanner(
    onRequestPermission: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .background(Color(0xFFF0EBE1), RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            ODText(
                text = "더 정확한 안심 알림",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2E2E2E)
            )
            ODText(
                text = "폰 사용 내역 접근을 허용하면\n앱 사용 여부도 감지할 수 있어요",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF8B7355),
            )
        }
        Spacer(Modifier.width(12.dp))
        ODText(
            text = "허용",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFC97D5B),
            modifier = Modifier.clickable { onRequestPermission() }
        )
    }
}

@Composable
private fun SafetyMemberRow(
    name: String,
    setting: SafetySetting,
    onToggle: (Boolean) -> Unit,
    onThresholdChange: (Int) -> Unit,
) {
    val thresholdOptions = listOf(1, 6, 12, 24, 48)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ODText(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2E2E2E)
            )
            Switch(
                checked = setting.enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = ColorPrimary.Primary_700,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = ColorGray.Gray_300,
                    uncheckedBorderColor = Color.Transparent
                )
            )
        }

        // 알림 켜진 경우에만 기준 시간 표시
        AnimatedVisibility(visible = setting.enabled) {
            Column {
                Spacer(Modifier.height(12.dp))
                ODText(
                    text = "기준 시간",
                    style = MaterialTheme.typography.labelSmall,
                    color = ColorGray.Gray_500
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    thresholdOptions.forEach { hours ->
                        val selected = setting.thresholdHours == hours
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (selected) ColorPrimary.Primary_700
                                    else Color(0xFFF0EBE1),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { onThresholdChange(hours) }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            ODText(
                                text = "${hours}시간",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selected) Color.White
                                else Color(0xFF8B7355),
                                fontWeight = if (selected) FontWeight.SemiBold
                                else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}

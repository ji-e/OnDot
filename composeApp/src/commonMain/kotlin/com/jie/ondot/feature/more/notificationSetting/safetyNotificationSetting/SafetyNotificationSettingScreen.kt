package com.jie.ondot.feature.more.notificationSetting.safetyNotificationSetting

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.ODText
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
import ondot.composeapp.generated.resources.Res
import ondot.composeapp.generated.resources.ic_keyboard_arrow_right
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SafetyNotificationSettingScreen(
    navController: NavController,
    viewModel: SafetyNotificationSettingViewModel = koinViewModel(),
) {
    BaseScreen(
        viewModel = viewModel,
        onSideEffect = { sideEffect ->
            when (sideEffect) {
                is SafetyNotificationSettingSideEffect.NavigateBack -> navController.popBackStack()
                is SafetyNotificationSettingSideEffect.OpenContactPicker -> {
                    // TODO: Open Contact Picker
                }
            }
        }
    ) { state ->
        SafetyNotificationSettingContent(
            state = state,
            onBackClick = viewModel::navigateBack,
            onToggleEnabled = viewModel::onSafetyNotificationToggle,
            onMinutesSelected = viewModel::onMinutesSelected,
            onGuardianInfoClick = viewModel::onGuardianInfoClick
        )
    }
}

@Composable
private fun SafetyNotificationSettingContent(
    state: SafetyNotificationSettingUiState,
    onBackClick: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onMinutesSelected: (Int) -> Unit,
    onGuardianInfoClick: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        ODTopBar(
            title = TopBarItem.Title("안심 알림 설정"),
            readingItem = TopBarItem.ReadingItem().copy { onBackClick() }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                SafetyNotificationToggle(
                    enabled = state.isSafetyNotificationEnabled,
                    onToggle = onToggleEnabled
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    thickness = 1.dp,
                    color = ColorGray.Gray_200
                )

                TimeSelectionSection(
                    selectedMinutes = state.selectedMinutes,
                    onMinutesSelected = onMinutesSelected
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    thickness = 1.dp,
                    color = ColorGray.Gray_200
                )

                GuardianInfoSection(
                    name = state.guardianName,
                    phoneNumber = state.guardianPhoneNumber,
                    onClick = onGuardianInfoClick
                )
            }
        }
    }
}

@Composable
private fun SafetyNotificationToggle(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp, horizontal = 32.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            ODText(
                text = "안심 알림",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            ODText(
                text = "외출 후 일정 시간 동안 휴대폰 사용이 없으면 보호자에게 알림을 보냅니다.",
                style = MaterialTheme.typography.bodySmall,
                color = ColorGray.Gray_500
            )
        }

        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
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

@Composable
private fun TimeSelectionSection(
    selectedMinutes: Int,
    onMinutesSelected: (Int) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp, horizontal = 32.dp)
    ) {
        ODText(
            text = "알림 전송 시간",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        val timeOptions = listOf(30, 60, 90, 120)
        timeOptions.forEach { minutes ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onMinutesSelected(minutes) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selectedMinutes == minutes,
                    onClick = { onMinutesSelected(minutes) },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = ColorPrimary.Primary_700,
                        unselectedColor = ColorGray.Gray_400
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                ODText(
                    text = if (minutes < 60) "${minutes}분" else "${minutes / 60}시간 ${if (minutes % 60 != 0) "${minutes % 60}분" else ""}",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
private fun GuardianInfoSection(
    name: String,
    phoneNumber: String,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp, horizontal = 32.dp)
    ) {
        ODText(
            text = "알림 받을 보호자",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ColorGray.Gray_100)
                .clickable { onClick() }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                ODText(
                    text = name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                ODText(
                    text = phoneNumber,
                    style = MaterialTheme.typography.bodySmall,
                    color = ColorGray.Gray_500
                )
            }

            Icon(
                painter = painterResource(Res.drawable.ic_keyboard_arrow_right),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = ColorGray.Gray_400
            )
        }
    }
}

package com.jie.ondot.feature.more.notificationSetting.dndNotificationSetting

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.ODButton
import com.jie.ondot.component.TimePickerDialog
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.feature.more.notificationSetting.dndNotificationSetting.component.DnDNotificationSettingHeader
import com.jie.ondot.feature.more.notificationSetting.dndNotificationSetting.component.DnDSetting
import com.jie.ondot.feature.more.notificationSetting.dndNotificationSetting.component.DnDTime
import com.jie.ondot.model.DnDNotificationSetting
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DnDNotificationSettingScreen(
    navController: NavController,
    viewModel: DnDNotificationSettingViewModel = koinViewModel(),
) {
    BaseScreen(
        viewModel = viewModel,
        onSideEffect = { sideEffect ->
            when (sideEffect) {
                is DnDNotificationSettingSideEffect.NavigateBack -> navController.popBackStack()
                is DnDNotificationSettingSideEffect.ShowError -> {
                    // Error Handling
                }
            }
        }
    ) { state ->
        DnDNotificationSettingContent(
            state = state,
            onBackClick = viewModel::navigateBack,
            onSaveSetting = viewModel::updateSetting
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DnDNotificationSettingContent(
    state: DnDNotificationSettingUiState,
    onBackClick: () -> Unit,
    onSaveSetting: (Boolean, Int, Int, Int, Int, List<Int>) -> Unit,
) {
    // 서버에서 가져온 데이터가 있으면 그것을 사용하고, 아니면 기본값 사용
    var localSettings by remember { mutableStateOf<DnDNotificationSetting?>(null) }
    var isInitialized by remember { mutableStateOf(false) }

    // 서버 데이터가 로드되었을 때 딱 한 번만 localSettings 초기화
    LaunchedEffect(state.settings) {
        if (state.settings != null && !isInitialized) {
            localSettings = state.settings
            isInitialized = true
        } else if (state.settings == null && !isInitialized) {
            // 데이터가 아예 없는 경우(처음 설정하는 경우) 기본값 세팅
            localSettings = DnDNotificationSetting()
        }
    }

    var showTimePicker by remember { mutableStateOf(false) }
    var isEditingStartTime by remember { mutableStateOf(true) }

    if (showTimePicker) {
        val current = localSettings ?: DnDNotificationSetting()
        val initialHour = if (isEditingStartTime) current.startHour else current.endHour
        val initialMinute = if (isEditingStartTime) current.startMinute else current.endMinute

        val timePickerState = rememberTimePickerState(
            initialHour = initialHour,
            initialMinute = initialMinute,
            is24Hour = false
        )

        TimePickerDialog(
            state = timePickerState,
            title = if (isEditingStartTime) "시작 시간 설정" else "종료 시간 설정",
            onDismissRequest = { showTimePicker = false },
            onConfirm = {
                val updated = if (isEditingStartTime) {
                    current.copy(startHour = timePickerState.hour, startMinute = timePickerState.minute)
                } else {
                    current.copy(endHour = timePickerState.hour, endMinute = timePickerState.minute)
                }
                localSettings = updated
                showTimePicker = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAF8F4))
    ) {
        ODTopBar(
            title = TopBarItem.Title("방해 금지 알림 설정"),
            readingItem = TopBarItem.ReadingItem().copy { onBackClick() }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item(key = "header") {
                    DnDNotificationSettingHeader(
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                }

                item(key = "dnd_setting") {
                    DnDSetting(
                        modifier = Modifier.padding(horizontal = 32.dp),
                        setting = localSettings,
                        onToggle = { enabled ->
                            localSettings = localSettings?.copy(enabled = enabled)
                        }
                    )
                }

                item(key = "dnd_time") {
                    Spacer(Modifier.height(24.dp))
                    DnDTime(
                        setting = localSettings,
                        onTimeClick = { isStart ->
                            isEditingStartTime = isStart
                            showTimePicker = true
                        },
                        onQuickTimeClick = { quickSetting ->
                            localSettings = localSettings?.copy(
                                startHour = quickSetting.startHour,
                                startMinute = quickSetting.startMinute,
                                endHour = quickSetting.endHour,
                                endMinute = quickSetting.endMinute
                            )
                        },
                        onDaysChange = { days ->
                            localSettings = localSettings?.copy(days = days)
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
            onClick = {
                localSettings?.let {
                    onSaveSetting(
                        it.enabled,
                        it.startHour,
                        it.startMinute,
                        it.endHour,
                        it.endMinute,
                        it.days
                    )
                }
            }
        )
    }
}

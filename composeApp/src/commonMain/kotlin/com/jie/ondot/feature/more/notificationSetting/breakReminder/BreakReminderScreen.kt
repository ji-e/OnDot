package com.jie.ondot.feature.more.notificationSetting.breakReminder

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
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.ODButton
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.feature.more.notificationSetting.breakReminder.component.BreakReminderDate
import com.jie.ondot.feature.more.notificationSetting.breakReminder.component.BreakReminderDateRangePicker
import com.jie.ondot.feature.more.notificationSetting.breakReminder.component.BreakReminderHeader
import com.jie.ondot.feature.more.notificationSetting.breakReminder.component.BreakReminderSettingToggle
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BreakReminderContent(
    state: BreakReminderUiState,
    onBackClick: () -> Unit,
    onSaveSetting: (Boolean, Long, Long) -> Unit,
) {
    var localSettings by remember { mutableStateOf<BreakReminderSetting?>(null) }
    var isInitialized by remember { mutableStateOf(false) }

    val dateRangePickerState = rememberDateRangePickerState(
        initialSelectedStartDateMillis = localSettings?.startDate,
        initialSelectedEndDateMillis = localSettings?.endDate
    )

    LaunchedEffect(state.settings) {
        if (state.settings != null && !isInitialized) {
            localSettings = state.settings
            isInitialized = true
        }
    }

    LaunchedEffect(dateRangePickerState) {
        snapshotFlow { dateRangePickerState.selectedStartDateMillis to dateRangePickerState.selectedEndDateMillis }
            .collect { (start, end) ->
                if (start != null && end != null) {
                    localSettings = localSettings?.copy(startDate = start, endDate = end)
                }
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
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item {
                    BreakReminderHeader(
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                }

                item {
                    BreakReminderSettingToggle(
                        modifier = Modifier.padding(horizontal = 32.dp),
                        setting = localSettings,
                        onToggle = { enabled ->
                            localSettings = localSettings?.copy(enabled = enabled)
                        }
                    )
                    Spacer(Modifier.height(24.dp))
                }

                item {
                    localSettings?.let { settings ->
                        BreakReminderDate(
                            enabled = settings.enabled,
                            startDate = settings.startDate,
                            endDate = settings.endDate,
                        )
                    }
                }

                item {
                    localSettings?.let { settings ->
                        if (settings.enabled) {
                            BreakReminderDateRangePicker(
                                modifier = Modifier.padding(horizontal = 32.dp),
                                state = dateRangePickerState
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))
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
                    onSaveSetting(it.enabled, it.startDate, it.endDate)
                }
            }
        )
    }
}

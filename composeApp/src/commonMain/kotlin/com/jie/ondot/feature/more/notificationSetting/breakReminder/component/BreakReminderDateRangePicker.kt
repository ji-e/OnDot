package com.jie.ondot.feature.more.notificationSetting.breakReminder.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DateRangePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.jie.ondot.theme.ColorBackground
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreakReminderDateRangePicker(
    state: DateRangePickerState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(400.dp)
            .clip(RoundedCornerShape(8.dp))
    ) {
        DateRangePicker(
            state = state,
            colors = DatePickerDefaults.colors(
                containerColor = ColorBackground.Background_400,
                dayContentColor = ColorGray.Gray_700,
                weekdayContentColor = ColorGray.Gray_500,
                subheadContentColor = ColorGray.Gray_500,
                selectedDayContentColor = ColorGray.White,
                selectedDayContainerColor = ColorPrimary.Primary_500,
                todayContentColor = ColorPrimary.Primary_700,
                dayInSelectionRangeContentColor = ColorPrimary.Primary_700,
                dayInSelectionRangeContainerColor = ColorBackground.Background_600
            ),
            showModeToggle = false,
            title = null,
            headline = null,
            modifier = Modifier.fillMaxSize()
        )
    }
}

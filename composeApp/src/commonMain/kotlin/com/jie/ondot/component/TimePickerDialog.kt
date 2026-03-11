package com.jie.ondot.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
import com.jie.ondot.theme.noRippleClickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    title: String = "시간 설정",
    state: TimePickerState,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .fillMaxWidth()
                .wrapContentHeight()
                .clip(RoundedCornerShape(24.dp))
                .background(ColorGray.White),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ODText(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(24.dp))
                TimeInput(
                    state = state,
                    colors = TimePickerDefaults.colors().copy(
                        selectorColor = ColorPrimary.Primary_700,
                        periodSelectorBorderColor = ColorPrimary.Primary_700,
                        periodSelectorSelectedContainerColor = ColorPrimary.Primary_700,
                        periodSelectorUnselectedContainerColor = ColorGray.White,
                        periodSelectorUnselectedContentColor = ColorGray.Gray_500,
                        periodSelectorSelectedContentColor = ColorGray.White,
                        timeSelectorSelectedContainerColor = ColorGray.White,
                        timeSelectorUnselectedContainerColor = ColorGray.White,
                        timeSelectorUnselectedContentColor = ColorGray.Gray_500,
                        clockDialSelectedContentColor = ColorGray.White,
                    )
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .background(ColorGray.Gray_100)
                        .noRippleClickable { onDismissRequest() },
                    contentAlignment = Alignment.Center
                ) {
                    ODText(
                        text = "취소",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = ColorGray.Gray_600
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .background(ColorPrimary.Primary_700)
                        .noRippleClickable { onConfirm() },
                    contentAlignment = Alignment.Center
                ) {
                    ODText(
                        text = "확인",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = ColorGray.White
                    )
                }
            }
        }
    }
}
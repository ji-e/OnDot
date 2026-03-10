package com.jie.ondot.feature.more.notificationSetting.safetyNotificationSetting.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODText
import com.jie.ondot.model.SafetySetting
import com.jie.ondot.theme.ColorBackground
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary

private val ThresholdOptions = listOf(6, 12, 24, 48, 168)
private val ItemShape = RoundedCornerShape(8.dp)
private val ThresholdLabels = ThresholdOptions.associateWith { hours ->
    if (hours >= 168) "${hours / 168}주일" else "${hours}시간"
}

@Composable
fun SafetyMemberRow(
    modifier: Modifier = Modifier,
    name: String,
    setting: SafetySetting,
    onToggle: (Boolean) -> Unit,
    onThresholdChange: (Int) -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 32.dp, end = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ODText(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )

            Switch(
                checked = setting.enabled,
                onCheckedChange = onToggle,
                modifier = Modifier.scale(0.7f),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = ColorPrimary.Primary_700,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = ColorGray.Gray_300,
                    uncheckedBorderColor = Color.Transparent
                ),
            )
        }

        AnimatedVisibility(
            visible = setting.enabled,
            label = "SafetyMemberThresholdVisibility"
        ) {
            Column {
                ODText(
                    text = "기준 시간",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
                Spacer(Modifier.height(8.dp))

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 32.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = ThresholdOptions,
                        key = { it }
                    ) { hours ->
                        ThresholdItem(
                            hours = hours,
                            selected = setting.thresholdHours == hours,
                            onClick = { onThresholdChange(hours) }
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 32.dp),
                    thickness = 1.dp,
                    color = ColorGray.Gray_200
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ThresholdItem(
    hours: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(ItemShape)
            .background(
                color = if (selected) ColorPrimary.Primary_700
                else ColorBackground.Background_400
            )
            .border(
                width = 1.dp,
                color = if (selected) ColorPrimary.Primary_700
                else ColorBackground.Background_500,
                shape = ItemShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        ODText(
            text = ThresholdLabels[hours] ?: "",
            style = MaterialTheme.typography.bodySmall,
            color = if (selected) Color.White else ColorGray.Gray_700,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

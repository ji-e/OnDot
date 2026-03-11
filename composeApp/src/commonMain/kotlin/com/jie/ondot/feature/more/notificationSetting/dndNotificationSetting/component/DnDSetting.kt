package com.jie.ondot.feature.more.notificationSetting.dndNotificationSetting.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODText
import com.jie.ondot.model.DnDNotificationSetting
import com.jie.ondot.theme.ColorBackground
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
import com.jie.ondot.utils.default

@Composable
fun DnDSetting(
    modifier: Modifier = Modifier,
    setting: DnDNotificationSetting?,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(ColorBackground.Background_600, RoundedCornerShape(8.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            ODText(
                text = "방해 금지",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            ODText(
                text = if (setting?.enabled.default()) "지금은 방해 금지 시간이에요." else "지금은 알림 받는 중이에요.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Spacer(Modifier.width(12.dp))

        Switch(
            checked = setting?.enabled.default(),
            onCheckedChange = onToggle,
//            modifier = Modifier.scale(0.7f),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ColorPrimary.Primary_700,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = ColorGray.Gray_300,
                uncheckedBorderColor = Color.Transparent
            ),
        )
    }
}
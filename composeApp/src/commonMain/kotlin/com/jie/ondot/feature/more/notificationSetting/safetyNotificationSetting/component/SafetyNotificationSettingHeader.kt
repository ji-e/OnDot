package com.jie.ondot.feature.more.notificationSetting.safetyNotificationSetting.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODText
import com.jie.ondot.theme.ColorBackground


@Composable
fun SafetyNotificationSettingHeader(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ColorBackground.Background_600, RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        ODText(
            text = "연락이 닿지 않는 만약의 상황을 위해",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(4.dp))

        ODText(
            text = "상대방이 설정한 시간 동안 휴대폰을 사용하지 않으면,\n안부를 확인하실 수 있도록 나에게 알림을 보내드려요.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
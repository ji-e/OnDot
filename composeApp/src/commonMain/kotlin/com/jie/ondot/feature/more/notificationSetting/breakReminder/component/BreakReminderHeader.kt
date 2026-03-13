package com.jie.ondot.feature.more.notificationSetting.breakReminder.component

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
fun BreakReminderHeader(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ColorBackground.Background_600, RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        ODText(
            text = "가족들이 걱정하지 않도록",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(4.dp))

        ODText(
            text = "설정한 기간 동안 가족들에게 '휴식 중' 상태가 자동으로 전달됩니다.\n안심하고 편안한 시간을 보내세요.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

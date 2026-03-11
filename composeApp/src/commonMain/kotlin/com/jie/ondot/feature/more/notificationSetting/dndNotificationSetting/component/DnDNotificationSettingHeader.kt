package com.jie.ondot.feature.more.notificationSetting.dndNotificationSetting.component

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
fun DnDNotificationSettingHeader(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ColorBackground.Background_600, RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        ODText(
            text = "조용한 시간을 위해",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(4.dp))

        ODText(
            text = "설정한 시간 동안은 알림이 울리지 않아요.\n수면 시간이나 집중이 필요한 시간에 활용해 보세요.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

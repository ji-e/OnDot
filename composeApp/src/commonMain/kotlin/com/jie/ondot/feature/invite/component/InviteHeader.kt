package com.jie.ondot.feature.invite.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODText
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.gangwonFontFamily

@Composable
fun InviteHeader() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(32.dp))
        ODText(
            text = "따뜻한 점 하나, 온점",
            style = MaterialTheme.typography.titleMedium,
            fontFamily = gangwonFontFamily(),
            fontWeight = FontWeight.SemiBold,
            color = ColorGray.Gray_600,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        ODText(
            text = "지금 연결해 보세요",
            style = MaterialTheme.typography.headlineMedium,
            fontFamily = gangwonFontFamily(),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

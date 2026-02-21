package com.jie.ondot.feature.auth.component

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

/**
 * 인증 화면의 공통 헤더 (앱 슬로건 및 이름)
 */
@Composable
fun AuthHeader() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(32.dp))
        ODText(
            text = "전화하기엔 바쁘고, 안 하기엔 미안할 때",
            style = MaterialTheme.typography.titleMedium,
            fontFamily = gangwonFontFamily(),
            fontWeight = FontWeight.SemiBold,
            color = ColorGray.Gray_600,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        ODText(
            text = "따뜻한 점 하나, 온점",
            style = MaterialTheme.typography.headlineMedium,
            fontFamily = gangwonFontFamily(),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(48.dp))
    }
}

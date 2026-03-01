package com.jie.ondot.feature.us.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jie.ondot.component.ODText
import com.jie.ondot.theme.ColorBackground
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary

@Composable
fun InviteCode(
    modifier: Modifier = Modifier,
    inviteCode: String? = null,
    onCopy: () -> Unit,
) {
    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(ColorBackground.Background_400)
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (inviteCode == null) return@Column


        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.align(Alignment.TopCenter),
                horizontalAlignment = Alignment.CenterHorizontally){
                ODText(
                    text = "초대 코드",
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                )

                Spacer(Modifier.height(8.dp))

                ODText(
                    text = "초대 코드를 보내 상대방과 연결해 보세요.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ColorGray.Gray_600,
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(ColorBackground.Background_600)
                .clickable {
                    clipboardManager.setText(AnnotatedString(inviteCode))
                    onCopy()
                }
                .padding(horizontal = 32.dp, vertical = 16.dp)
        ) {
            ODText(
                text = inviteCode,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = ColorPrimary.Primary_700,
            )
        }
        Spacer(Modifier.height(8.dp))
        ODText(
            text = "48시간 후 만료돼요",
            color = ColorGray.Gray_500
        )
    }
}

@Preview
@Composable
private fun InviteCodePreview() {
    InviteCode(
        inviteCode = "123456789",
        onCopy = {}
    )
}

package com.jie.ondot.feature.invite.component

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
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODButton
import com.jie.ondot.component.ODText
import com.jie.ondot.theme.ColorBackground
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary

@Composable
fun CreateInviteCodeSection(
    inviteCode: String?,
    onCreateInviteCode: () -> Unit,
    onCopy: () -> Unit,
) {
    val clipboardManager = LocalClipboardManager.current

    Column {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(149.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (inviteCode == null) return@Column

            Spacer(Modifier.height(8.dp))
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

        ODButton(
            label = if (inviteCode == null) "초대 코드 만들기" else "코드 새로 만들기",
            onClick = onCreateInviteCode,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

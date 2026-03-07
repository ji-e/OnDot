package com.jie.ondot.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
import com.jie.ondot.theme.noRippleClickable

@Composable
fun ODDialog(
    onDismissRequest: () -> Unit,
    title: String,
    message: String? = null,
    confirmText: String = "확인",
    cancelText: String? = "취소",
    onConfirm: () -> Unit,
    onCancel: (() -> Unit)? = null,
    properties: DialogProperties = DialogProperties(),
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .clip(RoundedCornerShape(24.dp))
                .background(ColorGray.White),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Content Area
            Column(
                modifier = Modifier
                    .padding(top = 40.dp, bottom = 32.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ODText(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = ColorGray.Gray_700
                )
                if (message != null) {
                    Box(modifier = Modifier.height(8.dp))
                    ODText(
                        text = message,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = ColorGray.Gray_700,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Buttons Area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            ) {
                if (cancelText != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f)
                            .background(ColorGray.Gray_100) // Light Gray background for cancel
                            .noRippleClickable {
                                if (onCancel != null) onCancel()
                                else onDismissRequest()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        ODText(
                            text = cancelText,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = ColorGray.Gray_600
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .background(ColorPrimary.Primary_700) // Lavender color from image
                        .noRippleClickable {
                            onConfirm()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    ODText(
                        text = confirmText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = ColorGray.White
                    )
                }
            }
        }
    }
}

package com.jie.ondot.feature.auth.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODButton
import com.jie.ondot.component.ODText
import com.jie.ondot.component.textField.ODTextField
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
import com.jie.ondot.theme.noRippleClickable
import kotlinx.coroutines.delay

private const val TIME = 300

@Composable
fun CodeInputSection(
    error: String? = null,
    onVerify: (String) -> Unit,
    onRetry: () -> Unit,
    onValueChange: () -> Unit = {},
) {
    var code by remember { mutableStateOf("") }
    var timeLeft by remember { mutableIntStateOf(TIME) }
    val focusManager = LocalFocusManager.current

    // 타이머가 작동 중이고 번호가 6자리일 때만 활성화
    val isEnabled = code.length == 6 && timeLeft > 0

    // 타이머 로직
    LaunchedEffect(Unit) {
        while (timeLeft > 0) {
            delay(1000)
            timeLeft--
        }
    }

    val handleVerify = {
        if (isEnabled) {
            focusManager.clearFocus()
            onVerify(code)
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ODTextField(
            value = code,
            onValueChange = {
                code = it
                onValueChange()
            },
            placeholder = "인증 코드를 입력해 주세요.",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            maxLines = 1,
            maxLength = 6,
            keyboardActions = KeyboardActions(onDone = { handleVerify() }),
            modifier = Modifier.fillMaxWidth(),
            suffix = {
                // 타이머 표시 (분:초 형식)
                val minutes = timeLeft / 60
                val seconds = timeLeft % 60
                val timerText = "${minutes}:${seconds.toString().padStart(2, '0')}"

                ODText(
                    text = timerText,
                    color = if (timeLeft > 0) ColorPrimary.Primary_700 else ColorGray.Gray_400,
                )
            },
            isError = error != null,
            enabled = timeLeft > 0,
            supportingText = if (timeLeft == 0) "인증 시간이 만료되었습니다." else error
        )
        Spacer(Modifier.height(12.dp))
        ODButton(
            label = "확인",
            onClick = handleVerify,
            enabled = isEnabled,
            modifier = Modifier.fillMaxWidth()
        )

        if (timeLeft <= TIME - 60) {
            ODText(
                text = "재전송",
                modifier = Modifier
                    .padding(top = 12.dp)
                    .noRippleClickable() {
                        onRetry()
                        timeLeft = TIME
                    }
            )
        }
    }
}

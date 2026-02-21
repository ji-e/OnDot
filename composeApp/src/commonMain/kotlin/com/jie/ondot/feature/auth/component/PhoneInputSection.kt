package com.jie.ondot.feature.auth.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODButton
import com.jie.ondot.component.textField.ODTextField

@Composable
fun PhoneInputSection(
    phone: String,
    onSendCode: (String) -> Unit,
) {
    var phone by remember { mutableStateOf(phone) }
    val focusManager = LocalFocusManager.current
    val isEnabled = phone.isNotBlank()

    val handleSend = {
        if (isEnabled) {
            focusManager.clearFocus()
            onSendCode(phone)
        }
    }

    Column {
        ODTextField(
            value = phone,
            onValueChange = { phone = it },
            label = "전화번호",
            placeholder = "전화번호를 입력해 주세요.",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Done
            ),
            maxLines = 1,
            maxLength = 11,
            keyboardActions = KeyboardActions(onDone = { handleSend() }),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        ODButton(
            label = "인증 코드 받기",
            onClick = handleSend,
            modifier = Modifier.fillMaxWidth(),
            enabled = isEnabled
        )
    }
}

package com.jie.ondot.feature.invite.component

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
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODButton
import com.jie.ondot.component.textField.ODTextField

@Composable
fun ReceivedInviteCodeSection(
    error: String? = null,
    onConnect: (String) -> Unit,
) {
    var inviteCode by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val isEnabled = inviteCode.length == 6

    val handleSave = {
        if (isEnabled) {
            focusManager.clearFocus()
            onConnect(inviteCode)
        }
    }

    Column {
        Spacer(Modifier.height(48.dp))
        ODTextField(
            value = inviteCode,
            onValueChange = { inviteCode = it.uppercase() },
            label = "초대 코드",
            placeholder = "초대 코드 6자리를 입력해 주세요.",
            maxLines = 1,
            maxLength = 6,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { handleSave() }),
            modifier = Modifier.fillMaxWidth(),
            isError = error != null,
            supportingText = error
        )
        Spacer(Modifier.height(12.dp))
        ODButton(
            label = "연결하기",
            onClick = handleSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = isEnabled
        )
    }
}
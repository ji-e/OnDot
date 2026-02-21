package com.jie.ondot.feature.auth.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODButton
import com.jie.ondot.component.ODText
import com.jie.ondot.component.textField.ODTextField
import com.jie.ondot.theme.noRippleClickable

@Composable
fun NameInputSection(
    onSaveName: (String) -> Unit,
    onSignOut: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val isEnabled = name.isNotBlank()

    val handleSave = {
        if (isEnabled) {
            focusManager.clearFocus()
            onSaveName(name)
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ODTextField(
            value = name,
            onValueChange = { name = it },
            label = "닉네임",
            placeholder = "닉네임을 입력해 주세요.",
            maxLines = 1,
            maxLength = 10,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { handleSave() }),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        ODButton(
            label = "시작하기",
            onClick = handleSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = isEnabled
        )
        ODText(
            text = "로그아웃",
            modifier = Modifier
                .padding(top = 12.dp)
                .noRippleClickable() {
                    onSignOut()
                }
        )
    }
}

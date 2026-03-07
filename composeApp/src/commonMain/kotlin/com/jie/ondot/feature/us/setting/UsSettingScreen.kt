package com.jie.ondot.feature.us.setting

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.ODButton
import com.jie.ondot.component.ODText
import com.jie.ondot.component.textField.ODTextField
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.OnDotTheme
import com.jie.ondot.theme.noRippleClickable
import ondot.composeapp.generated.resources.Res
import ondot.composeapp.generated.resources.ic_keyboard_arrow_right
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun UsSettingScreen(
    navController: NavController,
    viewModel: UsSettingViewModel = koinViewModel(),
) {

    BaseScreen(
        viewModel = viewModel,
        onSideEffect = { sideEffect ->
            when (sideEffect) {
                UsSettingSideEffect.Back -> navController.popBackStack()
                UsSettingSideEffect.NavigateToInvite -> {
                    navController.navigate("pair") {
                        popUpTo("auth") { inclusive = false }
                    }
                }
            }
        }
    ) { uiState ->
        UsSettingScreenContent(
            uiState = uiState,
            onNameChange = viewModel::onNameChange,
            onBack = { navController.popBackStack() },
            onSave = viewModel::saveNickname,
            onLeaveFamily = viewModel::leaveFamily
        )
    }
}

@Composable
private fun UsSettingScreenContent(
    uiState: UsSettingUiState,
    onNameChange: (TextFieldValue) -> Unit,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onLeaveFamily: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        val title = when {
            uiState.fromAccountSetting -> "이름 수정"
            uiState.isMe -> "나"
            else -> uiState.initialName
        }

        ODTopBar(
            title = TopBarItem.Title(title),
            readingItem = TopBarItem.ReadingItem(action = onBack),
        )

        Column(
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .weight(1f)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            ODTextField(
                value = uiState.name,
                onValueChange = onNameChange,
                label = "이름",
                placeholder = uiState.originName,
                maxLength = 10,
                isCount = true
            )

            if (uiState.isMe && uiState.fromAccountSetting.not()) {
                Row(
                    modifier = Modifier.align(Alignment.End)
                        .noRippleClickable(onClick = onLeaveFamily),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ODText(
                        text = "구성원 나가기",
                        style = MaterialTheme.typography.bodySmall,
                        color = ColorGray.Gray_500
                    )
                    Icon(
                        painter = painterResource(Res.drawable.ic_keyboard_arrow_right),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = ColorGray.Gray_500
                    )
                }
            }
        }

        ODButton(
            modifier = Modifier
                .padding(32.dp)
                .fillMaxWidth(),
            label = "저장하기",
            enabled = uiState.isChanged,
            onClick = onSave
        )
    }
}

@Preview
@Composable
private fun UsSettingScreenContentPreview() {
    OnDotTheme {
        UsSettingScreenContent(
            uiState = UsSettingUiState(
                name = TextFieldValue("홍길동"),
                initialName = "이름없음",
                originName = "길동이",
                isMe = true
            ),
            onNameChange = {},
            onBack = {},
            onSave = {},
            onLeaveFamily = {}
        )
    }
}

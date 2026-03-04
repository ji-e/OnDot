package com.jie.ondot.feature.us.setting

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.ODButton
import com.jie.ondot.component.textField.ODTextField
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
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
            }
        }
    ) { uiState ->
        UsSettingScreenContent(
            uiState = uiState,
            onNameChange = viewModel::onNameChange,
            onBack = { navController.popBackStack() },
            onSave = viewModel::saveNickname
        )
    }
}

@Composable
private fun UsSettingScreenContent(
    uiState: UsSettingUiState,
    onNameChange: (TextFieldValue) -> Unit,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ODTopBar(
            title = TopBarItem.Title("${uiState.initialName} 이름 변경"),
            readingItem = TopBarItem.ReadingItem(action = onBack),
        )

        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .weight(1f)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            ODTextField(
                value = uiState.name,
                onValueChange = onNameChange,
                label = "이름",
                placeholder = "변경할 이름을 입력해주세요",
                maxLength = 10,
                isCount = true
            )
        }

        ODButton(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            label = "저장하기",
            enabled = uiState.isChanged,
            onClick = onSave
        )
    }
}

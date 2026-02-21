package com.jie.ondot.feature.join

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODButton
import com.jie.ondot.component.ODText
import com.jie.ondot.component.textField.ODTextField
import com.jie.ondot.theme.ColorPrimary
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun JoinScreen(
    uid: String,
    onJoinSuccess: () -> Unit,
    viewModel: JoinViewModel = koinViewModel()
) {
    val uiState by viewModel.container.uiState.collectAsState()
    var name by remember { mutableStateOf("") }

    // 성공 시 화면 전환
    LaunchedEffect(uiState) {
        if (uiState is JoinUiState.Success) {
            onJoinSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.ime)
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(100.dp))

            // 점 아이콘 (AuthScreen과 통일감 유지)
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(ColorPrimary.Primary_700, CircleShape)
            )

            Spacer(Modifier.height(32.dp))

            ODText(
                text = "반가워요!",
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(12.dp))

            ODText(
                text = "가족에게 표시될 이름을 알려주세요",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(48.dp))

            AnimatedContent(
                targetState = uiState,
                transitionSpec = {
                    fadeIn().togetherWith(fadeOut())
                        .using(SizeTransform(clip = false))
                },
                label = "JoinContentTransition"
            ) { state ->
                JoinContent(
                    state = state,
                    name = name,
                    onNameChange = { 
                        name = it
                        if (state is JoinUiState.Error) viewModel.resetError()
                    },
                    onStart = { viewModel.saveName(uid, name) }
                )
            }
        }
    }
}

@Composable
private fun JoinContent(
    state: JoinUiState,
    name: String,
    onNameChange: (String) -> Unit,
    onStart: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        ODTextField(
            value = name,
            onValueChange = onNameChange,
            placeholder = "이름 또는 호칭을 입력해 주세요.",
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (state is JoinUiState.Error) {
            Spacer(Modifier.height(8.dp))
            ODText(
                text = state.message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Spacer(Modifier.height(28.dp))

        ODButton(
            label = "시작하기",
            onClick = onStart,
            enabled = name.isNotBlank() && state !is JoinUiState.Loading,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

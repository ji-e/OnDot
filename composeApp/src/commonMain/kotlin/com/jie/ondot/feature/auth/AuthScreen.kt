package com.jie.ondot.feature.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jie.ondot.base.collectSideEffect
import com.jie.ondot.feature.join.JoinScreen
import com.jie.ondot.component.ODButton
import com.jie.ondot.component.ODText
import com.jie.ondot.component.textField.ODTextField
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.theme.ColorPrimary
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.koin.compose.koinInject

@OptIn(ExperimentalResourceApi::class, ExperimentalComposeUiApi::class)
@Composable
fun AuthScreen(
    viewModel: AuthViewModel = koinInject(),
) {
    val uiState by viewModel.container.uiState.collectAsState()

    // SideEffect를 수집하여 NavigateToJoin 이벤트를 처리합니다.
    viewModel.collectSideEffect { sideEffect ->
        when (sideEffect) {
            is AuthSideEffect.NavigateToJoin -> {
                // 인증 성공 시 추가로 필요한 일회성 작업이 있다면 여기에 작성합니다.
            }
        }
    }

    val showBackButton = uiState !is AuthUiState.Initial && uiState !is AuthUiState.Login && uiState !is AuthUiState.Authenticated

    // 1. 바운스 애니메이션 상태
    val bounceOffset = remember { Animatable(0f) }
    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Initial) {
            repeat(3) {
                bounceOffset.animateTo(-30f, tween(300, easing = FastOutSlowInEasing))
                bounceOffset.animateTo(0f, tween(300, easing = FastOutSlowInEasing))
            }
        } else {
            bounceOffset.snapTo(0f)
        }
    }

    // 2. 점 개수 결정
    val dotCount = when (uiState) {
        is AuthUiState.Initial, is AuthUiState.Login -> 1
        is AuthUiState.PhoneInput -> 2
        is AuthUiState.CodeInput, is AuthUiState.Loading, is AuthUiState.Authenticated -> 3
        else -> 1
    }

    ODTopBar(
        title = TopBarItem.Title(""),
        readingItem = if (showBackButton) TopBarItem.ReadingItem { viewModel.onBack() } else null
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets(0, 0, 0, 0))
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        val screenHeight = maxHeight
        val topSpacerHeight by animateDpAsState(
            targetValue = if (uiState is AuthUiState.Initial) (screenHeight / 2 - 20.dp) else 100.dp,
            animationSpec = tween(800, easing = FastOutSlowInEasing),
            label = "TopSpacerAnimation"
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(topSpacerHeight))

            // 점 애니메이션 컴포넌트
            AuthDots(dotCount = dotCount, bounceOffset = bounceOffset.value)

            // 메인 콘텐츠 (Initial 상태가 아닐 때 노출)
            AnimatedVisibility(
                visible = uiState !is AuthUiState.Initial,
                enter = fadeIn(tween(500, 300)) + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AuthHeader()

                    AnimatedContent(
                        targetState = uiState,
                        transitionSpec = {
                            fadeIn(tween(300)).togetherWith(fadeOut(tween(300)))
                                .using(SizeTransform(clip = false))
                        },
                        label = "AuthContentTransition"
                    ) { state ->
                        AuthContentSwitcher(
                            state = state,
                            viewModel = viewModel
                        )
                    }

                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
private fun AuthDots(dotCount: Int, bounceOffset: Float) {
    var displayedDotCount by remember { mutableStateOf(dotCount) }
    val dotSpacing = remember { Animatable(8f) }

    LaunchedEffect(dotCount) {
        if (dotCount != displayedDotCount) {
            dotSpacing.animateTo(-16f, tween(200, easing = FastOutSlowInEasing))
            displayedDotCount = dotCount
            dotSpacing.animateTo(8f, tween(200, easing = FastOutSlowInEasing))
        }
    }

    Row(
        modifier = Modifier.offset { IntOffset(0, bounceOffset.dp.roundToPx()) },
        horizontalArrangement = Arrangement.spacedBy(dotSpacing.value.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(displayedDotCount) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(ColorPrimary.Primary_700, CircleShape)
            )
        }
    }
}

@Composable
private fun AuthHeader() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(32.dp))
        ODText(
            text = "전화하기엔 바쁘고, 안 하기엔 미안할 때",
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))
        ODText(
            text = "따뜻한 점 하나, 온점",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(48.dp))
    }
}

@Composable
private fun AuthContentSwitcher(
    state: AuthUiState,
    viewModel: AuthViewModel,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (state) {
            is AuthUiState.Login -> {
                Spacer(Modifier.height(84.dp))
                ODButton(
                    label = "시작하기",
                    onClick = { viewModel.startLogin() },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            is AuthUiState.PhoneInput -> {
                PhoneInputSection(onSendCode = viewModel::sendCode)
            }

            is AuthUiState.CodeInput -> {
                CodeInputSection { code ->
                    viewModel.verifyCode(state.verificationId, code)
                }
            }

            is AuthUiState.Authenticated -> {
                JoinScreen(
                    uid = state.uid,
                    onJoinSuccess = {
                        // 가입 성공 시의 로직
                    }
                )
            }

            is AuthUiState.Loading -> {
                Box(
                    modifier = Modifier.height(132.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFFC97D5B))
                }
            }

            is AuthUiState.Error -> {
                AuthErrorSection(state.message, viewModel::onBack)
            }

            else -> Unit
        }
    }
}

@Composable
private fun AuthErrorSection(message: String, onRetry: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.height(132.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = message, color = Color(0xFFE63946), fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))
        Button(onClick = onRetry) { Text("다시 시도") }
    }
}

@Composable
private fun PhoneInputSection(onSendCode: (String) -> Unit) {
    var phone by remember { mutableStateOf("") }
    Column {
        ODTextField(
            value = phone,
            onValueChange = { if (it.length <= 13) phone = it },
            placeholder = "전화번호를 입력해 주세요.",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(28.dp))
        ODButton(
            label = "인증 코드 받기",
            onClick = { onSendCode(phone) },
            modifier = Modifier.fillMaxWidth(),
            enabled = phone.isNotBlank()
        )
    }
}

@Composable
private fun CodeInputSection(onVerify: (String) -> Unit) {
    var code by remember { mutableStateOf("") }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ODTextField(
            value = code,
            onValueChange = { if (it.length <= 6) code = it },
            placeholder = "인증 코드를 입력해 주세요.",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(28.dp))
        ODButton(
            label = "확인",
            onClick = { onVerify(code) },
            enabled = code.length == 6,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

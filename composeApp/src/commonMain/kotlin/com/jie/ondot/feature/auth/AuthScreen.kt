@file:OptIn(ExperimentalComposeUiApi::class)

package com.jie.ondot.feature.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.jie.ondot.base.BackHandlerWrapper
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.ODButton
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.component.topbar.topBarHeight
import com.jie.ondot.feature.auth.component.AuthDots
import com.jie.ondot.feature.auth.component.AuthHeader
import com.jie.ondot.feature.auth.component.CodeInputSection
import com.jie.ondot.feature.auth.component.NameInputSection
import com.jie.ondot.feature.auth.component.PhoneInputSection
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AuthScreen(
    navController: NavController,
    viewModel: AuthViewModel = koinViewModel(),
) {

    BackHandlerWrapper {
        viewModel.handleBack()
    }

    BaseScreen(
        viewModel = viewModel,
        onSideEffect = { sideEffect ->
            when (sideEffect) {
                is AuthSideEffect.ExitApp -> {
                    navController.popBackStack()
                }

                is AuthSideEffect.NavigateToPair -> {
                    navController.navigate("pair") {
                        popUpTo("auth") { inclusive = true }
                    }
                }

                is AuthSideEffect.NavigateToStatus -> {
                    navController.navigate("status/${sideEffect.partnerUid}/${sideEffect.partnerName}") {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            }
        }
    ) { uiState ->
        val bounceOffset = remember { Animatable(0f) }

        // 상태 변경 시마다 애니메이션 리셋 (필요한 경우만)
        LaunchedEffect(uiState) {
            bounceOffset.snapTo(0f)
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            ODTopBar(
                title = TopBarItem.Title(""),
                readingItem =
                    if (uiState.showBackButton) TopBarItem.ReadingItem { viewModel.handleBack() }
                    else null
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .windowInsetsPadding(WindowInsets(0, 0, 0, 0))
                    .imePadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                val screenHeight = maxHeight
                val topSpacerHeight by animateDpAsState(
                    targetValue =
                        if (uiState.step is AuthStep.Initial) (screenHeight / 2 - topBarHeight)
                        else 100.dp,
                    animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
                    label = "TopSpacerAnimation"
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .padding(horizontal = 32.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(Modifier.height(topSpacerHeight))

                    // 진행 상태 점 표시
                    AuthDots(dotCount = uiState.dotCount, bounceOffset = bounceOffset.value)

                    // 초기 화면 이후의 컨텐츠 표시
                    AnimatedVisibility(
                        visible = uiState.step !is AuthStep.Initial,
                        enter = fadeIn(tween(500, 300)) + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AuthHeader()

                            AnimatedContent(
                                targetState = uiState.step,
                                transitionSpec = {
                                    (EnterTransition.None togetherWith ExitTransition.None)
                                        .using(SizeTransform(clip = false))
                                },
                                label = "AuthContentTransition"
                            ) { step ->
                                AuthContentSwitcher(
                                    step = step,
                                    state = uiState,
                                    viewModel = viewModel
                                )
                            }

                            Spacer(Modifier.height(32.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthContentSwitcher(
    step: AuthStep,
    state: AuthUiState,
    viewModel: AuthViewModel,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (step) {
            is AuthStep.SignIn -> {
                Spacer(Modifier.height(101.dp))
                ODButton(
                    label = "시작하기",
                    onClick = viewModel::changeToPhoneInputSection,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            is AuthStep.PhoneInput -> {
                PhoneInputSection(
                    phone = state.phone,
                    onSendCode = viewModel::sendCode
                )
            }

            is AuthStep.CodeInput -> {
                CodeInputSection(
                    error = state.codeInputError,
                    onVerify = { code ->
                        viewModel.verifyCode(state.verificationId, code)
                    },
                    onRetry = {
                        viewModel.sendCode(state.phone)
                    },
                    onValueChange = viewModel::clearCodeError

                )
            }

            is AuthStep.NameInput -> {
                NameInputSection(
                    onSaveName = viewModel::saveName,
                    onSignOut = viewModel::signOut
                )
            }

            else -> Unit
        }
    }
}

package com.jie.ondot.base

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import io.github.alexzhirkevich.compottie.Compottie
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter
import kotlinx.coroutines.launch
import ondot.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi

/**
 * 모든 화면의 공통 로직(로딩, 스낵바, 키보드 제어 등)을 처리하는 BaseScreen 입니다.
 *
 * @param viewModel 해당 화면의 ViewModel
 * @param onBack 뒤로가기 처리가 필요한 경우 호출되는 콜백
 * @param onSideEffect 추가적인 SideEffect 처리가 필요한 경우 호출되는 콜백
 * @param content 화면에 표시할 실제 UI 컨텐츠
 */
@Composable
fun <S : UiState> BaseScreen(
    viewModel: BaseViewModel<S>,
    onBack: (() -> Unit)? = null,
    onSideEffect: (suspend (UiSideEffect) -> Unit)? = null,
    content: @Composable (state: S) -> Unit,
) {
    val uiState by viewModel.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    var isShowLoading by remember { mutableStateOf(false) }

    // SideEffect 처리 통합
    viewModel.collectSideEffect { sideEffect ->
        // 공통 SideEffect 처리
        when (sideEffect) {
            is BaseUiSideEffect.ShowLoading -> {
                isShowLoading = sideEffect.isShowLoading
            }

            is BaseUiSideEffect.ShowSnackbar -> {
                scope.launch {
                    snackbarHostState.showSnackbar(message = sideEffect.message)
                }
                if (sideEffect.triggerBack) onBack?.invoke()
            }

            is BaseUiSideEffect.ShowSnackbarWithAction -> {
                scope.launch {
                    val result = snackbarHostState.showSnackbar(
                        message = sideEffect.message,
                        actionLabel = sideEffect.actionLabel
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        sideEffect.onAction()
                    }
                }
            }

            is BaseUiSideEffect.HideKeyboard -> {
                focusManager.clearFocus()
            }

            else -> Unit
        }
        
        // 추가 SideEffect 처리 (AuthSideEffect 등)
        onSideEffect?.invoke(sideEffect)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding() // 하단 내비게이션 바만 겹치지 않도록 수정
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { focusManager.clearFocus() }
            )
    ) {
        // 실제 화면 컨텐츠
        content(uiState)

        // 스낵바 표시
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .padding(bottom = 100.dp)
                .align(Alignment.BottomCenter)
        )

        // 로딩 화면
        if (isShowLoading) {
            LoadingOverlay()
        }
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
private fun LoadingOverlay() {
    val composition by rememberLottieComposition {
        LottieCompositionSpec.JsonString(
            Res.readBytes("files/loading.json").decodeToString()
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            // 로딩 중에는 다른 UI와 상호작용할 수 없도록 클릭 이벤트를 소비합니다.
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { /* 로딩 중 클릭 방지 */ }
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = rememberLottiePainter(
                composition = composition,
                iterations = Compottie.IterateForever
            ),
            contentDescription = "Loading",
            modifier = Modifier.size(300.dp)
        )
    }
}

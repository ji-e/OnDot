package com.jie.ondot.base

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

/**
 * MVI 패턴을 적용한 화면의 기본 클래스입니다.
 * ViewModel을 상속받아 화면 전환을 관리하고, ContainerHost를 구현하여 UI 상태와 이벤트를 처리합니다.
 *
 * @param S 이 화면에서 사용할 UI 상태(UiState)의 타입
 */
abstract class BaseViewModel<S : UiState> : ViewModel(), ContainerHost<S> {

    /**
     * KMP 환경에 맞는 CoroutineScope를 생성합니다.
     */
    protected val screenScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    protected val ioScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    /**
     * 화면의 초기 UI 상태를 정의합니다.
     */
    abstract val initialState: S

    /**
     * MVI 컨테이너의 인스턴스입니다.
     */
    override val container: Container<S> by lazy {
        RealContainer(initialState = initialState)
    }

    /**
     * UI 상태를 업데이트하는 함수입니다.
     */
    fun reduceState(
        uiState: (uiState: S) -> S,
    ) = event {
        reduceState { currentState -> uiState(currentState) }
    }

    /**
     * 일회성 이벤트(SideEffect)를 발생시키는 함수입니다.
     */
    protected fun <SEU> postSideEffect(
        postFunc: suspend (state: S) -> SEU,
    ) = event {
        screenScope.launch {
            val sideEffectOrUnit = postFunc(state)
            if (sideEffectOrUnit is UiSideEffect) {
                postSideEffect(sideEffectOrUnit)
            }
        }
    }

    /**
     * SideEffect를 초기 상태로 리셋합니다.
     */
    override fun resetSideEffect() = postSideEffect {
        BaseUiSideEffect.Idle
    }

    override fun onCleared() {
        super.onCleared()
        // RealContainer 리소스 정리
        try {
            (container as? RealContainer<S>)?.close()
            screenScope.cancel()
            ioScope.cancel()
        } catch (e: Exception) {
            println("Error closing container: $e")
        }
    }

    fun showLoading(
        isShowLoading: Boolean,
    ) = screenScope.launch {
        // todo: Loading 상태 처리 로직 구현
    }

    fun showSnackbar(
        message: String,
    ) = screenScope.launch {
        // todo: Snackbar 표시 로직 구현
    }

    fun showSnackbarWithAction(
        message: String,
        actionLabel: String,
        onAction: () -> Unit,
    ) = screenScope.launch {
        // todo: 액션 포함 Snackbar 로직 구현
    }

    fun hideKeyboard() = screenScope.launch {
        // todo: 키보드 숨김 로직 구현
    }

    protected fun <T> Flow<T>.apiFlow(
        errorFunc: ((Throwable) -> Unit)? = null,
        successFunc: suspend (T) -> Unit,
    ) {
        this@apiFlow.onStart {
            showLoading(true)
        }.onEach { data ->
            successFunc(data)
            showLoading(false)
        }.catch { e ->
            e.printStackTrace()
            if (errorFunc == null) {
                val finalMessage = "오류가 발생했습니다."
                showSnackbar(message = finalMessage)
            } else {
                errorFunc(e)
            }
            showLoading(false)
        }.onCompletion {
            showLoading(false)
        }.launchIn(ioScope)
    }
}
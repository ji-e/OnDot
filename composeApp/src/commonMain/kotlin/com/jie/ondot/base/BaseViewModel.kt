package com.jie.ondot.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

/**
 * MVI 패턴을 적용한 화면의 기본 클래스입니다.
 */
abstract class BaseViewModel<S : UiState> : ViewModel(), ContainerHost<S> {

    abstract val initialState: S

    override val container: Container<S> by lazy {
        RealContainer(initialState = initialState)
    }

    /**
     * 상태(State)를 업데이트합니다.
     */
    protected fun reduceState(reducer: (S) -> S) = event {
        reduceState { currentState -> reducer(currentState) }
    }

    /**
     * SideEffect를 발생시킵니다. (suspend 함수 지원)
     */
    protected fun <SEU> postSideEffect(postFunc: suspend (state: S) -> SEU) = event {
        viewModelScope.launch {
            val result = postFunc(state)
            if (result is UiSideEffect) {
                postSideEffect(result)
            }
        }
    }

    override fun resetSideEffect() = postSideEffect { BaseUiSideEffect.Idle }

    override fun onCleared() {
        super.onCleared()
        (container as? RealContainer<S>)?.close()
    }

    // --- 공통 UI 제어 유틸리티 ---
    fun showLoading(isShow: Boolean) = postSideEffect { BaseUiSideEffect.ShowLoading(isShow) }

    fun showSnackbar(message: String) =
        postSideEffect { BaseUiSideEffect.ShowSnackbar(message = message) }

    fun hideKeyboard() = postSideEffect { BaseUiSideEffect.HideKeyboard }

    /**
     * 로딩 표시 및 키보드 제어를 포함하여 안전하게 코루틴을 실행합니다.
     */
    protected fun launchWithLoading(
        shouldHideKeyboard: Boolean = true,
        onError: (suspend (Throwable) -> Unit)? = null,
        block: suspend CoroutineScope.() -> Unit,
    ) {
        viewModelScope.launch {
            if (shouldHideKeyboard) hideKeyboard()
            showLoading(true)
            runCatching {
                block()
            }.onFailure { t ->
                if (onError != null) onError(t)
                else showSnackbar("오류가 발생했습니다. 잠시 후 다시 시도해주세요.")
            }
            showLoading(false)
        }
    }

    /**
     * Result 객체의 성공/실패 처리를 단순화하는 확장 함수입니다.
     */
    protected suspend fun <T> Result<T>.handleResult(
        onError: (suspend (Throwable) -> Unit)? = null,
        onSuccess: suspend (T) -> Unit,
    ) {
        fold(
            onSuccess = { onSuccess(it) },
            onFailure = { t ->
                if (onError != null) onError(t)
                else showSnackbar("오류가 발생했습니다.")
            }
        )
    }

    /**
     * Flow 기반의 API 호출을 처리하며 로딩 및 에러를 관리합니다.
     */
    protected fun <T> Flow<T>.apiFlow(
        useLoading: Boolean = true,
        errorFunc: ((Throwable) -> Unit)? = null,
        successFunc: suspend (T) -> Unit,
    ) {
        this.onStart { if (useLoading) showLoading(true) }
            .onEach { data ->
                successFunc(data)
            }
            .catch { e ->
                if (errorFunc == null) showSnackbar("네트워크 오류가 발생했습니다.")
                else errorFunc(e)
            }
            .onCompletion { if (useLoading) showLoading(false) }
            .launchIn(viewModelScope)
    }
}

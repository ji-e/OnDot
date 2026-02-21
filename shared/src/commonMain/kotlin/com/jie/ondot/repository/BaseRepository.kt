package com.jie.ondot.repository

import io.github.aakira.napier.Napier
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine

abstract class BaseRepository {

    protected val tag: String = this::class.simpleName ?: "Repository"
    protected val line = "--------------------------------------------------------------------------"

    /**
     * 일반 suspend 함수를 안전하게 호출하고 로깅합니다.
     */
    protected suspend fun <T> safeSuspendCall(
        callName: String,
        vararg params: Pair<String, Any?>,
        block: suspend () -> T,
    ): Result<T> {
        val paramString =
            if (params.isNotEmpty()) " | Params: ${params.joinToString { "${it.first}=${it.second}" }}"
            else ""

        Napier.d(line)
        Napier.d("| API Call Started: $callName$paramString", tag = tag)
        Napier.d(line)

        return try {
            val result = block()

            Napier.i(line)
            Napier.i("| API Call Success: $callName -> $result", tag = tag)
            Napier.i(line)

            Result.success(result)
        } catch (e: Exception) {
            Napier.e(line)
            Napier.e("| API Call Failed: $callName$paramString", e, tag = tag)
            Napier.e(line)

            Result.failure(e)
        }
    }

    /**
     * 콜백 기반의 비동기 API를 안전하게 호출하고 로깅합니다.
     */
    protected suspend fun <T> safeCallbackCall(
        callName: String,
        vararg params: Pair<String, Any?>,
        block: (CancellableContinuation<T>) -> Unit,
    ): Result<T> {
        val paramString =
            if (params.isNotEmpty()) " | Params: ${params.joinToString { "${it.first}=${it.second}" }}"
            else ""

        Napier.d(line)
        Napier.d("| Callback Flow Started: $callName$paramString", tag = tag)
        Napier.d(line)

        return try {
            val result: T = suspendCancellableCoroutine { cont -> block(cont) }

            Napier.i(line)
            Napier.i("| Callback Flow Success: $callName -> $result", tag = tag)
            Napier.i(line)

            Result.success(result)
        } catch (e: Exception) {

            Napier.e(line)
            Napier.e("| Callback Flow Failed: $callName$paramString", e, tag = tag)
            Napier.e(line)

            Result.failure(e)
        }
    }
}

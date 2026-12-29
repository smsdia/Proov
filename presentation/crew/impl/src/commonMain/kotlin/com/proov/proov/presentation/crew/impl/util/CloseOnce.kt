package com.proov.proov.presentation.crew.impl.util

import kotlinx.coroutines.channels.SendChannel

/**
 * 화면을 닫는 부수 효과를 [sideEffects]로 한 번만 보내는 관문. ViewModel마다 하나를 두고 닫을 때 [send]를 부른다.
 * 로드와 다른 요청이 함께 실패해도 화면을 두 번 닫지 않는다.
 */
internal class CloseOnce<T>(private val sideEffects: SendChannel<T>) {
    private var isClosed = false

    suspend fun send(
        sideEffect: T,
    ) {
        if (isClosed) return
        isClosed = true
        sideEffects.send(sideEffect)
    }
}

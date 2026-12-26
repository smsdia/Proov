package com.proov.proov.presentation.crew.impl.model

import com.proov.proov.core.model.exception.ProovException
import org.jetbrains.compose.resources.StringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_error_failed
import proov.presentation.crew.impl.generated.resources.crew_error_network

/** 모임 화면들이 따로 반응하지 않는 실패의 공통 안내 문구. */
internal fun Throwable.toCrewErrorMessage(): StringResource = when (this) {
    is ProovException.NetworkUnavailable -> Res.string.crew_error_network
    else -> Res.string.crew_error_failed
}

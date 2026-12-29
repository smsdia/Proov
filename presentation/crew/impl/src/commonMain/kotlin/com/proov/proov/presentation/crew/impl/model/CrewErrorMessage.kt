package com.proov.proov.presentation.crew.impl.model

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.promise.cheer.model.CheerException
import org.jetbrains.compose.resources.StringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_cheer_error_crew_ended
import proov.presentation.crew.impl.generated.resources.crew_cheer_error_failed
import proov.presentation.crew.impl.generated.resources.crew_error_failed
import proov.presentation.crew.impl.generated.resources.crew_error_network

/** 모임 화면들이 따로 반응하지 않는 실패의 공통 안내 문구. */
internal fun Throwable.toCrewErrorMessage(): StringResource = when (this) {
    is ProovException.NetworkUnavailable -> Res.string.crew_error_network
    else -> Res.string.crew_error_failed
}

/** 응원 보내기에서 화면마다 따로 반응하지 않는 실패의 안내 문구. 종료된 모임과 오프라인은 그에 맞는 문구를 쓴다. */
internal fun Throwable.toCheerErrorMessage(): StringResource = when (this) {
    is CheerException.CrewEnded -> Res.string.crew_cheer_error_crew_ended
    is ProovException.NetworkUnavailable -> Res.string.crew_error_network
    else -> Res.string.crew_cheer_error_failed
}

/** 다시 보내도 소용없는 실패라 응원 바텀시트를 닫아야 하는지 여부. 그 외 실패는 고른 응원을 둔 채 다시 보내게 한다. */
internal val Throwable.closesCheerSheet: Boolean
    get() = this is CheerException

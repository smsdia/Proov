package com.proov.proov.data.crew.repository

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.crew.model.CrewException

/**
 * 모임 서버 오류 코드를 화면이 분기하는 [CrewException]으로 바꾸는 유일한 곳. 코드 목록은 `docs/server/crew.md`.
 * 화면이 따로 반응하지 않는 코드는 [ProovException.Api] 그대로 둔다.
 */
internal fun ProovException.Api.toCrewException(): Exception = when (code) {
    "GROUP_NOT_FOUND" -> CrewException.NotFound(this)
    "GROUP_ENDED" -> CrewException.Ended(this)
    "INVITE_CODE_NOT_FOUND" -> CrewException.InviteCodeNotFound(this)
    "INVITE_CODE_CHANGED" -> CrewException.InviteCodeChanged(this)
    "GROUP_CAPACITY_REACHED" -> CrewException.CapacityReached(this)
    "GROUP_MEMBER_NOT_FOUND" -> CrewException.MemberNotFound(this)
    else -> this
}

/** [block]의 서버 거절을 [CrewException]으로 바꿔 던진다. */
internal suspend inline fun <T> mapCrewErrors(
    block: () -> T,
): T = try {
    block()
} catch (e: ProovException.Api) {
    throw e.toCrewException()
}

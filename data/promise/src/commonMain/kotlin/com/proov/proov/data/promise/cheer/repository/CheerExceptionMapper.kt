package com.proov.proov.data.promise.cheer.repository

import com.proov.proov.core.common.util.suspendRunCatching
import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.promise.cheer.model.CheerException

/**
 * 응원 서버 오류 코드를 화면이 분기하는 [CheerException]으로 바꾸는 유일한 곳. 코드 목록은 `docs/server/cheer.md`.
 * 화면이 따로 반응하지 않는 코드는 [ProovException.Api] 그대로 둔다.
 */
internal fun ProovException.Api.toCheerException(): Exception = when (code) {
    "CHEER_ALREADY_SENT_TODAY", "CHEER_ALREADY_SENT" -> CheerException.AlreadySent(this)
    "CHEER_TO_SELF_NOT_ALLOWED" -> CheerException.SelfCheer(this)
    // 작성자가 모임을 나간 경우도 보는 사람에게는 대상이 사라진 것과 같다
    "PROMISE_NOT_FOUND", "VERIFICATION_NOT_FOUND", "GROUP_MEMBER_NOT_FOUND" -> CheerException.TargetNotFound(this)
    "GROUP_NOT_FOUND" -> CheerException.NotMember(this)
    "GROUP_ENDED" -> CheerException.CrewEnded(this)
    else -> this
}

/** [block]의 실패를 [Result]로 감싸고, 서버 거절은 [CheerException]으로 바꾼다. 응원 Repository가 모든 요청을 이것으로 감싼다. */
internal suspend inline fun <T> cheerRequest(
    crossinline block: suspend () -> T,
): Result<T> = suspendRunCatching {
    try {
        block()
    } catch (e: ProovException.Api) {
        throw e.toCheerException()
    }
}

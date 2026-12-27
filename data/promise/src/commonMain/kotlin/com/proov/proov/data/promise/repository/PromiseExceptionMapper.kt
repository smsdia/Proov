package com.proov.proov.data.promise.repository

import com.proov.proov.core.common.util.suspendRunCatching
import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.promise.model.PromiseException

/**
 * 공약과 인증 서버 오류 코드를 화면이 분기하는 [PromiseException]으로 바꾸는 유일한 곳. 코드 목록은 `docs/server/promise.md`.
 * 화면이 따로 반응하지 않는 코드는 [ProovException.Api] 그대로 둔다.
 */
internal fun ProovException.Api.toPromiseException(): Exception = when (code) {
    "PROMISE_NOT_FOUND" -> PromiseException.PromiseNotFound(this)
    "VERIFICATION_NOT_FOUND" -> PromiseException.VerificationNotFound(this)
    // 공약 엔드포인트의 403은 모두 모임 참여자가 아니거나 남의 공약을 건드린 경우다
    "GROUP_NOT_FOUND", "FORBIDDEN" -> PromiseException.NotMember(this)
    "GROUP_ENDED" -> PromiseException.CrewEnded(this)
    "PROMISE_START_DATE_INVALID" -> PromiseException.StartDateInvalid(this)
    "PROMISE_REVISION_LIMIT" -> PromiseException.RevisionLimit(this)
    "PROMISE_END_DATE_PASSED" -> PromiseException.EndDatePassed(this)
    "PROMISE_START_DATE_IMMUTABLE" -> PromiseException.StartDateImmutable(this)
    "VERIFICATION_OUTSIDE_PROMISE_PERIOD" -> PromiseException.OutsidePeriod(this)
    "VERIFICATION_METHOD_MISMATCH" -> PromiseException.MethodMismatch(this)
    else -> this
}

/** [block]의 서버 거절을 [PromiseException]으로 바꿔 던진다. */
internal inline fun <T> mapPromiseErrors(
    block: () -> T,
): T = try {
    block()
} catch (e: ProovException.Api) {
    throw e.toPromiseException()
}

/** [block]의 실패를 [Result]로 감싸고, 서버 거절은 [PromiseException]으로 바꾼다. 공약과 인증 Repository가 모든 요청을 이것으로 감싼다. */
internal suspend inline fun <T> request(
    crossinline block: suspend () -> T,
): Result<T> = suspendRunCatching { mapPromiseErrors { block() } }

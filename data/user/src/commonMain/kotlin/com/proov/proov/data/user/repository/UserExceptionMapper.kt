package com.proov.proov.data.user.repository

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.user.model.UserException

/**
 * 내 정보 서버 오류 코드를 화면이 분기하는 [UserException]으로 바꾸는 유일한 곳. 코드 목록은 `docs/server/user.md`.
 * 화면이 따로 반응하지 않는 코드는 [ProovException.Api] 그대로 둔다.
 */
internal fun ProovException.Api.toUserException(): Exception = when (code) {
    "NICKNAME_TAKEN" -> UserException.NicknameTaken(this)
    "NICKNAME_LENGTH", "NICKNAME_INVALID_CHAR", "NICKNAME_EMOJI_NOT_ALLOWED" -> UserException.InvalidNickname(this)
    else -> this
}

/** [block]의 서버 거절을 [UserException]으로 바꿔 던진다. */
internal suspend inline fun <T> mapUserErrors(
    block: () -> T,
): T = try {
    block()
} catch (e: ProovException.Api) {
    throw e.toUserException()
}

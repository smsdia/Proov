package com.proov.proov.data.auth.repository

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.auth.model.AuthException

/**
 * auth 서버 오류 코드를 화면이 분기하는 [AuthException]으로 바꾸는 유일한 곳. 코드 목록은 `docs/server/auth.md`.
 * 화면이 따로 반응하지 않는 코드는 [ProovException.Api] 그대로 둔다.
 */
internal fun ProovException.Api.toAuthException(): Exception = when (code) {
    "NICKNAME_TAKEN" -> AuthException.NicknameTaken(this)
    "NICKNAME_LENGTH", "NICKNAME_INVALID_CHAR", "NICKNAME_EMOJI_NOT_ALLOWED" -> AuthException.InvalidNickname(this)
    "LOGIN_ATTEMPT_INVALID", "INVALID_ID_TOKEN" -> AuthException.LoginAttemptExpired(this)
    "ALREADY_SIGNED_UP" -> AuthException.AlreadySignedUp(this)
    "WITHDRAWAL_PENDING", "WITHDRAWAL_MANUAL_REQUIRED" -> AuthException.WithdrawalInProgress(this)
    else -> this
}

/** [block]의 서버 거절을 [AuthException]으로 바꿔 던진다. */
internal suspend inline fun <T> mapAuthErrors(
    block: () -> T,
): T = try {
    block()
} catch (e: ProovException.Api) {
    throw e.toAuthException()
}

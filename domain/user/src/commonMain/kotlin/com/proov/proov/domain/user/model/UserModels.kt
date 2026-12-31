package com.proov.proov.domain.user.model

/** 로그인한 회원의 정보. [id]는 회원 ID(13자 TSID)다. */
data class UserProfile(val id: String, val nickname: String)

/**
 * 연속 인증 일수.
 *
 * @property currentDays 내 시간대의 오늘 또는 어제까지 이어진 연속 인증 일수
 * @property longestDays 가장 길게 이어 간 연속 인증 일수. 종료된 모임의 기록도 포함한다
 */
data class VerificationStreak(val currentDays: Int, val longestDays: Int)

/**
 * 내 정보 화면이 서로 다르게 반응하는 실패. 서버 오류 코드는 `data:user`가 한 곳에서 이 타입으로 바꾼다.
 * 여기에 없는 실패는 `ProovException`으로 온다.
 */
sealed class UserException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    /** 다른 회원이 쓰는 닉네임. */
    class NicknameTaken(cause: Throwable? = null) : UserException("닉네임 중복", cause)

    /** 길이, 허용하지 않는 문자, 이모지 등 닉네임 정책 위반. */
    class InvalidNickname(cause: Throwable? = null) : UserException("닉네임 정책 위반", cause)
}

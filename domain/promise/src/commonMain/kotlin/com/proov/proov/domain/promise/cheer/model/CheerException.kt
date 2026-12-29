package com.proov.proov.domain.promise.cheer.model

/**
 * 응원 화면이 서로 다르게 반응하는 실패. 서버 오류 코드는 `data:promise`의 cheer 패키지가 한 곳에서 이 타입으로 바꾸므로
 * 화면은 문자열이 아니라 타입으로 분기한다. 여기에 없는 실패는 `ProovException`으로 온다.
 */
sealed class CheerException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    /** 공약에는 오늘, 인증에는 이미 응원을 보냄. */
    class AlreadySent(cause: Throwable? = null) : CheerException("이미 응원함", cause)

    /** 내 공약이나 인증에 응원하려 함. 화면이 막으므로 오면 버그 신호다. */
    class SelfCheer(cause: Throwable? = null) : CheerException("내 공약 응원", cause)

    /** 응원할 공약이나 인증이 없거나 삭제됐거나, 작성자가 모임을 나감. */
    class TargetNotFound(cause: Throwable? = null) : CheerException("응원 대상 없음", cause)

    /** 모임이 없거나 내가 더 이상 참여자가 아님. */
    class NotMember(cause: Throwable? = null) : CheerException("모임 참여자 아님", cause)

    /** 이미 종료된 모임. */
    class CrewEnded(cause: Throwable? = null) : CheerException("종료된 모임", cause)
}

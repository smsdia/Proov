package com.proov.proov.domain.crew.model

/**
 * 모임 화면이 서로 다르게 반응하는 실패. 서버 오류 코드는 `data:crew`가 한 곳에서 이 타입으로 바꾸므로
 * 화면은 문자열이 아니라 타입으로 분기한다. 여기에 없는 실패는 `ProovException`으로 온다.
 */
sealed class CrewException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    /** 모임이 없거나 내가 더 이상 참여자가 아님. */
    class NotFound(cause: Throwable? = null) : CrewException("모임 없음", cause)

    /** 이미 종료된 모임. */
    class Ended(cause: Throwable? = null) : CrewException("종료된 모임", cause)

    /** 입력한 초대 코드와 일치하는 진행 중 모임이 없음. */
    class InviteCodeNotFound(cause: Throwable? = null) : CrewException("초대 코드 없음", cause)

    /** 조회한 뒤 초대 코드가 재발급되어 입력한 코드로 입장할 수 없음. */
    class InviteCodeChanged(cause: Throwable? = null) : CrewException("초대 코드 변경", cause)

    /** 모임 정원이 가득 참. */
    class CapacityReached(cause: Throwable? = null) : CrewException("모임 정원 초과", cause)

    /** 내보내려는 멤버가 이미 모임에 없음. */
    class MemberNotFound(cause: Throwable? = null) : CrewException("멤버 없음", cause)
}

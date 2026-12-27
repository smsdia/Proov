package com.proov.proov.domain.promise.model

/**
 * 공약과 인증 화면이 서로 다르게 반응하는 실패. 서버 오류 코드는 `data:promise`가 한 곳에서 이 타입으로 바꾸므로
 * 화면은 문자열이 아니라 타입으로 분기한다. 여기에 없는 실패는 `ProovException`으로 온다.
 */
sealed class PromiseException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    /** 공약이 없거나 삭제됐거나, 내가 같은 모임 참여자가 아님. */
    class PromiseNotFound(cause: Throwable? = null) : PromiseException("공약 없음", cause)

    /** 인증이 없거나 조회할 수 없음. */
    class VerificationNotFound(cause: Throwable? = null) : PromiseException("인증 없음", cause)

    /** 모임이 없거나 내가 더 이상 참여자가 아니거나, 내 공약이 아님. */
    class NotMember(cause: Throwable? = null) : PromiseException("모임 참여자 아님", cause)

    /** 이미 종료된 모임. */
    class CrewEnded(cause: Throwable? = null) : PromiseException("종료된 모임", cause)

    /** 새 공약의 시작일이 오늘보다 과거이거나 30일보다 뒤임. 날짜를 다시 계산해 보낸다. */
    class StartDateInvalid(cause: Throwable? = null) : PromiseException("시작일 범위 밖", cause)

    /** 서로 다른 설정으로 이미 세 번 수정함. */
    class RevisionLimit(cause: Throwable? = null) : PromiseException("수정 횟수 초과", cause)

    /** 종료일을 오늘보다 과거로 바꾸려 함. */
    class EndDatePassed(cause: Throwable? = null) : PromiseException("종료일 경과", cause)

    /** 처음 저장된 시작일을 바꾸려 함. */
    class StartDateImmutable(cause: Throwable? = null) : PromiseException("시작일 변경 불가", cause)

    /** 공약 기간 밖이라 인증할 수 없음. */
    class OutsidePeriod(cause: Throwable? = null) : PromiseException("공약 기간 밖", cause)

    /** 공약의 인증 방식과 보낸 값이 다름. 사진 인증이 열리기 전에는 사진이 포함된 공약도 여기에 해당한다. */
    class MethodMismatch(cause: Throwable? = null) : PromiseException("인증 방식 불일치", cause)
}

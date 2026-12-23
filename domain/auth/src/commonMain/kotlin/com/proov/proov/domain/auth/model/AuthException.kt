package com.proov.proov.domain.auth.model

/**
 * auth 화면이 서로 다르게 반응하는 실패. 서버 오류 코드는 `data:auth`가 한 곳에서 이 타입으로 바꾸므로
 * 화면은 문자열이 아니라 타입으로 분기한다. 여기에 없는 실패는 `ProovException`으로 온다.
 */
sealed class AuthException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    /** 다른 회원이 쓰는 닉네임. 입력칸에 중복 오류를 보여 준다. */
    class NicknameTaken(cause: Throwable? = null) : AuthException("이미 사용 중인 닉네임", cause)

    /** 서버의 닉네임 규칙(길이, 허용하지 않는 문자, 이모지)에 어긋난 닉네임. */
    class InvalidNickname(cause: Throwable? = null) : AuthException("닉네임 규칙 위반", cause)

    /** 로그인 시도나 소셜 ID 토큰이 만료·거절됐거나, 회원가입에 쓸 로그인 자격 정보가 없다. 로그인부터 다시 해야 한다. */
    class LoginAttemptExpired(cause: Throwable? = null) : AuthException("로그인 시도 만료", cause)

    /** 같은 소셜 계정으로 이미 가입함. */
    class AlreadySignedUp(cause: Throwable? = null) : AuthException("이미 가입된 계정", cause)

    /** 같은 소셜 계정의 탈퇴가 처리 중이거나 수동 확인이 필요함. */
    class WithdrawalInProgress(cause: Throwable? = null) : AuthException("탈퇴 처리 중인 계정", cause)
}

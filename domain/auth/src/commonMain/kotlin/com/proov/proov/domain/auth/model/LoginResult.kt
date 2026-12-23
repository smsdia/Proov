package com.proov.proov.domain.auth.model

/** 소셜 로그인 결과. 신규 계정이면 토큰 없이 회원가입으로 넘어간다. */
sealed interface LoginResult {
    /** 기존 회원. 토큰이 저장되어 바로 홈으로 갈 수 있다. */
    data object LoggedIn : LoginResult

    /** 신규 계정. 로그인에 쓴 자격 정보는 `data:auth`가 보관하므로 회원가입은 닉네임만 넘긴다. */
    data object NeedsSignUp : LoginResult
}

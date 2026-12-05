package com.proov.proov.presentation.auth.login.impl.model

import kotlinx.collections.immutable.ImmutableList

/** 현재 플랫폼에서 쓸 수 있는 소셜 로그인 수단. 플랫폼 소스셋이 구현해 `@ContributesBinding`으로 등록한다. */
interface LoginProviderSupport {
    /** 화면에 보여줄 순서대로 나열한 수단. */
    val providers: ImmutableList<SocialLoginProvider>
}

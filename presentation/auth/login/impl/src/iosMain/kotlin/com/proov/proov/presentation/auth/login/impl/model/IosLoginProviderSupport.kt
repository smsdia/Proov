package com.proov.proov.presentation.auth.login.impl.model

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.collections.immutable.persistentListOf

/** iOS에서는 카카오와 Apple 로그인을 제공한다. */
@Inject
@ContributesBinding(AppScope::class)
class IosLoginProviderSupport : LoginProviderSupport {
    override val providers = persistentListOf(SocialLoginProvider.KAKAO, SocialLoginProvider.APPLE)
}

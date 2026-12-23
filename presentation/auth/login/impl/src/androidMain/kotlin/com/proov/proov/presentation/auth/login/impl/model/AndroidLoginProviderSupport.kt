package com.proov.proov.presentation.auth.login.impl.model

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.collections.immutable.persistentListOf

/** Android에서는 카카오와 Google 로그인을 제공한다. Apple 로그인은 제공하지 않는다. */
@Inject
@ContributesBinding(AppScope::class)
class AndroidLoginProviderSupport : LoginProviderSupport {
    override val providers = persistentListOf(SocialLoginProvider.KAKAO, SocialLoginProvider.GOOGLE)
}

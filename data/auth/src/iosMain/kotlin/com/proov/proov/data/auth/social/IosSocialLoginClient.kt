package com.proov.proov.data.auth.social

import com.proov.proov.domain.auth.model.SocialCredential
import com.proov.proov.domain.auth.model.SocialProvider
import com.proov.proov.domain.auth.social.SocialLoginClient
import com.proov.proov.domain.auth.social.SocialLoginException
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** iOS 소셜 로그인. 실제 SDK 호출은 Swift의 [IosSocialLoginBridge]가 한다. */
@Inject
@ContributesBinding(AppScope::class)
class IosSocialLoginClient(private val bridge: IosSocialLoginBridge) : SocialLoginClient {
    override suspend fun login(
        provider: SocialProvider,
        nonce: String,
    ): SocialCredential = suspendCancellableCoroutine { continuation ->
        bridge.login(
            provider = provider.name,
            nonce = nonce,
            callback = object : IosSocialLoginCallback {
                override fun onSuccess(
                    idToken: String,
                    authorizationCode: String?,
                ) {
                    if (continuation.isActive) {
                        continuation.resume(SocialCredential(provider, idToken, authorizationCode))
                    }
                }

                override fun onCancel() {
                    if (continuation.isActive) continuation.resumeWithException(SocialLoginException.Cancelled())
                }

                override fun onFailure(
                    message: String,
                ) {
                    if (continuation.isActive) continuation.resumeWithException(SocialLoginException.Failed(message))
                }
            },
        )
    }
}

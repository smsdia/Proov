package com.proov.proov.data.auth.social

import android.app.Activity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import co.touchlab.kermit.Logger
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.kakao.sdk.auth.model.OAuthToken
import com.kakao.sdk.common.model.ClientError
import com.kakao.sdk.common.model.ClientErrorCause
import com.kakao.sdk.user.UserApiClient
import com.proov.proov.data.auth.BuildKonfig
import com.proov.proov.domain.auth.model.SocialCredential
import com.proov.proov.domain.auth.model.SocialProvider
import com.proov.proov.domain.auth.social.SocialLoginClient
import com.proov.proov.domain.auth.social.SocialLoginException
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Android 소셜 로그인. 카카오와 Google을 지원하며 Apple은 제공하지 않는다. */
@Inject
@ContributesBinding(AppScope::class)
class AndroidSocialLoginClient : SocialLoginClient {
    private val logger = Logger.withTag("SocialLogin")

    override suspend fun login(
        provider: SocialProvider,
        nonce: String,
    ): SocialCredential = withContext(Dispatchers.Main) {
        val activity = CurrentActivityHolder.activity()
            ?: throw SocialLoginException.Failed("소셜 로그인을 띄울 화면이 없다")
        when (provider) {
            SocialProvider.KAKAO -> loginWithKakao(activity, nonce)
            SocialProvider.GOOGLE -> loginWithGoogle(activity, nonce)
            SocialProvider.APPLE -> throw SocialLoginException.Failed("Android는 Apple 로그인을 지원하지 않는다")
        }
    }

    // 카카오톡이 있으면 앱으로, 없거나 앱 로그인이 실패하면 카카오계정(웹)으로 로그인한다
    private suspend fun loginWithKakao(
        activity: Activity,
        nonce: String,
    ): SocialCredential {
        if (BuildKonfig.KAKAO_NATIVE_APP_KEY.isBlank()) {
            throw SocialLoginException.Failed("local.properties에 kakao.native.app.key가 없다")
        }
        val client = UserApiClient.instance
        val token = if (client.isKakaoTalkLoginAvailable(activity)) {
            try {
                client.awaitLogin { callback -> loginWithKakaoTalk(activity, nonce = nonce, callback = callback) }
            } catch (e: SocialLoginException.Cancelled) {
                // 카카오톡에서 사용자가 직접 취소했으면 웹 로그인으로 넘어가지 않는다
                throw e
            } catch (e: SocialLoginException.Failed) {
                // 카카오톡 로그인은 키 해시를 검증하므로 콘솔에 등록되지 않았으면 여기서 실패하고 웹 로그인으로 넘어간다
                logger.w(e.cause ?: e) { "카카오톡 로그인 실패, 카카오계정 로그인으로 전환" }
                client.awaitLogin { callback -> loginWithKakaoAccount(activity, nonce = nonce, callback = callback) }
            }
        } else {
            client.awaitLogin { callback -> loginWithKakaoAccount(activity, nonce = nonce, callback = callback) }
        }
        val idToken = token.idToken
            ?: throw SocialLoginException.Failed("카카오 ID 토큰이 없다. 카카오 개발자 콘솔에서 OpenID Connect를 활성화해야 한다")
        return SocialCredential(provider = SocialProvider.KAKAO, idToken = idToken)
    }

    private suspend fun UserApiClient.awaitLogin(
        login: UserApiClient.(callback: (OAuthToken?, Throwable?) -> Unit) -> Unit,
    ): OAuthToken = suspendCancellableCoroutine { continuation ->
        login { token, error ->
            if (!continuation.isActive) return@login
            when {
                token != null -> continuation.resume(token)
                error is ClientError && error.reason == ClientErrorCause.Cancelled ->
                    continuation.resumeWithException(SocialLoginException.Cancelled())
                else -> continuation.resumeWithException(SocialLoginException.Failed("카카오 로그인 실패", error))
            }
        }
    }

    private suspend fun loginWithGoogle(
        activity: Activity,
        nonce: String,
    ): SocialCredential {
        if (BuildKonfig.GOOGLE_WEB_CLIENT_ID.isBlank()) {
            throw SocialLoginException.Failed("local.properties에 google.web.client.id가 없다")
        }
        // 로그인 버튼에서 부르므로 저장된 계정 목록 대신 Google 로그인 화면을 바로 띄운다
        val option = GetSignInWithGoogleOption.Builder(BuildKonfig.GOOGLE_WEB_CLIENT_ID)
            .setNonce(nonce)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(option)
            .build()
        val credential = try {
            CredentialManager.create(activity).getCredential(activity, request).credential
        } catch (_: GetCredentialCancellationException) {
            throw SocialLoginException.Cancelled()
        } catch (e: GetCredentialException) {
            throw SocialLoginException.Failed("Google 로그인 실패", e)
        }
        if (credential !is CustomCredential ||
            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            throw SocialLoginException.Failed("Google ID 토큰이 아닌 자격 증명: ${credential.type}")
        }
        val idToken = try {
            GoogleIdTokenCredential.createFrom(credential.data).idToken
        } catch (e: GoogleIdTokenParsingException) {
            throw SocialLoginException.Failed("Google ID 토큰을 해석할 수 없다", e)
        }
        return SocialCredential(provider = SocialProvider.GOOGLE, idToken = idToken)
    }
}

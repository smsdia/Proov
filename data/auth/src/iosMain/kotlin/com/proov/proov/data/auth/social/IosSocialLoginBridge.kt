package com.proov.proov.data.auth.social

/**
 * Swift가 구현하는 iOS 소셜 SDK 호출 통로. KakaoSDK가 Swift 전용이라 Kotlin에서 직접 부를 수 없어
 * 카카오·Apple·Google을 모두 `app:iosApp`의 Swift 코드가 처리하고 결과를 [callback]으로 돌려준다.
 * `MainViewController`의 인자로 받아 `IosAppGraph`가 제공한다.
 */
interface IosSocialLoginBridge {
    /**
     * @param provider `KAKAO`, `GOOGLE`, `APPLE` 중 하나
     * @param nonce 서버가 준 값. 해시하지 않고 SDK에 그대로 넘긴다
     */
    fun login(
        provider: String,
        nonce: String,
        callback: IosSocialLoginCallback,
    )
}

/** [IosSocialLoginBridge.login]의 결과. 셋 중 하나만 한 번 호출한다. */
interface IosSocialLoginCallback {
    fun onSuccess(
        idToken: String,
        authorizationCode: String?,
    )

    fun onCancel()

    fun onFailure(
        message: String,
    )
}

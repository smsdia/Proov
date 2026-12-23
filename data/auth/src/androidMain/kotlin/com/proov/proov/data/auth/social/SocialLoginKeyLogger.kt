package com.proov.proov.data.auth.social

import android.content.Context
import co.touchlab.kermit.Logger
import com.kakao.sdk.common.util.Utility

/**
 * 카카오 개발자 콘솔(플랫폼 > Android > 키 해시)에 등록할 현재 서명의 키 해시 출력.
 * debug·release 서명마다 값이 다르므로 각 빌드에서 확인해 모두 등록한다.
 * Kermit 설정을 따르므로 release 빌드에서는 출력되지 않는다.
 */
internal object SocialLoginKeyLogger {
    fun log(
        context: Context,
    ) {
        Logger.withTag("SocialLogin").i { "카카오 키 해시: ${Utility.getKeyHash(context)}" }
    }
}

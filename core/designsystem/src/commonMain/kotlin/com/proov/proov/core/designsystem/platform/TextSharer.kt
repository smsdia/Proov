package com.proov.proov.core.designsystem.platform

import androidx.compose.runtime.Composable

/** [TextSharer]가 직접 열 수 있는 외부 앱. */
enum class ShareApp {
    KAKAO_TALK,
    MESSAGE,
    INSTAGRAM,
}

/** 텍스트를 외부 앱이나 시스템 공유 시트로 보내는 동작. [rememberTextSharer]로 만든다. */
fun interface TextSharer {
    /**
     * [text]를 [app]으로 보낸다. [app]이 `null`이면 시스템 공유 시트를 연다.
     * [app]을 지정하면 [text]를 클립보드에 복사한 뒤 앱을 열고, 앱이 없거나 열 수 없으면 시스템 공유 시트로 대체한다.
     */
    fun share(
        text: String,
        app: ShareApp?,
    )
}

/**
 * 외부 앱 실행과 시스템 공유 시트를 담당하는 [TextSharer]를 만든다. 두 기능은 화면에 묶인 플랫폼 API라 DI 인터페이스가 아닌 expect/actual로 둔다.
 *
 * Android는 앱 조회에 `<queries>` 선언이 필요하고, iOS는 `Info.plist`의 `LSApplicationQueriesSchemes`에 `kakaotalk`, `instagram`이 필요하다.
 */
@Composable
expect fun rememberTextSharer(): TextSharer

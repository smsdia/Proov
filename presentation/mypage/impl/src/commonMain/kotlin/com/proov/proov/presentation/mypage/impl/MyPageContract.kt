package com.proov.proov.presentation.mypage.impl

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.mypage.impl.model.MyPageMenu
import com.proov.proov.presentation.mypage.impl.model.MyPageUserUiModel
import org.jetbrains.compose.resources.StringResource

/**
 * 마이페이지 화면이 그리는 값.
 *
 * @property appVersion 하단에 보여 줄 앱 버전.
 * @property isLoggingOut 로그아웃을 요청 중인지 여부. 요청 중에는 로딩 오버레이를 띄운다.
 */
@Immutable
internal data class MyPageUiState(
    val user: MyPageUserUiModel = MyPageUserUiModel(),
    val appVersion: String = "",
    val isLoggingOut: Boolean = false,
)

/** 마이페이지 화면에서 Route로 올라가는 사용자 입력. */
internal sealed interface MyPageAction {
    data object EditClick : MyPageAction

    /** 메뉴 카드에서 [menu]를 눌렀을 때. */
    data class MenuClick(val menu: MyPageMenu) : MyPageAction

    data object LogoutConfirm : MyPageAction

    data object LogoutDialogDismiss : MyPageAction

    data object PrivacyPolicyClick : MyPageAction

    data object TermsOfServiceClick : MyPageAction
}

internal sealed interface MyPageSideEffect {
    /** 로그아웃 완료. 안내 후 로그인 화면으로 이동한다. */
    data object LoggedOut : MyPageSideEffect

    /** 내 정보를 불러오지 못해 [message]를 토스트로 띄운다. */
    data class ShowToast(val message: StringResource) : MyPageSideEffect
}

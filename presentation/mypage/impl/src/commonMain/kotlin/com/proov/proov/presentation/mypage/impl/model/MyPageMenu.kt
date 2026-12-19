package com.proov.proov.presentation.mypage.impl.model

import org.jetbrains.compose.resources.StringResource
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_menu_inquiry
import proov.presentation.mypage.impl.generated.resources.mypage_menu_logout
import proov.presentation.mypage.impl.generated.resources.mypage_menu_notification
import proov.presentation.mypage.impl.generated.resources.mypage_menu_withdraw

/** 마이페이지 메뉴 카드의 메뉴. 선언 순서가 화면 노출 순서다. */
internal enum class MyPageMenu(val label: StringResource) {
    NOTIFICATION(Res.string.mypage_menu_notification),
    INQUIRY(Res.string.mypage_menu_inquiry),
    LOGOUT(Res.string.mypage_menu_logout),
    WITHDRAW(Res.string.mypage_menu_withdraw),
}

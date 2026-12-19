package com.proov.proov.presentation.mypage.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.navigation.Navigator
import com.proov.proov.presentation.auth.login.api.Login
import com.proov.proov.presentation.mypage.api.MyPage
import com.proov.proov.presentation.mypage.api.MyPageAlarmSetting
import com.proov.proov.presentation.mypage.api.MyPageProfileEdit
import com.proov.proov.presentation.mypage.api.MyPageWithdraw
import com.proov.proov.presentation.mypage.api.navigateToMyPageAlarmSetting
import com.proov.proov.presentation.mypage.api.navigateToMyPageProfileEdit
import com.proov.proov.presentation.mypage.api.navigateToMyPageWithdraw
import com.proov.proov.presentation.mypage.impl.profile.MyPageProfileEditRoute
import com.proov.proov.presentation.mypage.impl.setting.MyPageAlarmSettingRoute
import com.proov.proov.presentation.mypage.impl.withdraw.MyPageWithdrawRoute

fun EntryProviderScope<NavKey>.mypageEntry(
    navigator: Navigator,
) {
    entry<MyPage> {
        MyPageRoute(
            navigateToProfileEdit = navigator::navigateToMyPageProfileEdit,
            navigateToAlarmSetting = navigator::navigateToMyPageAlarmSetting,
            navigateToWithdraw = navigator::navigateToMyPageWithdraw,
            navigateToLogin = { navigator.navigateAndClear(Login) },
        )
    }

    entry<MyPageProfileEdit> {
        MyPageProfileEditRoute(navigateUp = navigator::goBack)
    }

    entry<MyPageAlarmSetting> {
        MyPageAlarmSettingRoute(navigateUp = navigator::goBack)
    }

    entry<MyPageWithdraw> {
        MyPageWithdrawRoute(
            navigateUp = navigator::goBack,
            navigateToLogin = { navigator.navigateAndClear(Login) },
        )
    }
}

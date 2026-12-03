package com.proov.proov.presentation.mypage.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.navigation.Navigator
import com.proov.proov.presentation.mypage.api.MyPage

fun EntryProviderScope<NavKey>.mypageEntry(
    navigator: Navigator,
) {
    entry<MyPage> {
        MyPageRoute()
    }
}

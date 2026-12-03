package com.proov.proov.navigation

import com.proov.proov.core.navigation.MainRouteTab
import com.proov.proov.core.navigation.Route
import com.proov.proov.presentation.crew.api.Crew
import com.proov.proov.presentation.home.api.Home
import com.proov.proov.presentation.mypage.api.MyPage
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import proov.app.shared.generated.resources.Res
import proov.app.shared.generated.resources.main_tab_crew
import proov.app.shared.generated.resources.main_tab_home
import proov.app.shared.generated.resources.main_tab_my_page
import proov.core.designsystem.generated.resources.ic_crew
import proov.core.designsystem.generated.resources.ic_home
import proov.core.designsystem.generated.resources.ic_user
import proov.core.designsystem.generated.resources.Res as DesignRes

// 탭을 추가하려면 presentation 모듈의 MainRouteTab 라우트를 여기에 등록한다
enum class MainTab(val route: MainRouteTab, val icon: DrawableResource, val label: StringResource) {
    HOME(
        route = Home,
        icon = DesignRes.drawable.ic_home,
        label = Res.string.main_tab_home,
    ),

    CREW(
        route = Crew,
        icon = DesignRes.drawable.ic_crew,
        label = Res.string.main_tab_crew,
    ),

    MY_PAGE(
        route = MyPage,
        icon = DesignRes.drawable.ic_user,
        label = Res.string.main_tab_my_page,
    ),
    ;

    companion object {
        fun find(
            predicate: (Route) -> Boolean,
        ): MainTab? = entries.find { predicate(it.route) }

        fun contains(
            predicate: (Route) -> Boolean,
        ): Boolean = entries.any { predicate(it.route) }
    }
}

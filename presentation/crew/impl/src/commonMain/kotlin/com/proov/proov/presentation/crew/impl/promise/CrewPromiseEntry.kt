package com.proov.proov.presentation.crew.impl.promise

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.navigation.Navigator
import com.proov.proov.presentation.crew.api.CrewPromiseCreate
import com.proov.proov.presentation.crew.api.CrewPromiseDetail
import com.proov.proov.presentation.crew.api.CrewPromiseEdit
import com.proov.proov.presentation.crew.api.CrewPromiseHistory
import com.proov.proov.presentation.crew.api.CrewPromiseReminder
import com.proov.proov.presentation.crew.api.CrewPromiseVerification
import com.proov.proov.presentation.crew.api.CrewPromiseVerificationDetail
import com.proov.proov.presentation.crew.api.navigateToCrewCreate
import com.proov.proov.presentation.crew.api.navigateToCrewDetail
import com.proov.proov.presentation.crew.api.navigateToCrewPromiseEdit
import com.proov.proov.presentation.crew.api.navigateToCrewPromiseHistory
import com.proov.proov.presentation.crew.api.navigateToCrewPromiseReminder
import com.proov.proov.presentation.crew.api.navigateToCrewPromiseVerificationDetail
import com.proov.proov.presentation.crew.impl.promise.create.CrewPromiseCreateRoute
import com.proov.proov.presentation.crew.impl.promise.detail.CrewPromiseDetailRoute
import com.proov.proov.presentation.crew.impl.promise.detail.edit.CrewPromiseEditRoute
import com.proov.proov.presentation.crew.impl.promise.detail.history.CrewPromiseHistoryRoute
import com.proov.proov.presentation.crew.impl.promise.detail.reminder.CrewPromiseReminderRoute
import com.proov.proov.presentation.crew.impl.promise.verification.CrewPromiseVerificationRoute
import com.proov.proov.presentation.crew.impl.promise.verification.detail.CrewPromiseVerificationDetailRoute
import com.proov.proov.presentation.home.api.Home

/** 공약 생성, 상세, 기록, 알림, 수정, 인증, 인증 상세 화면의 entry. [com.proov.proov.presentation.crew.impl.crewEntries]에서만 등록한다. */
internal fun EntryProviderScope<NavKey>.crewPromiseEntries(
    navigator: Navigator,
) {
    entry<CrewPromiseCreate> { key ->
        CrewPromiseCreateRoute(
            crewId = key.crewId,
            navigateUp = navigator::goBack,
            navigateToCrewCreate = navigator::navigateToCrewCreate,
            // 완료 화면이 백스택에 남아 다시 돌아오지 않도록 모두 비우고 홈을 시작점으로 삼는다
            navigateToHome = { navigator.navigateAndClear(Home) },
        )
    }

    entry<CrewPromiseDetail> { key ->
        CrewPromiseDetailRoute(
            promiseId = key.promiseId,
            navigateUp = navigator::goBack,
            navigateToHistory = navigator::navigateToCrewPromiseHistory,
            navigateToReminder = navigator::navigateToCrewPromiseReminder,
            navigateToEdit = navigator::navigateToCrewPromiseEdit,
            navigateToVerificationDetail = navigator::navigateToCrewPromiseVerificationDetail,
        )
    }

    entry<CrewPromiseHistory> {
        CrewPromiseHistoryRoute(navigateUp = navigator::goBack)
    }

    entry<CrewPromiseReminder> {
        CrewPromiseReminderRoute(navigateUp = navigator::goBack)
    }

    entry<CrewPromiseEdit> { key ->
        CrewPromiseEditRoute(promiseId = key.promiseId, navigateUp = navigator::goBack)
    }

    entry<CrewPromiseVerification> { key ->
        CrewPromiseVerificationRoute(
            promiseId = key.promiseId,
            navigateUp = navigator::goBack,
            // 완료 화면이 백스택에 남아 다시 돌아오지 않도록 인증 화면을 닫고 이동한다
            navigateToMyVerification = { verificationId ->
                navigator.goBack()
                navigator.navigateToCrewPromiseVerificationDetail(verificationId)
            },
            navigateToCrewDetail = {
                navigator.goBack()
                navigator.navigateToCrewDetail(key.crewId)
            },
        )
    }

    entry<CrewPromiseVerificationDetail> { key ->
        CrewPromiseVerificationDetailRoute(
            verificationId = key.verificationId,
            navigateUp = navigator::goBack,
        )
    }
}

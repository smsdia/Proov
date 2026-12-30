package com.proov.proov.presentation.home.impl

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.home.impl.model.calendar.HomeCalendarMode
import com.proov.proov.presentation.home.impl.model.promise.HomePromiseFilter
import com.proov.proov.presentation.home.impl.model.promise.HomePromiseListType
import com.proov.proov.presentation.home.impl.model.promise.HomePromiseUiModel
import com.proov.proov.presentation.home.impl.model.promiseinfo.HomeUserPromiseInfoUiModel
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialAction
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import org.jetbrains.compose.resources.StringResource

/**
 * @property today 캘린더와 오늘 카드의 기준일. 처음에는 기기 날짜이고 서버 응답이 오면 회원 시간대의 오늘로 바뀐다
 * @property expandedMonth 월 캘린더를 펼칠 때 처음 보여 줄 달. 주 캘린더로 접으면 `null`이다
 * @property achievementRates 지금까지 불러온 날짜별 달성률(0~100)
 * @property allPromises 오늘의 내 공약 전체. 처음 불러오기 전에는 `null`이다
 * @property isOnboardingLoaded 온보딩 단계를 한 번이라도 정했는지 여부. 정하기 전에는 튜토리얼과 목록 중 무엇을 보일지 몰라 스켈레톤을 그린다
 */
@Immutable
internal data class HomeUiState(
    val today: LocalDate,
    val calendarMode: HomeCalendarMode = HomeCalendarMode.WEEK,
    val expandedMonth: YearMonth? = null,
    val achievementRates: ImmutableMap<LocalDate, Int> = persistentMapOf(),
    val promiseInfo: HomeUserPromiseInfoUiModel = HomeUserPromiseInfoUiModel(),
    val selectedPromiseFilter: HomePromiseFilter = HomePromiseFilter.ALL,
    val promiseCounts: ImmutableMap<HomePromiseFilter, Int> = persistentMapOf(),
    val allPromises: ImmutableList<HomePromiseUiModel>? = null,
    val isOnboardingLoaded: Boolean = false,
    val tutorials: ImmutableList<HomeTutorialUiModel> = persistentListOf(),
) {
    /** 선택한 탭에 해당하는 공약. 상태를 만들 때 한 번만 거른다. */
    val promises: ImmutableList<HomePromiseUiModel> =
        allPromises.orEmpty().filter(selectedPromiseFilter::matches).toImmutableList()

    /** 공약 리스트 영역이 그릴 내용. */
    val promiseListType: HomePromiseListType =
        when {
            !isOnboardingLoaded || allPromises == null -> HomePromiseListType.LOADING
            allPromises.isEmpty() -> HomePromiseListType.EMPTY
            promises.isEmpty() -> HomePromiseListType.FILTER_EMPTY
            else -> HomePromiseListType.CONTENT
        }
}

internal sealed interface HomeSideEffect {
    /** 이전 값을 둔 실패의 토스트 안내. */
    data class ShowToast(val message: StringResource) : HomeSideEffect

    /** 아직 한 번도 불러오지 못한 섹션이 있을 때 다시 시도 버튼과 함께 띄우는 오류 스낵바. */
    data class ShowRetrySnackbar(val message: StringResource) : HomeSideEffect
}

/** 홈 화면에서 ViewModel이나 내비게이션으로 보내는 사용자 입력. */
internal sealed interface HomeAction {
    /** 알림 버튼 클릭. */
    data object NotificationClick : HomeAction

    /** 캘린더 제목 클릭. 주 캘린더이면 [visibleMonday]가 속한 달로 펼치고, 월 캘린더이면 이번 주로 접는다. */
    data class CalendarHeaderClick(val visibleMonday: LocalDate) : HomeAction

    /** 캘린더 페이지가 멈춰 [range]가 보이게 됨. */
    data class CalendarRangeShow(val range: ClosedRange<LocalDate>) : HomeAction

    /** 공약 탭 선택. */
    data class PromiseFilterSelect(val filter: HomePromiseFilter) : HomeAction

    /** 공약 한 줄 클릭. [crewId]의 모임 상세로 간다. */
    data class PromiseClick(val crewId: String) : HomeAction

    /** 튜토리얼 버튼 클릭. */
    data class TutorialActionClick(val action: HomeTutorialAction) : HomeAction

    /** 빈 상태의 공약 만들기 클릭. */
    data object CreatePledgeClick : HomeAction
}

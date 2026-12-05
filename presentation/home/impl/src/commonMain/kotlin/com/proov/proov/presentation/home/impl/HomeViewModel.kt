package com.proov.proov.presentation.home.impl

import androidx.lifecycle.ViewModel
import com.proov.proov.presentation.home.impl.model.calendar.HomeCalendarUiModel
import com.proov.proov.presentation.home.impl.model.crew.HomeCrewFilter
import com.proov.proov.presentation.home.impl.model.crew.HomeCrewUiModel
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialAction
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialStep
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialUiModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

// TODO: 서버 연동 시 크루 목록을 서버 데이터로 교체
private val TestCrews = listOf(
    HomeCrewUiModel(crewId = "1", title = "푸루루루부", subtitle = "개발하는 방"),
    HomeCrewUiModel(crewId = "2", title = "아침 러닝", subtitle = "매일 6시 기상", isCompleted = true),
    HomeCrewUiModel(crewId = "3", title = "독서 모임", subtitle = "하루 30분 독서"),
    HomeCrewUiModel(crewId = "4", title = "영어 스터디", subtitle = "주 3회 인증", isCompleted = true),
    HomeCrewUiModel(crewId = "5", title = "알고리즘", subtitle = "하루 한 문제"),
    HomeCrewUiModel(crewId = "6", title = "물 마시기", subtitle = "하루 2리터", isCompleted = true),
)

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class HomeViewModel : ViewModel() {
    // TODO: 서버 연동 시 모임, 공약, 인증 개수로 진행 단계를 계산하고 완료되면 null로 교체
    private var tutorialStep: HomeTutorialStep? = HomeTutorialStep.CREATE_CREW

    private val uiStateFlow = MutableStateFlow(createUiState(HomeCrewFilter.ALL))
    internal val uiState: StateFlow<HomeUiState> = uiStateFlow.asStateFlow()

    internal fun selectCrewFilter(
        filter: HomeCrewFilter,
    ) {
        uiStateFlow.update {
            it.copy(
                selectedCrewFilter = filter,
                crews = filterCrews(filter)
            )
        }
    }

    // TODO: 서버 연동 시 실제 화면으로 이동하고, 단계 완료는 서버 데이터로 판단한다. 지금은 완료 UI 확인용으로 기본 버튼을 누르면 다음 단계로 넘어간다
    internal fun onClickTutorialAction(
        action: HomeTutorialAction,
    ) {
        if (!action.isPrimary) return

        tutorialStep = tutorialStep?.next()
        uiStateFlow.update {
            it.copy(tutorials = HomeTutorialUiModel.listFrom(tutorialStep))
        }
    }

    private fun createUiState(
        filter: HomeCrewFilter,
    ): HomeUiState {
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())

        return HomeUiState(
            calendar = HomeCalendarUiModel.from(today),
            selectedCrewFilter = filter,
            crewCounts = persistentMapOf(
                HomeCrewFilter.ALL to TestCrews.size,
                HomeCrewFilter.BEFORE_VERIFICATION to TestCrews.count { !it.isCompleted },
                HomeCrewFilter.COMPLETED to TestCrews.count { it.isCompleted },
            ),
            crews = filterCrews(filter),
            tutorials = HomeTutorialUiModel.listFrom(tutorialStep),
        )
    }

    private fun filterCrews(
        filter: HomeCrewFilter,
    ) = when (filter) {
        HomeCrewFilter.ALL -> TestCrews
        HomeCrewFilter.BEFORE_VERIFICATION -> TestCrews.filter { !it.isCompleted }
        HomeCrewFilter.COMPLETED -> TestCrews.filter { it.isCompleted }
    }.toImmutableList()
}

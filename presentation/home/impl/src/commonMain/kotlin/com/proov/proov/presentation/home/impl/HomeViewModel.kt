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

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class HomeViewModel : ViewModel() {
    private val testCrews = HomeCrewUiModel.fakes()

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
                HomeCrewFilter.ALL to testCrews.size,
                HomeCrewFilter.BEFORE_VERIFICATION to testCrews.count { !it.isCompleted },
                HomeCrewFilter.COMPLETED to testCrews.count { it.isCompleted },
            ),
            crews = filterCrews(filter),
            tutorials = HomeTutorialUiModel.listFrom(tutorialStep),
        )
    }

    private fun filterCrews(
        filter: HomeCrewFilter,
    ) = when (filter) {
        HomeCrewFilter.ALL -> testCrews
        HomeCrewFilter.BEFORE_VERIFICATION -> testCrews.filter { !it.isCompleted }
        HomeCrewFilter.COMPLETED -> testCrews.filter { it.isCompleted }
    }.toImmutableList()
}

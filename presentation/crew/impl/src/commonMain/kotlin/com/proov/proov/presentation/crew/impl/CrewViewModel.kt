package com.proov.proov.presentation.crew.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.core.model.paging.CursorPage
import com.proov.proov.domain.crew.model.CrewPage
import com.proov.proov.domain.crew.model.CrewStatus
import com.proov.proov.domain.crew.repository.CrewRepository
import com.proov.proov.presentation.crew.impl.model.CrewFilter
import com.proov.proov.presentation.crew.impl.model.CrewUiModel
import com.proov.proov.presentation.crew.impl.model.toCrewErrorMessage
import com.proov.proov.presentation.crew.impl.model.toUiModel
import com.proov.proov.presentation.crew.impl.paging.CursorPager
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.collections.immutable.toPersistentSet
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class CrewViewModel(private val crewRepository: CrewRepository, private val clock: Clock) : ViewModel() {
    private val uiStateFlow = MutableStateFlow(CrewUiState())
    internal val uiState: StateFlow<CrewUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<CrewSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<CrewSideEffect> = sideEffectChannel.receiveAsFlow()

    private var loadJob: Job? = null

    private val pagers: Map<CrewFilter, CursorPager<CrewUiModel>> = CrewFilter.entries.associateWith(::createPager)

    internal fun selectFilter(
        filter: CrewFilter,
    ) {
        uiStateFlow.update { it.copy(selectedFilter = filter) }
    }

    /** 진행 중과 종료된 모임의 첫 페이지를 함께 다시 불러온다. 하나라도 실패하면 이전 목록을 그대로 두고 안내한다. */
    internal fun loadCrews() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val ongoing = async { crewRepository.getCrewPage(CrewStatus.ONGOING, cursor = null) }
            val ended = async { crewRepository.getCrewPage(CrewStatus.ENDED, cursor = null) }
            val ongoingResult = ongoing.await()
            val endedResult = ended.await()

            val error = ongoingResult.exceptionOrNull() ?: endedResult.exceptionOrNull()
            if (error != null) {
                sideEffectChannel.send(CrewSideEffect.ShowToast(error.toCrewErrorMessage()))
                return@launch
            }

            val ongoingPage = ongoingResult.getOrThrow()
            val endedPage = endedResult.getOrThrow()
            pagers.getValue(CrewFilter.IN_PROGRESS).seed(ongoingPage.toUiModels())
            pagers.getValue(CrewFilter.COMPLETED).seed(endedPage.toUiModels())
            updateCounts(endedPage)
        }
    }

    /** 선택한 필터의 다음 페이지를 이어 붙인다. */
    internal fun loadMoreCrews() {
        pagers.getValue(uiStateFlow.value.selectedFilter).loadMore()
    }

    private fun createPager(
        filter: CrewFilter,
    ): CursorPager<CrewUiModel> = CursorPager(
        scope = viewModelScope,
        fetch = { cursor ->
            crewRepository.getCrewPage(filter.status, cursor)
                .onSuccess(::updateCounts)
                .map { it.toUiModels() }
        },
        key = { it.crewId },
        onChange = { crews, isLoadingMore ->
            uiStateFlow.update { state ->
                val loadingMore = state.loadingMoreFilters.toPersistentSet()
                state.copy(
                    crewsByFilter = (state.crewsByFilter + (filter to crews.toImmutableList())).toImmutableMap(),
                    loadingMoreFilters = if (isLoadingMore) {
                        loadingMore.adding(filter)
                    } else {
                        loadingMore.removing(filter)
                    },
                )
            }
        },
        onError = { sideEffectChannel.send(CrewSideEffect.ShowToast(it.toCrewErrorMessage())) },
    )

    private fun updateCounts(
        page: CrewPage,
    ) {
        val counts = persistentMapOf(
            CrewFilter.IN_PROGRESS to page.ongoingCount,
            CrewFilter.COMPLETED to page.endedCount,
        )
        uiStateFlow.update { it.copy(crewCounts = counts) }
    }

    private fun CrewPage.toUiModels(): CursorPage<CrewUiModel> {
        val timeZone = TimeZone.currentSystemDefault()
        val today = clock.todayIn(timeZone)
        return CursorPage(crews.items.map { it.toUiModel(timeZone, today) }, crews.nextCursor)
    }
}

private val CrewFilter.status: CrewStatus
    get() = when (this) {
        CrewFilter.IN_PROGRESS -> CrewStatus.ONGOING
        CrewFilter.COMPLETED -> CrewStatus.ENDED
    }

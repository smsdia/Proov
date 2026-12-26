package com.proov.proov.presentation.crew.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.domain.crew.model.CrewStatus
import com.proov.proov.domain.crew.repository.CrewRepository
import com.proov.proov.presentation.crew.impl.model.CrewFilter
import com.proov.proov.presentation.crew.impl.model.toCrewErrorMessage
import com.proov.proov.presentation.crew.impl.model.toUiModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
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

    internal fun selectFilter(
        filter: CrewFilter,
    ) {
        uiStateFlow.update { it.copy(selectedFilter = filter) }
    }

    /** 진행 중과 종료된 모임을 함께 다시 불러온다. 하나라도 실패하면 이전 목록을 그대로 두고 안내한다. */
    internal fun loadCrews() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val ongoing = async { crewRepository.getCrews(CrewStatus.ONGOING) }
            val ended = async { crewRepository.getCrews(CrewStatus.ENDED) }
            val ongoingResult = ongoing.await()
            val endedResult = ended.await()

            val error = ongoingResult.exceptionOrNull() ?: endedResult.exceptionOrNull()
            if (error != null) {
                sideEffectChannel.send(CrewSideEffect.ShowToast(error.toCrewErrorMessage()))
                return@launch
            }

            val timeZone = TimeZone.currentSystemDefault()
            val today = clock.todayIn(timeZone)
            val crewsByFilter = persistentMapOf(
                CrewFilter.IN_PROGRESS to
                    ongoingResult.getOrThrow().map { it.toUiModel(timeZone, today) }.toImmutableList(),
                CrewFilter.COMPLETED to endedResult.getOrThrow().map {
                    it.toUiModel(timeZone, today)
                }.toImmutableList(),
            )
            uiStateFlow.update { it.copy(crewsByFilter = crewsByFilter) }
        }
    }
}

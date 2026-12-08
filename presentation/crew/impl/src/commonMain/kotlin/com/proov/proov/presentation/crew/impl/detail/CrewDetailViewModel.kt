package com.proov.proov.presentation.crew.impl.detail

import androidx.lifecycle.ViewModel
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseFilter
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseUiModel
import com.proov.proov.presentation.crew.impl.detail.model.CrewTodayHistoryUiModel
import com.proov.proov.presentation.crew.impl.model.CrewUiModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** [crewId]에 해당하는 모임의 상세 상태를 만드는 ViewModel. [Factory]로 모임 id를 넘겨 생성한다. */
@AssistedInject
class CrewDetailViewModel(@Assisted private val crewId: String) : ViewModel() {
    // TODO: 서버 연동 시 crewId로 모임 상세를 조회하고 제거
    private val promises = CrewPromiseUiModel.fakes()

    private val uiStateFlow = MutableStateFlow(createUiState(CrewPromiseFilter.MINE))
    internal val uiState: StateFlow<CrewDetailUiState> = uiStateFlow.asStateFlow()

    internal fun selectFilter(
        filter: CrewPromiseFilter,
    ) {
        uiStateFlow.update { it.copy(selectedFilter = filter, promises = filterPromises(filter)) }
    }

    private fun createUiState(
        filter: CrewPromiseFilter,
    ) = CrewDetailUiState(
        crewName = CrewUiModel.fakes().firstOrNull { it.crewId == crewId }?.name.orEmpty(),
        todayHistories = CrewTodayHistoryUiModel.fakes(),
        selectedFilter = filter,
        promiseCounts = persistentMapOf(
            CrewPromiseFilter.MINE to promises.count { it.filter == CrewPromiseFilter.MINE },
            CrewPromiseFilter.FRIEND to promises.count { it.filter == CrewPromiseFilter.FRIEND },
        ),
        promises = filterPromises(filter),
    )

    private fun filterPromises(
        filter: CrewPromiseFilter,
    ) = promises.filter { it.filter == filter }.toImmutableList()

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(AppScope::class)
    fun interface Factory : ManualViewModelAssistedFactory {
        fun create(
            @Assisted crewId: String,
        ): CrewDetailViewModel
    }
}

package com.proov.proov.presentation.crew.impl

import androidx.lifecycle.ViewModel
import com.proov.proov.presentation.crew.impl.model.CrewFilter
import com.proov.proov.presentation.crew.impl.model.CrewUiModel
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

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class CrewViewModel : ViewModel() {
    private val crews = CrewUiModel.fakes()

    private val uiStateFlow = MutableStateFlow(createUiState(CrewFilter.IN_PROGRESS))
    internal val uiState: StateFlow<CrewUiState> = uiStateFlow.asStateFlow()

    internal fun selectFilter(
        filter: CrewFilter,
    ) {
        uiStateFlow.update { it.copy(selectedFilter = filter, crews = filterCrews(filter)) }
    }

    private fun createUiState(
        filter: CrewFilter,
    ) = CrewUiState(
        selectedFilter = filter,
        crewCounts = persistentMapOf(
            CrewFilter.IN_PROGRESS to crews.count { !it.isCompleted },
            CrewFilter.COMPLETED to crews.count { it.isCompleted },
        ),
        crews = filterCrews(filter),
    )

    private fun filterCrews(
        filter: CrewFilter,
    ) = crews.filter { it.isCompleted == (filter == CrewFilter.COMPLETED) }.toImmutableList()
}

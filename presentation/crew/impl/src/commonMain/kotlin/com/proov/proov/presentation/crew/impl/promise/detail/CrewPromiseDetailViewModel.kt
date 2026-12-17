package com.proov.proov.presentation.crew.impl.promise.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.detail.model.CrewDetailPromiseFilter
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseUiModel
import com.proov.proov.presentation.crew.impl.model.CrewUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailInfoUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailVerificationUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.reminder.CrewPromiseReminderStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** [promiseId]에 해당하는 공약의 상세 상태를 만드는 ViewModel. [Factory]로 공약 id를 넘겨 생성한다. */
@AssistedInject
class CrewPromiseDetailViewModel(@Assisted private val promiseId: String, reminderStore: CrewPromiseReminderStore) :
    ViewModel() {
    // TODO: 서버 연동 시 promiseId로 공약 상세를 조회하고 제거
    private val promise = CrewPromiseUiModel.fakes().firstOrNull { it.promiseId == promiseId }
    private val verifications = CrewPromiseDetailVerificationUiModel.fakes()

    private val uiStateFlow = MutableStateFlow(createUiState())
    internal val uiState: StateFlow<CrewPromiseDetailUiState> = uiStateFlow.asStateFlow()

    init {
        // 수정, 알림 설정 화면에서 저장한 알림 시간을 상세 정보에 바로 보여 준다
        viewModelScope.launch {
            reminderStore.reminderTime.collect { time ->
                uiStateFlow.update { it.copy(info = it.info.copy(reminderTime = time)) }
            }
        }
    }

    private fun createUiState() = CrewPromiseDetailUiState(
        crewName = CrewUiModel.fakes().firstOrNull()?.name.orEmpty(),
        promiseName = promise?.title.orEmpty(),
        achievementRate = promise?.achievementRate ?: 0,
        verifiedCount = verifications.size,
        streakDays = 5,
        goalCount = 20,
        isMine = promise?.filter == CrewDetailPromiseFilter.MINE,
        info = CrewPromiseDetailInfoUiModel.fake(),
        verifications = verifications,
        cheers = CrewCheerType.entries.associateWith { 1 }.toImmutableMap(),
    )

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(AppScope::class)
    fun interface Factory : ManualViewModelAssistedFactory {
        fun create(
            @Assisted promiseId: String,
        ): CrewPromiseDetailViewModel
    }
}

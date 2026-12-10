package com.proov.proov.presentation.crew.impl.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.detail.model.CrewLeaveSummaryUiModel
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseFilter
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseUiModel
import com.proov.proov.presentation.crew.impl.detail.model.CrewShareMenuItem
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
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** [crewId]에 해당하는 모임의 상세 상태를 만드는 ViewModel. [Factory]로 모임 id를 넘겨 생성한다. */
@AssistedInject
class CrewDetailViewModel(@Assisted private val crewId: String) : ViewModel() {
    // TODO: 서버 연동 시 crewId로 모임 상세를 조회하고 제거
    private val promises = CrewPromiseUiModel.fakes()
    private val crew = CrewUiModel.fakes().firstOrNull { it.crewId == crewId }

    // TODO: 서버 연동 시 로그인 사용자와 모임장을 비교해 구하고 제거
    private val isViewerLeader = true

    private val uiStateFlow = MutableStateFlow(createUiState(CrewPromiseFilter.MINE))
    internal val uiState: StateFlow<CrewDetailUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<CrewDetailSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<CrewDetailSideEffect> = sideEffectChannel.receiveAsFlow()

    internal fun selectFilter(
        filter: CrewPromiseFilter,
    ) {
        uiStateFlow.update { it.copy(selectedFilter = filter, promises = filterPromises(filter)) }
    }

    internal fun openCheerBottomSheet(
        promiseId: String,
    ) {
        val promise = promises.firstOrNull { it.promiseId == promiseId } ?: return
        uiStateFlow.update { it.copy(cheerTargetPromise = promise, selectedCheerType = null) }
    }

    internal fun selectCheer(
        cheerType: CrewCheerType,
    ) {
        uiStateFlow.update { it.copy(selectedCheerType = cheerType) }
    }

    internal fun dismissCheerBottomSheet() {
        uiStateFlow.update { it.copy(cheerTargetPromise = null, selectedCheerType = null) }
    }

    /** 바텀시트에서 고른 응원을 친구 공약에 보내고, 성공하면 바텀시트를 닫고 스낵바를 띄운다. 고른 응원이 없으면 무시한다. */
    internal fun sendCheer() {
        val state = uiState.value
        val cheerType = state.selectedCheerType
        if (state.cheerTargetPromise == null || cheerType == null) return

        viewModelScope.launch {
            // TODO: 서버 연동 시 응원 보내기 API(공약 id, 응원 종류)를 호출하고 실패를 처리
            dismissCheerBottomSheet()
            sideEffectChannel.send(CrewDetailSideEffect.ShowCheerSentSnackbar(cheerType))
        }
    }

    internal fun openInviteSheet() {
        uiStateFlow.update { it.copy(isInviteSheetVisible = true) }
    }

    internal fun dismissInviteSheet() {
        uiStateFlow.update { it.copy(isInviteSheetVisible = false) }
    }

    internal fun openEndDialog() {
        uiStateFlow.update { it.copy(isEndDialogVisible = true) }
    }

    internal fun dismissEndDialog() {
        uiStateFlow.update { it.copy(isEndDialogVisible = false) }
    }

    /** 나가기 바텀시트를 열 때마다 확인 체크를 해제해 이전 선택이 남지 않게 한다. */
    internal fun openLeaveSheet() {
        uiStateFlow.update { it.copy(isLeaveSheetVisible = true, isLeaveChecked = false) }
    }

    internal fun dismissLeaveSheet() {
        uiStateFlow.update { it.copy(isLeaveSheetVisible = false, isLeaveChecked = false) }
    }

    internal fun toggleLeaveCheck() {
        uiStateFlow.update { it.copy(isLeaveChecked = !it.isLeaveChecked) }
    }

    internal fun openShareMenu() {
        uiStateFlow.update { it.copy(isShareMenuVisible = true) }
    }

    internal fun dismissShareMenu() {
        uiStateFlow.update { it.copy(isShareMenuVisible = false) }
    }

    private fun createUiState(
        filter: CrewPromiseFilter,
    ) = CrewDetailUiState(
        crewName = crew?.name.orEmpty(),
        memberCount = crew?.memberCount ?: 0,
        inviteCode = crew?.inviteCode.orEmpty(),
        isViewerLeader = isViewerLeader,
        shareMenuItems = CrewShareMenuItem.visibleItems(isViewerLeader, crew?.memberCount ?: 0),
        leaveSummary = CrewLeaveSummaryUiModel.fake(nextLeaderName = "달리는 판다".takeIf { isViewerLeader }),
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

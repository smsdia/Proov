package com.proov.proov.presentation.crew.impl.promise.detail.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.domain.promise.model.PromiseVerificationGroup
import com.proov.proov.domain.promise.model.VerificationRecord
import com.proov.proov.domain.promise.repository.VerificationRepository
import com.proov.proov.presentation.crew.impl.model.toCrewErrorMessage
import com.proov.proov.presentation.crew.impl.paging.CursorPager
import com.proov.proov.presentation.crew.impl.promise.detail.history.model.CrewPromiseHistoryGroupUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.history.model.toHistoryUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.history.model.toUiModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

// 공약 묶음과 공약마다 담을 기록을 서버 기본 크기만큼 끊어 읽는다
internal const val HISTORY_GROUP_PAGE_SIZE = 20
internal const val HISTORY_RECORD_PAGE_SIZE = 20

/**
 * 인증이 있는 내 공약을 묶어 보여 주는 ViewModel. 공약 묶음과 공약마다의 기록을 각각 [CursorPager]로 이어 읽는다.
 * 공약 안의 기록은 나의 인증 기록 응답에 함께 온 첫 기록과 공약별 커서에서 시작해 공약별 인증 기록을 이어 읽는다.
 */
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class CrewPromiseHistoryViewModel(private val verificationRepository: VerificationRepository) : ViewModel() {
    private val uiStateFlow = MutableStateFlow(CrewPromiseHistoryUiState())
    internal val uiState: StateFlow<CrewPromiseHistoryUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<CrewPromiseHistorySideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<CrewPromiseHistorySideEffect> = sideEffectChannel.receiveAsFlow()

    private val recordPagers = mutableMapOf<String, CursorPager<VerificationRecord>>()
    private var lastGroups: List<PromiseVerificationGroup> = emptyList()

    private val groupPager = CursorPager(
        scope = viewModelScope,
        fetch = { cursor ->
            verificationRepository.getMyVerifications(
                cursor = cursor,
                size = HISTORY_GROUP_PAGE_SIZE,
                recordSize = HISTORY_RECORD_PAGE_SIZE,
            )
        },
        key = PromiseVerificationGroup::promiseId,
        onChange = ::showGroups,
        onError = ::showError,
    )

    /** 공약 묶음을 첫 페이지부터 다시 불러온다. 펼쳐 둔 공약은 그대로 펼친다. 실패하면 이전 목록을 둔다. */
    internal fun loadGroups() {
        groupPager.refresh()
    }

    /** 공약 묶음의 다음 페이지를 이어 붙인다. 마지막 페이지이거나 이미 받는 중이면 무시한다. */
    internal fun loadMoreGroups() {
        groupPager.loadMore()
    }

    /** [promiseId] 그룹을 펼치거나 접는다. */
    internal fun toggleGroup(
        promiseId: String,
    ) {
        updateGroup(promiseId) { it.copy(isExpanded = !it.isExpanded) }
    }

    /** 펼친 [promiseId] 그룹의 다음 기록을 이어 붙인다. 마지막 기록까지 받았거나 이미 받는 중이면 무시한다. */
    internal fun loadMoreRecords(
        promiseId: String,
    ) {
        recordPagers[promiseId]?.loadMore()
    }

    /**
     * 받은 공약 묶음으로 그룹을 다시 그린다. 펼침 상태는 공약마다 그대로 둔다.
     * 처음 보거나 서버 내용이 바뀐 공약만 기록 페이저를 응답의 첫 기록으로 되돌리고, 나머지는 이어 받은 기록을 둔다.
     */
    private fun showGroups(
        groups: List<PromiseVerificationGroup>,
        isLoadingMore: Boolean,
    ) {
        val previous = lastGroups.associateBy { it.promiseId }
        val changed = groups.filter { previous[it.promiseId] != it }
        lastGroups = groups
        val shown = uiStateFlow.value.groups.associateBy { it.id }
        uiStateFlow.update { state ->
            state.copy(
                groups = groups.map { group ->
                    val current = shown[group.promiseId]
                    if (current == null || group in changed) {
                        group.toUiModel().copy(isExpanded = current?.isExpanded == true)
                    } else {
                        current
                    }
                }.toImmutableList(),
                isLoadingMore = isLoadingMore,
            )
        }
        changed.forEach { group ->
            recordPagers.getOrPut(group.promiseId) { recordPager(group.promiseId) }
                .seed(group.records, group.nextRecordsCursor)
        }
    }

    private fun recordPager(
        promiseId: String,
    ) = CursorPager(
        scope = viewModelScope,
        fetch = { cursor ->
            verificationRepository.getPromiseVerifications(promiseId, cursor = cursor, size = HISTORY_RECORD_PAGE_SIZE)
                .map { it.records }
        },
        key = VerificationRecord::verificationId,
        onChange = { records, isLoadingMore ->
            updateGroup(promiseId) { group ->
                group.copy(
                    entries = records.map { it.toHistoryUiModel() }.toImmutableList(),
                    isLoadingMore = isLoadingMore,
                )
            }
        },
        onError = ::showError,
    )

    private fun updateGroup(
        promiseId: String,
        transform: (CrewPromiseHistoryGroupUiModel) -> CrewPromiseHistoryGroupUiModel,
    ) {
        uiStateFlow.update { state ->
            state.copy(groups = state.groups.map { if (it.id == promiseId) transform(it) else it }.toImmutableList())
        }
    }

    private suspend fun showError(
        error: Throwable,
    ) {
        sideEffectChannel.send(CrewPromiseHistorySideEffect.ShowToast(error.toCrewErrorMessage()))
    }
}

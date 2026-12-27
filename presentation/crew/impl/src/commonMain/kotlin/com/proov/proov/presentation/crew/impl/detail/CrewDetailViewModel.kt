package com.proov.proov.presentation.crew.impl.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.domain.crew.model.CrewException
import com.proov.proov.domain.crew.model.CrewPromises
import com.proov.proov.domain.crew.model.CrewRole
import com.proov.proov.domain.crew.repository.CrewRepository
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.detail.model.CrewDetailPromiseFilter
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseUiModel
import com.proov.proov.presentation.crew.impl.detail.model.CrewShareMenuItem
import com.proov.proov.presentation.crew.impl.detail.model.toUiModel
import com.proov.proov.presentation.crew.impl.model.toCrewErrorMessage
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentMap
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
import org.jetbrains.compose.resources.StringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_invite_code_error_ended

/** [crewId]에 해당하는 모임의 상세 상태를 만드는 ViewModel. [Factory]로 모임 id를 넘겨 생성한다. */
@AssistedInject
class CrewDetailViewModel(@Assisted private val crewId: String, private val crewRepository: CrewRepository) :
    ViewModel() {
    private val uiStateFlow = MutableStateFlow(CrewDetailUiState())
    internal val uiState: StateFlow<CrewDetailUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<CrewDetailSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<CrewDetailSideEffect> = sideEffectChannel.receiveAsFlow()

    private var loadJob: Job? = null
    private var sheetJob: Job? = null
    private var isClosedAsNotMember = false

    /**
     * 모임 정보, 두 공약 목록, 오늘의 인증을 함께 다시 불러온다. 모임 정보가 실패하면 이전 화면을 그대로 두고 안내하고,
     * 나머지가 실패하면 그 영역만 이전 값을 둔다. 어느 쪽이든 참여자가 아니면 상세를 닫는다.
     */
    internal fun loadDetail() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val detail = async { crewRepository.getCrewDetail(crewId) }
            val myPromises = async { crewRepository.getMyPromises(crewId) }
            val friendPromises = async { crewRepository.getFriendPromises(crewId) }
            val todayVerifications = async { crewRepository.getTodayVerifications(crewId) }
            val detailResult = detail.await()
            val myResult = myPromises.await()
            val friendResult = friendPromises.await()
            val todayResult = todayVerifications.await()

            val errors = listOf(detailResult, myResult, friendResult, todayResult).mapNotNull { it.exceptionOrNull() }
            if (errors.any { it is CrewException.NotFound }) {
                closeAsNotMember()
                return@launch
            }
            detailResult.onFailure {
                sideEffectChannel.send(CrewDetailSideEffect.ShowToast(it.toCrewErrorMessage()))
                return@launch
            }

            val crew = detailResult.getOrThrow()
            val isViewerLeader = crew.myRole == CrewRole.OWNER
            uiStateFlow.update { state ->
                state.copy(
                    crewName = crew.name,
                    memberCount = crew.memberCount,
                    isViewerLeader = isViewerLeader,
                    shareMenuItems = CrewShareMenuItem.visibleItems(isViewerLeader),
                    todayHistories = todayResult.getOrNull()?.map { it.toUiModel() }?.toImmutableList()
                        ?: state.todayHistories,
                    promisesByFilter = state.promisesByFilter
                        .withPromises(CrewDetailPromiseFilter.MINE, myResult.getOrNull())
                        .withPromises(CrewDetailPromiseFilter.FRIEND, friendResult.getOrNull()),
                    promiseCounts = state.promiseCounts
                        .withCount(CrewDetailPromiseFilter.MINE, myResult.getOrNull())
                        .withCount(CrewDetailPromiseFilter.FRIEND, friendResult.getOrNull()),
                )
            }
        }
    }

    internal fun selectFilter(
        filter: CrewDetailPromiseFilter,
    ) {
        uiStateFlow.update { it.copy(selectedFilter = filter) }
    }

    /** 응원하지 않은 친구 공약만 응원 바텀시트를 연다. */
    internal fun openCheerBottomSheet(
        promiseId: String,
    ) {
        val promise = uiState.value.promisesByFilter[CrewDetailPromiseFilter.FRIEND]
            ?.firstOrNull { it.promiseId == promiseId && !it.isCheeredToday }
            ?: return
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
            // TODO: 응원 API 연동 시 호출하고, 성공하면 해당 공약의 isCheeredToday를 true로 바꾼다
            dismissCheerBottomSheet()
            sideEffectChannel.send(CrewDetailSideEffect.ShowCheerSentSnackbar(cheerType))
        }
    }

    /** 초대 코드는 재발급으로 바뀔 수 있어 시트를 열 때마다 새로 받아 온 뒤 연다. */
    internal fun openInviteSheet() {
        if (sheetJob?.isActive == true) return
        sheetJob = viewModelScope.launch {
            crewRepository.getInviteCode(crewId)
                .onSuccess { inviteCode -> uiStateFlow.update { it.copy(inviteCode = inviteCode) } }
                .onFailure { error ->
                    val message = Res.string.crew_invite_code_error_ended.takeIf { error is CrewException.Ended }
                    handleSheetFailure(error, message)
                }
        }
    }

    internal fun dismissInviteSheet() {
        uiStateFlow.update { it.copy(inviteCode = null) }
    }

    /** 사라질 기록 수를 받아 온 뒤 나가기 바텀시트를 연다. */
    internal fun openLeaveSheet() {
        if (sheetJob?.isActive == true) return
        sheetJob = viewModelScope.launch {
            crewRepository.getLeavePreview(crewId)
                .onSuccess { preview -> uiStateFlow.update { it.copy(leaveSummary = preview.toUiModel()) } }
                .onFailure { handleSheetFailure(it) }
        }
    }

    internal fun dismissLeaveSheet() {
        uiStateFlow.update { it.copy(leaveSummary = null) }
    }

    /** 참여자가 아니면 상세를 닫고, 그 외에는 [message]나 공통 문구로 안내한다. */
    private suspend fun handleSheetFailure(
        error: Throwable,
        message: StringResource? = null,
    ) {
        if (error is CrewException.NotFound) {
            closeAsNotMember()
        } else {
            sideEffectChannel.send(CrewDetailSideEffect.ShowToast(message ?: error.toCrewErrorMessage()))
        }
    }

    /** 로드와 시트 요청이 함께 404를 받아도 화면을 두 번 닫지 않도록 한 번만 보낸다. */
    private suspend fun closeAsNotMember() {
        if (isClosedAsNotMember) return
        isClosedAsNotMember = true
        sideEffectChannel.send(CrewDetailSideEffect.CloseAsNotMember)
    }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(AppScope::class)
    fun interface Factory : ManualViewModelAssistedFactory {
        fun create(
            @Assisted crewId: String,
        ): CrewDetailViewModel
    }
}

/** [promises]를 받았을 때만 [filter]의 목록을 바꾸고, 실패했으면 이전 목록을 둔다. */
private fun ImmutableMap<CrewDetailPromiseFilter, ImmutableList<CrewPromiseUiModel>>.withPromises(
    filter: CrewDetailPromiseFilter,
    promises: CrewPromises?,
): ImmutableMap<CrewDetailPromiseFilter, ImmutableList<CrewPromiseUiModel>> = promises
    ?.let { received ->
        val items = received.promises.map { promise -> promise.toUiModel(filter) }.toImmutableList()
        toPersistentMap().putting(filter, items)
    }
    ?: this

private fun ImmutableMap<CrewDetailPromiseFilter, Int>.withCount(
    filter: CrewDetailPromiseFilter,
    promises: CrewPromises?,
): ImmutableMap<CrewDetailPromiseFilter, Int> = promises
    ?.let { toPersistentMap().putting(filter, it.promiseCount) }
    ?: this

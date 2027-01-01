package com.proov.proov.presentation.crew.impl.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.crew.model.CrewException
import com.proov.proov.domain.crew.model.CrewPromises
import com.proov.proov.domain.crew.model.CrewRole
import com.proov.proov.domain.crew.repository.CrewRepository
import com.proov.proov.domain.promise.cheer.model.CheerException
import com.proov.proov.domain.promise.cheer.repository.CheerRepository
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.detail.model.CrewDetailPromiseFilter
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseUiModel
import com.proov.proov.presentation.crew.impl.detail.model.CrewShareMenuItem
import com.proov.proov.presentation.crew.impl.detail.model.toUiModel
import com.proov.proov.presentation.crew.impl.detail.model.toUiModelOrNull
import com.proov.proov.presentation.crew.impl.model.CrewInviteSheetMessage
import com.proov.proov.presentation.crew.impl.model.closesCheerSheet
import com.proov.proov.presentation.crew.impl.model.toCheerErrorMessage
import com.proov.proov.presentation.crew.impl.model.toCrewErrorMessage
import com.proov.proov.presentation.crew.impl.util.CloseOnce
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
import proov.presentation.crew.impl.generated.resources.crew_cheer_error_already_sent_today
import proov.presentation.crew.impl.generated.resources.crew_detail_end_failed
import proov.presentation.crew.impl.generated.resources.crew_detail_leave_error_ended
import proov.presentation.crew.impl.generated.resources.crew_detail_leave_failed
import proov.presentation.crew.impl.generated.resources.crew_error_network
import proov.presentation.crew.impl.generated.resources.crew_invite_code_error_ended
import proov.presentation.crew.impl.generated.resources.crew_invite_reissue_failed
import proov.presentation.crew.impl.generated.resources.crew_invite_reissued
import proov.presentation.crew.impl.generated.resources.crew_promise_error_deleted

/** [crewId]에 해당하는 모임의 상세 상태를 만드는 ViewModel. [Factory]로 모임 id를 넘겨 생성한다. */
@AssistedInject
class CrewDetailViewModel(
    @Assisted private val crewId: String,
    private val crewRepository: CrewRepository,
    private val cheerRepository: CheerRepository,
) : ViewModel() {
    private val uiStateFlow = MutableStateFlow(CrewDetailUiState())
    internal val uiState: StateFlow<CrewDetailUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<CrewDetailSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<CrewDetailSideEffect> = sideEffectChannel.receiveAsFlow()

    private var loadJob: Job? = null
    private var sheetJob: Job? = null
    private var reissueJob: Job? = null
    private var manageJob: Job? = null
    private val sendingCheerPromiseIds = mutableSetOf<String>()
    private val closeOnce = CloseOnce(sideEffectChannel)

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
                closeOnce.send(CrewDetailSideEffect.CloseAsNotMember)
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
                    todayHistories = todayResult.getOrNull()?.mapNotNull { it.toUiModelOrNull() }?.toImmutableList()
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

    /** 바텀시트를 닫는다. 보내는 중인 응원은 결과만 반영하므로 다른 공약의 바텀시트를 열어 바로 보낼 수 있다. */
    internal fun dismissCheerBottomSheet() {
        uiStateFlow.update { it.copy(cheerTargetPromise = null, selectedCheerType = null) }
    }

    /**
     * 바텀시트에서 고른 응원을 친구 공약에 보낸다. 성공하면 오늘 응원한 공약으로 바꾸고 스낵바를 띄운다.
     * 이미 보냈으면 응원한 공약으로만 바꾸고, 그 외 거절은 바텀시트를 닫고 안내한다. 알 수 없는 실패는 고른 응원을 둔 채 안내한다.
     * 고른 응원이 없거나 같은 공약에 보내는 중이면 무시한다. 결과가 오기 전에 다른 공약의 바텀시트를 열었으면 그 바텀시트는 두고 결과만 반영한다.
     */
    internal fun sendCheer() {
        val state = uiState.value
        val promiseId = state.cheerTargetPromise?.promiseId
        val cheerType = state.selectedCheerType
        if (promiseId == null || cheerType == null || !sendingCheerPromiseIds.add(promiseId)) return

        viewModelScope.launch {
            cheerRepository.sendPromiseCheer(promiseId, cheerType.cheerType)
                .onSuccess {
                    closeCheerBottomSheet(promiseId)
                    markCheeredToday(promiseId)
                    sideEffectChannel.send(CrewDetailSideEffect.ShowCheerSentSnackbar(cheerType))
                }
                .onFailure { error -> handleCheerFailure(promiseId, error) }
            sendingCheerPromiseIds.remove(promiseId)
        }
    }

    private suspend fun handleCheerFailure(
        promiseId: String,
        error: Throwable,
    ) {
        when (error) {
            is CheerException.AlreadySent -> {
                closeCheerBottomSheet(promiseId)
                markCheeredToday(promiseId)
                sideEffectChannel.send(CrewDetailSideEffect.ShowToast(Res.string.crew_cheer_error_already_sent_today))
            }
            is CheerException.TargetNotFound -> {
                closeCheerBottomSheet(promiseId)
                sideEffectChannel.send(CrewDetailSideEffect.ShowToast(Res.string.crew_promise_error_deleted))
                loadDetail()
            }
            is CheerException.NotMember -> closeOnce.send(CrewDetailSideEffect.CloseAsNotMember)
            else -> {
                if (error.closesCheerSheet) closeCheerBottomSheet(promiseId)
                sideEffectChannel.send(CrewDetailSideEffect.ShowToast(error.toCheerErrorMessage()))
            }
        }
    }

    /** [promiseId]에 보낸 응원의 결과로 바텀시트를 닫는다. 그새 다른 공약의 바텀시트를 열었으면 그대로 둔다. */
    private fun closeCheerBottomSheet(
        promiseId: String,
    ) {
        uiStateFlow.update { state ->
            if (state.cheerTargetPromise?.promiseId == promiseId) {
                state.copy(cheerTargetPromise = null, selectedCheerType = null)
            } else {
                state
            }
        }
    }

    /** 다음 로드에서 서버의 `cheeredToday`로 맞춰지기 전까지 [promiseId] 친구 공약의 응원 버튼을 막는다. */
    private fun markCheeredToday(
        promiseId: String,
    ) {
        uiStateFlow.update { state ->
            val friends = state.promisesByFilter[CrewDetailPromiseFilter.FRIEND] ?: return@update state
            val updated = friends
                .map { if (it.promiseId == promiseId) it.copy(isCheeredToday = true) else it }
                .toImmutableList()
            state.copy(
                promisesByFilter = state.promisesByFilter.toPersistentMap().putting(
                    CrewDetailPromiseFilter.FRIEND,
                    updated
                )
            )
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
        uiStateFlow.update { it.copy(inviteCode = null, inviteSheetMessage = null) }
    }

    /**
     * 모임장이 초대 코드를 재발급해 열린 시트의 코드를 바꾸고 시트 안에 결과를 띄운다. 이전 코드는 서버에서 바로 무효가 된다.
     * 참여자가 아니면 화면을 닫는다. 모임장이 아니거나 시트가 닫혔거나 요청 중이면 무시하고, 응답 전에 시트를 닫았으면 결과를 버린다.
     */
    internal fun reissueInviteCode() {
        val state = uiStateFlow.value
        if (!state.isViewerLeader || state.inviteCode == null || reissueJob?.isActive == true) return
        reissueJob = viewModelScope.launch {
            crewRepository.reissueInviteCode(crewId)
                .onSuccess { inviteCode ->
                    showInviteSheetMessage(Res.string.crew_invite_reissued) { it.copy(inviteCode = inviteCode) }
                }
                .onFailure { error ->
                    when (error) {
                        is CrewException.NotFound -> closeOnce.send(CrewDetailSideEffect.CloseAsNotMember)
                        is CrewException.Ended -> showInviteSheetMessage(Res.string.crew_invite_code_error_ended)
                        is ProovException.NetworkUnavailable -> showInviteSheetMessage(Res.string.crew_error_network)
                        else -> showInviteSheetMessage(Res.string.crew_invite_reissue_failed)
                    }
                }
        }
    }

    private fun showInviteSheetMessage(
        message: StringResource,
        transform: (CrewDetailUiState) -> CrewDetailUiState = { it },
    ) {
        uiStateFlow.update { state ->
            if (state.inviteCode ==
                null
            ) {
                state
            } else {
                transform(state).copy(inviteSheetMessage = CrewInviteSheetMessage(message))
            }
        }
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

    /** 두 탭 모두에서 종료된 공약을 숨길지 정한다. */
    internal fun toggleOngoingOnly(
        checked: Boolean,
    ) {
        uiStateFlow.update { it.copy(isOngoingOnly = checked) }
    }

    /** 모임장이 모임을 종료하고 모임 탭으로 돌아간다. 실패하면 화면에 남아 안내한다. 요청 중이면 무시한다. */
    internal fun endCrew() {
        manage(failedMessage = Res.string.crew_detail_end_failed) { crewRepository.endCrew(crewId) }
    }

    /** 멤버가 모임을 나가고 모임 탭으로 돌아간다. 나가기 바텀시트는 바로 닫는다. 요청 중이면 무시한다. */
    internal fun leaveCrew() {
        dismissLeaveSheet()
        manage(
            failedMessage = Res.string.crew_detail_leave_failed,
            endedMessage = Res.string.crew_detail_leave_error_ended,
        ) { crewRepository.leaveCrew(crewId) }
    }

    /** [request]를 보내 성공하면 모임 탭으로 돌아간다. 종료된 모임 거절은 [endedMessage]가 있으면 그 문구로, 없으면 [failedMessage]로 안내한다. */
    private fun manage(
        failedMessage: StringResource,
        endedMessage: StringResource? = null,
        request: suspend () -> Result<Unit>,
    ) {
        if (manageJob?.isActive == true) return
        uiStateFlow.update { it.copy(isManaging = true) }
        manageJob = viewModelScope.launch {
            request()
                // 모임 탭으로 떠나므로 성공하면 관리 중으로 둔 채 이동한다
                .onSuccess { closeOnce.send(CrewDetailSideEffect.NavigateToCrewList) }
                .onFailure { error ->
                    uiStateFlow.update { it.copy(isManaging = false) }
                    when (error) {
                        is CrewException.NotFound -> closeOnce.send(CrewDetailSideEffect.CloseAsNotMember)
                        is CrewException.Ended ->
                            sideEffectChannel.send(CrewDetailSideEffect.ShowToast(endedMessage ?: failedMessage))
                        is ProovException.NetworkUnavailable ->
                            sideEffectChannel.send(CrewDetailSideEffect.ShowToast(Res.string.crew_error_network))
                        else -> sideEffectChannel.send(CrewDetailSideEffect.ShowToast(failedMessage))
                    }
                }
        }
    }

    /** 참여자가 아니면 상세를 닫고, 그 외에는 [message]나 공통 문구로 안내한다. */
    private suspend fun handleSheetFailure(
        error: Throwable,
        message: StringResource? = null,
    ) {
        if (error is CrewException.NotFound) {
            closeOnce.send(CrewDetailSideEffect.CloseAsNotMember)
        } else {
            sideEffectChannel.send(CrewDetailSideEffect.ShowToast(message ?: error.toCrewErrorMessage()))
        }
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

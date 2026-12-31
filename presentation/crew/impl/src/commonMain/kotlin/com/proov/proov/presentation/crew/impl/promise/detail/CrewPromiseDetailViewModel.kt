package com.proov.proov.presentation.crew.impl.promise.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.domain.promise.cheer.model.CheerException
import com.proov.proov.domain.promise.cheer.repository.CheerRepository
import com.proov.proov.domain.promise.model.PromiseException
import com.proov.proov.domain.promise.model.VerificationRecord
import com.proov.proov.domain.promise.repository.PromiseRepository
import com.proov.proov.domain.promise.repository.VerificationRepository
import com.proov.proov.presentation.crew.impl.model.toCrewErrorMessage
import com.proov.proov.presentation.crew.impl.paging.CursorPager
import com.proov.proov.presentation.crew.impl.promise.detail.model.toDetailUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.toInfoUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.toUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.toUiModels
import com.proov.proov.presentation.crew.impl.promise.detail.reminder.CrewPromiseReminderStore
import com.proov.proov.presentation.crew.impl.util.CloseOnce
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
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
import org.jetbrains.compose.resources.StringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_delete_completed
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_delete_failed
import proov.presentation.crew.impl.generated.resources.crew_promise_error_deleted
import kotlin.time.Clock

// 인증 내역은 서버 기본 크기만큼 끊어 읽는다
internal const val VERIFICATION_PAGE_SIZE = 20

/** [promiseId]에 해당하는 공약의 상세 상태를 만드는 ViewModel. [Factory]로 공약 id를 넘겨 생성한다. */
@AssistedInject
class CrewPromiseDetailViewModel(
    @Assisted private val promiseId: String,
    private val reminderStore: CrewPromiseReminderStore,
    private val promiseRepository: PromiseRepository,
    private val verificationRepository: VerificationRepository,
    private val cheerRepository: CheerRepository,
    private val clock: Clock,
) : ViewModel() {
    // 첫 화면에서 빈 상태가 먼저 보이지 않도록 ON_START에서 받기 전부터 받는 중으로 둔다
    private val uiStateFlow = MutableStateFlow(CrewPromiseDetailUiState(isLoadingCheers = true))
    internal val uiState: StateFlow<CrewPromiseDetailUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<CrewPromiseDetailSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<CrewPromiseDetailSideEffect> = sideEffectChannel.receiveAsFlow()

    private val verificationPager = CursorPager(
        scope = viewModelScope,
        fetch = { cursor ->
            verificationRepository.getPromiseVerifications(promiseId, cursor = cursor, size = VERIFICATION_PAGE_SIZE)
                .onSuccess { page ->
                    uiStateFlow.update {
                        it.copy(ownerNickname = page.authorNickname, verificationCount = page.verificationCount)
                    }
                }
                .map { it.records }
        },
        key = VerificationRecord::verificationId,
        onChange = { records, isLoadingMore ->
            val timeZone = TimeZone.currentSystemDefault()
            uiStateFlow.update { state ->
                state.copy(
                    verifications = records.map { it.toDetailUiModel(timeZone) }.toImmutableList(),
                    isLoadingMoreVerifications = isLoadingMore,
                )
            }
        },
        onError = { handleFailure(it) },
    )
    private var promiseJob: Job? = null
    private var cheersJob: Job? = null
    private var deleteJob: Job? = null
    private val closeOnce = CloseOnce(sideEffectChannel)

    init {
        // 수정, 알림 설정 화면에서 저장한 알림 시간을 상세 정보에 바로 보여 준다
        viewModelScope.launch {
            reminderStore.reminderTime.collect { time ->
                uiStateFlow.update { it.copy(info = it.info?.copy(reminderTime = time)) }
            }
        }
    }

    /**
     * 상단 요약과 상세 정보를 함께 다시 불러온다. 각각 받은 값만 반영하고, 실패하면 받았던 값을 그대로 둔다.
     * 둘 다 실패해도 안내는 한 번만 한다.
     */
    internal fun loadPromise() {
        promiseJob?.cancel()
        promiseJob = viewModelScope.launch {
            val summary = async { promiseRepository.getPromiseSummary(promiseId) }
            val detail = async { promiseRepository.getPromiseDetail(promiseId) }
            val summaryResult = summary.await()
            val detailResult = detail.await()

            val today = clock.todayIn(TimeZone.currentSystemDefault())
            uiStateFlow.update { state ->
                state.copy(
                    summary = summaryResult.getOrNull()?.toUiModel(today) ?: state.summary,
                    info = detailResult.getOrNull()?.toInfoUiModel(reminderStore.reminderTime.value) ?: state.info,
                )
            }
            (summaryResult.exceptionOrNull() ?: detailResult.exceptionOrNull())?.let { handleFailure(it) }
        }
    }

    /** 인증 내역을 첫 페이지부터 다시 불러온다. 실패하면 이전 목록을 둔다. */
    internal fun loadVerifications() {
        verificationPager.refresh()
    }

    /**
     * 받은 응원을 다시 불러온다. 받는 동안만 로딩 상태로 둔다. 공약이 사라졌으면 화면을 닫고,
     * 그 외 실패는 부가 정보라 안내 없이 이전 값(처음이면 빈 목록)을 보여 준다.
     */
    internal fun loadCheers() {
        cheersJob?.cancel()
        cheersJob = viewModelScope.launch {
            uiStateFlow.update { it.copy(isLoadingCheers = true) }
            val result = cheerRepository.getReceivedCheers(promiseId)
            uiStateFlow.update { state ->
                state.copy(cheers = result.getOrNull()?.toUiModels() ?: state.cheers, isLoadingCheers = false)
            }
            if (result.exceptionOrNull() is CheerException.TargetNotFound) {
                closeOnce.send(CrewPromiseDetailSideEffect.CloseWithToast(Res.string.crew_promise_error_deleted))
            }
        }
    }

    /** 인증 내역의 다음 페이지를 이어 붙인다. 마지막 페이지이거나 이미 받는 중이면 무시한다. */
    internal fun loadMoreVerifications() {
        verificationPager.loadMore()
    }

    /** 함께 사라질 기록 수를 받아 온 뒤 삭제 바텀시트를 연다. */
    internal fun openDeleteSheet() {
        if (deleteJob?.isActive == true) return
        uiStateFlow.update { it.copy(isDeleting = true) }
        deleteJob = viewModelScope.launch {
            promiseRepository.getDeletionPreview(promiseId)
                .onSuccess { preview ->
                    uiStateFlow.update {
                        it.copy(
                            deletePreview = CrewPromiseDeletePreviewUiModel(
                                promiseName = preview.title,
                                verificationCount = preview.verificationCount,
                            ),
                        )
                    }
                }
                .onFailure { handleFailure(it) }
            uiStateFlow.update { it.copy(isDeleting = false) }
        }
    }

    internal fun dismissDeleteSheet() {
        uiStateFlow.update { it.copy(deletePreview = null) }
    }

    /** 시트를 닫고 공약을 지운 뒤 화면을 닫는다. 실패하면 안내한다. */
    internal fun deletePromise() {
        if (deleteJob?.isActive == true) return
        // 시트는 별도 창이라 로딩 오버레이가 덮지 못하므로 먼저 닫는다
        dismissDeleteSheet()
        uiStateFlow.update { it.copy(isDeleting = true) }
        deleteJob = viewModelScope.launch {
            promiseRepository.deletePromise(promiseId)
                .onSuccess {
                    closeOnce.send(
                        CrewPromiseDetailSideEffect.CloseWithToast(Res.string.crew_promise_detail_delete_completed)
                    )
                }
                .onFailure {
                    uiStateFlow.update { state -> state.copy(isDeleting = false) }
                    handleFailure(it, Res.string.crew_promise_detail_delete_failed)
                }
        }
    }

    /** 공약이 사라졌거나 참여자가 아니면 화면을 닫고, 그 외에는 [message]나 공통 문구로 안내한다. */
    private suspend fun handleFailure(
        error: Throwable,
        message: StringResource? = null,
    ) {
        when (error) {
            is PromiseException.PromiseNotFound ->
                closeOnce.send(CrewPromiseDetailSideEffect.CloseWithToast(Res.string.crew_promise_error_deleted))
            is PromiseException.NotMember -> closeOnce.send(CrewPromiseDetailSideEffect.CloseAsNotMember)
            else -> sideEffectChannel.send(CrewPromiseDetailSideEffect.ShowToast(message ?: error.toCrewErrorMessage()))
        }
    }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(AppScope::class)
    fun interface Factory : ManualViewModelAssistedFactory {
        fun create(
            @Assisted promiseId: String,
        ): CrewPromiseDetailViewModel
    }
}

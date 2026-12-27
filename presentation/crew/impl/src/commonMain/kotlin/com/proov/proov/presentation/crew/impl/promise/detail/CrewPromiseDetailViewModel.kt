package com.proov.proov.presentation.crew.impl.promise.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.domain.promise.model.PromiseException
import com.proov.proov.domain.promise.model.VerificationRecord
import com.proov.proov.domain.promise.repository.PromiseRepository
import com.proov.proov.domain.promise.repository.VerificationRepository
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.detail.model.CrewDetailPromiseFilter
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseUiModel
import com.proov.proov.presentation.crew.impl.model.CrewUiModel
import com.proov.proov.presentation.crew.impl.model.toCrewErrorMessage
import com.proov.proov.presentation.crew.impl.paging.CursorPager
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailInfoUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.toDetailUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.reminder.CrewPromiseReminderStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.StringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_delete_completed
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_delete_failed
import proov.presentation.crew.impl.generated.resources.crew_promise_error_deleted

// 인증 내역은 서버 기본 크기만큼 끊어 읽는다
internal const val VERIFICATION_PAGE_SIZE = 20

/** [promiseId]에 해당하는 공약의 상세 상태를 만드는 ViewModel. [Factory]로 공약 id를 넘겨 생성한다. */
@AssistedInject
class CrewPromiseDetailViewModel(
    @Assisted private val promiseId: String,
    reminderStore: CrewPromiseReminderStore,
    private val promiseRepository: PromiseRepository,
    private val verificationRepository: VerificationRepository,
) : ViewModel() {
    // TODO: 공약 상세 조회 배포 후 promiseId로 공약 상세를 조회해 상단 요약, 상세 정보, isMine을 채우고 제거
    private val promise = CrewPromiseUiModel.fakes().firstOrNull { it.promiseId == promiseId }

    private val uiStateFlow = MutableStateFlow(createUiState())
    internal val uiState: StateFlow<CrewPromiseDetailUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<CrewPromiseDetailSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<CrewPromiseDetailSideEffect> = sideEffectChannel.receiveAsFlow()

    private val verificationPager = CursorPager(
        scope = viewModelScope,
        fetch = { cursor ->
            verificationRepository.getPromiseVerifications(promiseId, cursor = cursor, size = VERIFICATION_PAGE_SIZE)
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
    private var deleteJob: Job? = null
    private var isClosed = false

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
        verifiedCount = 12,
        streakDays = 5,
        goalCount = 20,
        ownerNickname = "달리는 판다",
        isMine = promise?.filter == CrewDetailPromiseFilter.MINE,
        info = CrewPromiseDetailInfoUiModel.fake(),
        cheers = CrewCheerType.entries.associateWith { 1 }.toImmutableMap(),
    )

    /** 인증 내역을 첫 페이지부터 다시 불러온다. 실패하면 이전 목록을 둔다. */
    internal fun loadVerifications() {
        verificationPager.refresh()
    }

    /** 인증 내역의 다음 페이지를 이어 붙인다. 마지막 페이지이거나 이미 받는 중이면 무시한다. */
    internal fun loadMoreVerifications() {
        verificationPager.loadMore()
    }

    /** 함께 사라질 기록 수를 받아 온 뒤 삭제 바텀시트를 연다. */
    internal fun openDeleteSheet() {
        if (deleteJob?.isActive == true) return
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
        }
    }

    internal fun dismissDeleteSheet() {
        uiStateFlow.update { it.copy(deletePreview = null) }
    }

    /** 공약을 지우고 화면을 닫는다. 실패하면 시트를 닫고 안내한다. */
    internal fun deletePromise() {
        if (deleteJob?.isActive == true) return
        deleteJob = viewModelScope.launch {
            promiseRepository.deletePromise(promiseId)
                .onSuccess {
                    close(CrewPromiseDetailSideEffect.CloseWithToast(Res.string.crew_promise_detail_delete_completed))
                }
                .onFailure { handleFailure(it, Res.string.crew_promise_detail_delete_failed) }
            dismissDeleteSheet()
        }
    }

    /** 공약이 사라졌거나 참여자가 아니면 화면을 닫고, 그 외에는 [message]나 공통 문구로 안내한다. */
    private suspend fun handleFailure(
        error: Throwable,
        message: StringResource? = null,
    ) {
        when (error) {
            is PromiseException.PromiseNotFound ->
                close(CrewPromiseDetailSideEffect.CloseWithToast(Res.string.crew_promise_error_deleted))
            is PromiseException.NotMember -> close(CrewPromiseDetailSideEffect.CloseAsNotMember)
            else -> sideEffectChannel.send(CrewPromiseDetailSideEffect.ShowToast(message ?: error.toCrewErrorMessage()))
        }
    }

    /** 목록과 시트 요청이 함께 실패해도 화면을 두 번 닫지 않도록 한 번만 보낸다. */
    private suspend fun close(
        sideEffect: CrewPromiseDetailSideEffect,
    ) {
        if (isClosed) return
        isClosed = true
        sideEffectChannel.send(sideEffect)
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

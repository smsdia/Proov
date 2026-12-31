package com.proov.proov.presentation.crew.impl.promise.verification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.promise.model.PromiseException
import com.proov.proov.domain.promise.repository.PromiseRepository
import com.proov.proov.domain.promise.repository.VerificationRepository
import com.proov.proov.presentation.crew.impl.model.toCrewErrorMessage
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseVerifyMethod
import com.proov.proov.presentation.crew.impl.promise.input.model.toUiModel
import com.proov.proov.presentation.crew.impl.promise.verification.model.CrewPromiseVerificationCompleteUiModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.collections.immutable.toImmutableSet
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
import kotlinx.datetime.toLocalDateTime
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_error_network
import proov.presentation.crew.impl.generated.resources.crew_promise_error_deleted
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_error_crew_ended
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_error_failed
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_error_outside_period
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_error_photo_unsupported

/** [promiseId] 공약의 인증 사진과 글을 받아 등록하는 ViewModel. [Factory]로 공약 id를 넘겨 생성한다. */
@AssistedInject
class CrewPromiseVerificationViewModel(
    @Assisted private val promiseId: String,
    private val promiseRepository: PromiseRepository,
    private val verificationRepository: VerificationRepository,
) : ViewModel() {
    private val uiStateFlow = MutableStateFlow(CrewPromiseVerificationUiState())
    internal val uiState: StateFlow<CrewPromiseVerificationUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<CrewPromiseVerificationSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<CrewPromiseVerificationSideEffect> = sideEffectChannel.receiveAsFlow()

    private var promiseJob: Job? = null

    init {
        // 사진을 고르러 다녀올 때마다 입력 칸이 바뀌지 않도록 화면을 열 때 한 번만 불러온다
        loadPromise()
    }

    /**
     * 헤더에 쓸 공약 요약과, 오늘 인증 수와 인증 방식이 담긴 공약 상세를 함께 다시 불러온다.
     * 상세를 받지 못했거나 앱이 아는 인증 방식이 없으면 두 입력 칸을 모두 보여 주고 하나만 채워도 등록하게 둔다.
     * 안내는 한 번만 한다.
     */
    internal fun loadPromise() {
        promiseJob?.cancel()
        promiseJob = viewModelScope.launch {
            val summary = async { promiseRepository.getPromiseSummary(promiseId) }
            val detail = async { promiseRepository.getPromiseDetail(promiseId) }
            val summaryResult = summary.await()
            val detailResult = detail.await()

            uiStateFlow.update { state ->
                val loadedSummary = summaryResult.getOrNull()
                val loadedDetail = detailResult.getOrNull()
                val header = state.promise.copy(
                    promiseName = loadedSummary?.title ?: state.promise.promiseName,
                    crewName = loadedSummary?.crewName ?: state.promise.crewName,
                    dailyGoalCount = loadedDetail?.dailyTargetCount ?: state.promise.dailyGoalCount,
                    todayVerifiedCount = loadedDetail?.todayVerificationCount ?: state.promise.todayVerifiedCount,
                )
                val loadedMethods = loadedDetail?.verificationMethods?.map { it.toUiModel() }?.toImmutableSet()
                when {
                    !loadedMethods.isNullOrEmpty() -> state.copy(
                        promise = header,
                        inputMethods = loadedMethods,
                        requiresAllMethods = true,
                    )
                    // 이미 받은 인증 방식은 다시 받다 실패해도 그대로 둔다
                    state.inputMethods != null -> state.copy(promise = header)
                    else -> state.copy(
                        promise = header,
                        inputMethods = CrewPromiseVerifyMethod.entries.toImmutableSet(),
                        requiresAllMethods = false,
                    )
                }
            }
            (summaryResult.exceptionOrNull() ?: detailResult.exceptionOrNull())?.let {
                sideEffectChannel.send(it.toLoadSideEffect())
            }
        }
    }

    /** 촬영하거나 앨범에서 고른 사진 [uri]를 인증 사진으로 정한다. */
    internal fun changeImage(
        uri: String,
    ) {
        uiStateFlow.update { it.copy(imageUri = uri) }
    }

    /** 앞뒤 공백을 뺀 글을 등록하고 완료 화면으로 넘긴다. 등록할 수 없는 입력이거나 요청 중이면 무시한다. */
    internal fun submit() {
        val state = uiStateFlow.value
        if (!state.isSubmitEnabled) return
        val content = state.text.text.trim().toString().takeIf { state.isTextVisible }?.ifEmpty { null }
        uiStateFlow.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            // TODO: 사진 업로드 API 배포 후 사진을 올리고 photoId를 함께 보낸다
            verificationRepository.registerVerification(promiseId, content)
                .onSuccess { registered ->
                    val verifiedTime = registered.recordedAt.toLocalDateTime(TimeZone.currentSystemDefault()).time
                    uiStateFlow.update {
                        it.copy(
                            isSubmitting = false,
                            completed = CrewPromiseVerificationCompleteUiModel(
                                verificationId = registered.verificationId,
                                verifiedTime = verifiedTime,
                                todayVerifiedCount = registered.todayVerificationCount,
                                dailyGoalCount = registered.dailyTargetCount,
                                previousAchievementRate = registered.previousAchievementRate,
                                achievementRate = registered.achievementRate,
                            ),
                        )
                    }
                }
                .onFailure { error ->
                    uiStateFlow.update { it.copy(isSubmitting = false) }
                    sideEffectChannel.send(error.toSideEffect())
                }
        }
    }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(AppScope::class)
    fun interface Factory : ManualViewModelAssistedFactory {
        fun create(
            @Assisted promiseId: String,
        ): CrewPromiseVerificationViewModel
    }
}

/** 공약을 불러오지 못했을 때. 공약이 사라졌거나 참여자가 아니면 닫고, 그 외에는 화면을 둔 채 안내한다. */
private fun Throwable.toLoadSideEffect(): CrewPromiseVerificationSideEffect = when (this) {
    is PromiseException.NotMember -> CrewPromiseVerificationSideEffect.CloseAsNotMember
    is PromiseException.PromiseNotFound ->
        CrewPromiseVerificationSideEffect.CloseWithToast(Res.string.crew_promise_error_deleted)
    else -> CrewPromiseVerificationSideEffect.ShowToast(toCrewErrorMessage())
}

private fun Throwable.toSideEffect(): CrewPromiseVerificationSideEffect = when (this) {
    is PromiseException.NotMember -> CrewPromiseVerificationSideEffect.CloseAsNotMember
    is PromiseException.PromiseNotFound ->
        CrewPromiseVerificationSideEffect.CloseWithToast(Res.string.crew_promise_error_deleted)
    is PromiseException.OutsidePeriod ->
        CrewPromiseVerificationSideEffect.ShowToast(Res.string.crew_promise_verification_error_outside_period)
    is PromiseException.MethodMismatch ->
        CrewPromiseVerificationSideEffect.ShowToast(Res.string.crew_promise_verification_error_photo_unsupported)
    is PromiseException.CrewEnded ->
        CrewPromiseVerificationSideEffect.ShowToast(Res.string.crew_promise_verification_error_crew_ended)
    is ProovException.NetworkUnavailable -> CrewPromiseVerificationSideEffect.ShowToast(Res.string.crew_error_network)
    else -> CrewPromiseVerificationSideEffect.ShowToast(Res.string.crew_promise_verification_error_failed)
}

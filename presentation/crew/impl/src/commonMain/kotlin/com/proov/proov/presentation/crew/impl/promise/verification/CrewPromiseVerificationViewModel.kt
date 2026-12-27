package com.proov.proov.presentation.crew.impl.promise.verification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.promise.model.PromiseException
import com.proov.proov.domain.promise.repository.VerificationRepository
import com.proov.proov.presentation.crew.impl.promise.verification.model.CrewPromiseVerificationCompleteUiModel
import com.proov.proov.presentation.crew.impl.promise.verification.model.CrewPromiseVerificationPromiseUiModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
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
    private val verificationRepository: VerificationRepository,
) : ViewModel() {
    // TODO: 공약 상세 조회 배포 후 promiseId로 인증 대상 공약을 조회해 헤더를 채운다
    private val uiStateFlow = MutableStateFlow(
        CrewPromiseVerificationUiState(promise = CrewPromiseVerificationPromiseUiModel.fake()),
    )
    internal val uiState: StateFlow<CrewPromiseVerificationUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<CrewPromiseVerificationSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<CrewPromiseVerificationSideEffect> = sideEffectChannel.receiveAsFlow()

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
        val content = state.text.text.trim().toString().ifEmpty { null }
        uiStateFlow.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            // TODO: 사진 업로드 API 배포 후 사진을 올리고 photoId를 함께 보낸다
            verificationRepository.registerVerification(promiseId, content)
                .onSuccess { registered ->
                    val verifiedTime = registered.recordedAt.toLocalDateTime(TimeZone.currentSystemDefault()).time
                    uiStateFlow.update {
                        it.copy(
                            isSubmitting = false,
                            // TODO: 공약 상세 조회 배포 후 오늘 인증 수, 하루 목표, 달성률을 상세 응답으로 채운다
                            completed = CrewPromiseVerificationCompleteUiModel.fake(verifiedTime)
                                .copy(verificationId = registered.verificationId),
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

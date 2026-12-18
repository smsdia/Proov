package com.proov.proov.presentation.crew.impl.promise.verification.detail

import androidx.lifecycle.ViewModel
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.promise.verification.model.CrewPromiseVerificationDetailUiModel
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

/** [verificationId]에 해당하는 인증의 상세 내용과 응원 보내기를 관리하는 ViewModel. [Factory]로 인증 id를 넘겨 생성한다. */
@AssistedInject
class CrewPromiseVerificationDetailViewModel(@Assisted private val verificationId: String) : ViewModel() {
    // TODO: 서버 연동 시 verificationId로 인증 상세를 조회해 초기값을 만든다
    private val uiStateFlow = MutableStateFlow(
        CrewPromiseVerificationDetailUiState(detail = CrewPromiseVerificationDetailUiModel.fake()),
    )
    internal val uiState: StateFlow<CrewPromiseVerificationDetailUiState> = uiStateFlow.asStateFlow()

    /** 고른 응원 없이 응원 바텀시트를 연다. 내 인증이거나 이미 응원을 보냈으면 열지 않는다. */
    internal fun openCheerBottomSheet() {
        val detail = uiStateFlow.value.detail
        if (detail.isMe || detail.isCheerSent) return
        uiStateFlow.update { it.copy(isCheerBottomSheetVisible = true, selectedCheerType = null) }
    }

    internal fun selectCheer(
        cheerType: CrewCheerType,
    ) {
        uiStateFlow.update { it.copy(selectedCheerType = cheerType) }
    }

    internal fun dismissCheerBottomSheet() {
        uiStateFlow.update { it.copy(isCheerBottomSheetVisible = false, selectedCheerType = null) }
    }

    /** 바텀시트에서 고른 응원을 보내고, 받은 응원에 더한 뒤 보낸 상태로 바꾸고 바텀시트를 닫는다. 고른 응원이 없으면 무시한다. */
    internal fun sendCheer() {
        val cheerType = uiStateFlow.value.selectedCheerType ?: return
        // TODO: 서버 연동 시 응원 보내기 API(인증 id, 응원 종류)를 호출하고 실패를 처리
        uiStateFlow.update { state ->
            val cheers = state.detail.cheers.toMutableMap()
            cheers[cheerType] = (cheers[cheerType] ?: 0) + 1
            state.copy(
                detail = state.detail.copy(cheers = cheers.toImmutableMap(), isCheerSent = true),
                isCheerBottomSheetVisible = false,
                selectedCheerType = null,
            )
        }
    }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(AppScope::class)
    fun interface Factory : ManualViewModelAssistedFactory {
        fun create(
            @Assisted verificationId: String,
        ): CrewPromiseVerificationDetailViewModel
    }
}

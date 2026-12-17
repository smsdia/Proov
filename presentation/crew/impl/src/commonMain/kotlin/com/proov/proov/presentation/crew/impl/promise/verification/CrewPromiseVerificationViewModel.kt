package com.proov.proov.presentation.crew.impl.promise.verification

import androidx.lifecycle.ViewModel
import com.proov.proov.presentation.crew.impl.promise.verification.model.CrewPromiseVerificationCompleteUiModel
import com.proov.proov.presentation.crew.impl.promise.verification.model.CrewPromiseVerificationPromiseUiModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalTime

/** 공약 인증 화면의 인증 사진과 글을 관리하는 ViewModel. */
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class CrewPromiseVerificationViewModel : ViewModel() {
    // TODO: 서버 연동 시 공약 id로 인증 대상 공약을 조회해 초기값을 만든다
    private val uiStateFlow = MutableStateFlow(
        CrewPromiseVerificationUiState(promise = CrewPromiseVerificationPromiseUiModel.fake()),
    )
    internal val uiState: StateFlow<CrewPromiseVerificationUiState> = uiStateFlow.asStateFlow()

    /** 촬영하거나 앨범에서 고른 사진 [uri]를 인증 사진으로 정한다. */
    internal fun changeImage(
        uri: String,
    ) {
        uiStateFlow.update { it.copy(imageUri = uri) }
    }

    /** 인증 사진과 글을 [verifiedTime]에 등록하고 완료 화면으로 넘긴다. 사진이나 글이 비어 있으면 등록하지 않는다. */
    internal fun submit(
        verifiedTime: LocalTime,
    ) {
        if (!uiStateFlow.value.isSubmitEnabled) return
        // TODO: 서버 연동 시 인증 사진 업로드와 인증 등록 요청을 보내고 응답으로 완료 결과를 만든다
        uiStateFlow.update { it.copy(completed = CrewPromiseVerificationCompleteUiModel.fake(verifiedTime)) }
    }
}

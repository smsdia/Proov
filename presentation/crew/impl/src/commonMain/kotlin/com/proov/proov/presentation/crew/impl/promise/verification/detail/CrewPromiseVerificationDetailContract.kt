package com.proov.proov.presentation.crew.impl.promise.verification.detail

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.promise.verification.model.CrewPromiseVerificationDetailUiModel

/**
 * 인증 상세 화면이 그리는 값.
 *
 * @property isCheerBottomSheetVisible 응원 바텀시트를 띄울지 여부.
 * @property selectedCheerType 응원 바텀시트에서 고른 응원. 아직 고르지 않았으면 `null`.
 */
@Immutable
internal data class CrewPromiseVerificationDetailUiState(
    val detail: CrewPromiseVerificationDetailUiModel = CrewPromiseVerificationDetailUiModel(),
    val isCheerBottomSheetVisible: Boolean = false,
    val selectedCheerType: CrewCheerType? = null,
)

/** 인증 상세 화면에서 Route로 올라가는 사용자 입력. */
internal sealed interface CrewPromiseVerificationDetailAction {
    data object BackClick : CrewPromiseVerificationDetailAction

    /** 받은 응원 카드의 친구에게 응원 보내기 버튼을 눌렀을 때. */
    data object CheerClick : CrewPromiseVerificationDetailAction

    /** 응원 바텀시트에서 [cheerType]을 골랐을 때. */
    data class CheerSelect(val cheerType: CrewCheerType) : CrewPromiseVerificationDetailAction

    data object CheerBottomSheetDismiss : CrewPromiseVerificationDetailAction

    data object CheerSendClick : CrewPromiseVerificationDetailAction
}

package com.proov.proov.presentation.crew.impl.promise.verification

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import com.proov.proov.presentation.crew.impl.promise.verification.model.CrewPromiseVerificationCompleteUiModel
import com.proov.proov.presentation.crew.impl.promise.verification.model.CrewPromiseVerificationImageSource
import com.proov.proov.presentation.crew.impl.promise.verification.model.CrewPromiseVerificationPromiseUiModel

/**
 * 공약 인증 화면이 그리는 값.
 *
 * @property imageUri 촬영하거나 앨범에서 고른 인증 사진. 아직 고르지 않았으면 `null`이다.
 * @property text 글로 남길 인증 내용.
 * @property completed 인증 등록이 끝났을 때의 결과. 채워지면 완료 화면을 그린다.
 */
@Stable
internal data class CrewPromiseVerificationUiState(
    val promise: CrewPromiseVerificationPromiseUiModel = CrewPromiseVerificationPromiseUiModel(),
    val imageUri: String? = null,
    val text: TextFieldState = TextFieldState(),
    val completed: CrewPromiseVerificationCompleteUiModel? = null,
) {
    /** 인증 사진과 글이 모두 채워졌을 때만 등록 버튼을 켠다. 공백만 있는 글은 빈 글로 본다. */
    val isSubmitEnabled: Boolean
        get() = imageUri != null && text.text.isNotBlank()
}

/** 공약 인증 화면에서 Route로 올라가는 사용자 입력. */
internal sealed interface CrewPromiseVerificationAction {
    data object BackClick : CrewPromiseVerificationAction

    /** 사진 선택 바텀시트에서 [source]를 골랐을 때. */
    data class ImageSourceSelect(val source: CrewPromiseVerificationImageSource) : CrewPromiseVerificationAction

    data object PermissionDialogDismiss : CrewPromiseVerificationAction

    data object PermissionSettingsClick : CrewPromiseVerificationAction

    data object SubmitClick : CrewPromiseVerificationAction
}

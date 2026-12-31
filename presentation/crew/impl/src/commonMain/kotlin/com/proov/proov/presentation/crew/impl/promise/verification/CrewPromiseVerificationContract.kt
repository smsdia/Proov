package com.proov.proov.presentation.crew.impl.promise.verification

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import com.proov.proov.core.common.util.TextLengthError
import com.proov.proov.core.common.util.TextLengthRule
import com.proov.proov.core.common.util.codePointLength
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseVerifyMethod
import com.proov.proov.presentation.crew.impl.promise.verification.model.CrewPromiseVerificationCompleteUiModel
import com.proov.proov.presentation.crew.impl.promise.verification.model.CrewPromiseVerificationImageSource
import com.proov.proov.presentation.crew.impl.promise.verification.model.CrewPromiseVerificationPromiseUiModel
import kotlinx.collections.immutable.ImmutableSet
import org.jetbrains.compose.resources.StringResource

/** 글 인증 길이 규칙. 서버와 같이 앞뒤 공백을 뺀 뒤 코드 포인트로 세어 15~300자다. */
internal val VerificationTextRule = TextLengthRule(
    min = 15,
    max = 300,
    normalize = { it.trim() },
    count = { it.codePointLength() },
)

/**
 * 공약 인증 화면이 그리는 값.
 *
 * @property inputMethods 화면에 보여 줄 입력 칸. 공약 상세를 받기 전이면 `null`이라 입력 칸을 그리지 않는다.
 * @property requiresAllMethods [inputMethods]를 모두 채워야 등록할 수 있는지 여부. 공약 상세로 인증 방식을 알았을 때 `true`이고,
 * 받지 못해 두 칸을 모두 보여 줄 때는 `false`라 하나만 채워도 된다.
 * @property imageUri 촬영하거나 앨범에서 고른 인증 사진. 아직 고르지 않았으면 `null`이다.
 * @property text 글로 남길 인증 내용.
 * @property isSubmitting 인증 등록 요청 중인지 여부. 요청 중에는 등록 버튼을 끈다.
 * @property completed 인증 등록이 끝났을 때의 결과. 채워지면 완료 화면을 그린다.
 */
@Stable
internal data class CrewPromiseVerificationUiState(
    val promise: CrewPromiseVerificationPromiseUiModel = CrewPromiseVerificationPromiseUiModel(),
    val inputMethods: ImmutableSet<CrewPromiseVerifyMethod>? = null,
    val requiresAllMethods: Boolean = false,
    val imageUri: String? = null,
    val text: TextFieldState = TextFieldState(),
    val isSubmitting: Boolean = false,
    val completed: CrewPromiseVerificationCompleteUiModel? = null,
) {
    /** 앞뒤 공백을 뺀 글을 코드 포인트로 센 길이. 이모지 하나를 한 글자로 센다. */
    val textLength: Int
        get() = VerificationTextRule.length(text.text)

    val isPhotoVisible: Boolean
        get() = inputMethods?.contains(CrewPromiseVerifyMethod.PHOTO) == true

    val isTextVisible: Boolean
        get() = inputMethods?.contains(CrewPromiseVerifyMethod.TEXT) == true

    /** 글 길이 오류. 글을 쓰지 않았으면 아직 입력 전이라 오류로 보지 않는다. */
    val textError: TextLengthError?
        get() = VerificationTextRule.validate(text.text, allowEmpty = true)

    /**
     * 보이는 칸을 채웠을 때 등록 버튼을 켠다. 글을 쓰기 시작했으면 글 길이를 지켜야 한다.
     * [requiresAllMethods]이면 보이는 칸을 모두, 아니면 하나라도 채워야 한다.
     */
    val isSubmitEnabled: Boolean
        get() {
            if (isSubmitting || inputMethods.isNullOrEmpty()) return false
            if (isTextVisible && textError != null) return false
            val hasPhoto = isPhotoVisible && imageUri != null
            val hasText = isTextVisible && textLength > 0
            return if (requiresAllMethods) {
                (!isPhotoVisible || hasPhoto) && (!isTextVisible || hasText)
            } else {
                hasPhoto || hasText
            }
        }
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

/** 공약 인증 화면에 한 번만 전달하는 이벤트. */
internal sealed interface CrewPromiseVerificationSideEffect {
    data class ShowToast(val message: StringResource) : CrewPromiseVerificationSideEffect

    /** 더 이상 모임 참여자가 아니어서 안내 스낵바를 띄우고 화면을 닫는다. */
    data object CloseAsNotMember : CrewPromiseVerificationSideEffect

    /** 공약이 삭제돼 [message]를 토스트로 띄우고 화면을 닫는다. */
    data class CloseWithToast(val message: StringResource) : CrewPromiseVerificationSideEffect
}

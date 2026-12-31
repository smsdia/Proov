package com.proov.proov.presentation.mypage.impl.profile

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import com.proov.proov.core.common.util.NameLengthRule
import com.proov.proov.core.common.util.TextLengthError
import com.proov.proov.core.common.util.normalizeName
import com.proov.proov.presentation.mypage.impl.profile.model.MyPageNicknameError
import com.proov.proov.presentation.mypage.impl.profile.model.MyPageProfileImageSource
import org.jetbrains.compose.resources.StringResource

/**
 * 프로필 수정 화면이 그리는 값.
 *
 * @property profileImage 프로필 사진. 서버의 url이거나 방금 고른 사진의 uri이고, 기본 마스코트를 쓰면 `null`이다.
 * @property savedNickname 화면을 열 때의 내 닉네임. 이 닉네임은 중복 검사 없이 그대로 저장할 수 있다.
 * @property duplicatedNickname 서버에서 중복으로 판정된 닉네임. 입력값이 달라지면 오류가 자동으로 해제된다.
 * @property isLoaded 내 닉네임을 받아 입력을 채웠는지 여부. 받기 전에는 오류를 띄우지 않고 저장하지 않는다.
 * @property isSaving 저장을 요청 중인지 여부. 요청 중에는 로딩 오버레이를 띄운다.
 */
@Stable
internal data class MyPageProfileEditUiState(
    val nickname: TextFieldState = TextFieldState(),
    val profileImage: String? = null,
    val savedNickname: String = "",
    val duplicatedNickname: String? = null,
    val isLoaded: Boolean = false,
    val isSaving: Boolean = false,
) {
    val normalizedNickname: String
        get() = normalizeName(nickname.text)

    /** 닉네임 오류. 내 닉네임을 받기 전에는 빈 입력을 오류로 보지 않는다. */
    val nicknameError: MyPageNicknameError?
        get() = if (!isLoaded && nickname.text.isEmpty()) {
            null
        } else {
            when (NameLengthRule.validate(normalizedNickname)) {
                TextLengthError.TOO_SHORT -> MyPageNicknameError.TOO_SHORT
                TextLengthError.TOO_LONG -> MyPageNicknameError.TOO_LONG
                null -> if (normalizedNickname == duplicatedNickname) MyPageNicknameError.DUPLICATED else null
            }
        }
}

/** 프로필 수정 화면에서 Route로 올라가는 사용자 입력. */
internal sealed interface MyPageProfileEditAction {
    data object BackClick : MyPageProfileEditAction

    data object SaveClick : MyPageProfileEditAction

    /** 사진 변경 바텀시트에서 [source]를 골랐을 때. */
    data class ImageSourceSelect(val source: MyPageProfileImageSource) : MyPageProfileEditAction

    data object PermissionDialogDismiss : MyPageProfileEditAction

    data object PermissionSettingsClick : MyPageProfileEditAction
}

/** 프로필 수정 화면에 한 번만 전달하는 이벤트. */
internal sealed interface MyPageProfileEditSideEffect {
    /** 저장이 끝났을 때. 완료 토스트를 띄우고 마이페이지로 돌아간다. */
    data object ProfileSaved : MyPageProfileEditSideEffect

    /** [message]를 토스트로 띄운다. 화면과 입력은 그대로 둔다. */
    data class ShowToast(val message: StringResource) : MyPageProfileEditSideEffect

    /** 내 닉네임을 불러오지 못해 [message]를 토스트로 띄우고 화면을 닫는다. */
    data class CloseWithToast(val message: StringResource) : MyPageProfileEditSideEffect
}

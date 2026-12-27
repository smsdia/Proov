package com.proov.proov.presentation.mypage.impl.withdraw

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import com.proov.proov.core.common.util.TextLengthError
import com.proov.proov.core.common.util.TextLengthRule
import com.proov.proov.presentation.mypage.impl.withdraw.model.MyPageWithdrawReason

/** 기타 사유 길이 규칙. 공백과 특수문자도 그대로 세어 15~300자다. 입력은 막지 않고 벗어나면 오류를 보여 준다. */
internal val OtherReasonRule = TextLengthRule(min = 15, max = 300)

/**
 * 탈퇴 화면이 그리는 값.
 *
 * @property selectedReason 고른 탈퇴 사유. 아직 고르지 않았으면 `null`이다.
 * @property otherReason [MyPageWithdrawReason.OTHER]를 골랐을 때 직접 적는 사유. 공백과 특수문자도 글자 수에 포함한다.
 * @property isNoticeChecked 안내 내용을 모두 확인했다는 체크 여부.
 */
@Stable
internal data class MyPageWithdrawUiState(
    val selectedReason: MyPageWithdrawReason? = null,
    val otherReason: TextFieldState = TextFieldState(),
    val isNoticeChecked: Boolean = false,
) {
    /** 기타 사유 길이 오류. 비어 있을 때는 오류로 보이지 않는다. */
    val otherReasonError: TextLengthError?
        get() = OtherReasonRule.validate(otherReason.text, allowEmpty = true)

    /** 사유를 고르고(기타면 [OtherReasonRule]에 맞게 적고) 안내를 확인했을 때만 탈퇴 버튼을 켠다. */
    val isWithdrawEnabled: Boolean
        get() = when (selectedReason) {
            null -> false
            MyPageWithdrawReason.OTHER -> OtherReasonRule.validate(otherReason.text) == null
            else -> true
        } &&
            isNoticeChecked
}

/** 탈퇴 화면에서 Route로 올라가는 사용자 입력. */
internal sealed interface MyPageWithdrawAction {
    data object BackClick : MyPageWithdrawAction

    /** 사유 카드에서 [reason]을 골랐을 때. */
    data class ReasonSelect(val reason: MyPageWithdrawReason) : MyPageWithdrawAction

    data object NoticeCheckToggle : MyPageWithdrawAction

    data object WithdrawClick : MyPageWithdrawAction
}

/** 탈퇴 화면에 한 번만 전달하는 이벤트. */
internal sealed interface MyPageWithdrawSideEffect {
    /** 탈퇴가 끝났을 때. 완료 토스트를 띄우고 로그인 화면으로 돌아간다. */
    data object Withdrawn : MyPageWithdrawSideEffect
}

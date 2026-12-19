package com.proov.proov.presentation.mypage.impl.withdraw

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import com.proov.proov.presentation.mypage.impl.withdraw.model.MyPageWithdrawReason

/** 기타 사유의 최소 글자 수. */
internal const val OTHER_REASON_MIN_LENGTH = 15

/** 기타 사유의 최대 글자 수. 입력창이 이 길이에서 입력을 막는다. */
internal const val OTHER_REASON_MAX_LENGTH = 300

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
    /** 기타 사유를 적기 시작했지만 [OTHER_REASON_MIN_LENGTH]자가 안 될 때 `true`. 비어 있을 때는 오류로 보이지 않는다. */
    val isOtherReasonTooShort: Boolean
        get() = otherReason.text.length in 1 until OTHER_REASON_MIN_LENGTH

    /** 사유를 고르고(기타면 [OTHER_REASON_MIN_LENGTH]자 이상 적고) 안내를 확인했을 때만 탈퇴 버튼을 켠다. */
    val isWithdrawEnabled: Boolean
        get() = when (selectedReason) {
            null -> false
            MyPageWithdrawReason.OTHER -> otherReason.text.length >= OTHER_REASON_MIN_LENGTH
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

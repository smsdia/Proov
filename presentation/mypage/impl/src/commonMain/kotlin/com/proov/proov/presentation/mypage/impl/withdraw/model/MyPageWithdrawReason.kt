package com.proov.proov.presentation.mypage.impl.withdraw.model

import org.jetbrains.compose.resources.StringResource
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_withdraw_reason_frequent_error
import proov.presentation.mypage.impl.generated.resources.mypage_withdraw_reason_not_using
import proov.presentation.mypage.impl.generated.resources.mypage_withdraw_reason_other
import proov.presentation.mypage.impl.generated.resources.mypage_withdraw_reason_verification_burden

/** 탈퇴 사유 카드의 항목. 선언 순서가 화면 노출 순서이고, [OTHER]를 고르면 사유를 직접 입력한다. */
// TODO: 서버 스펙이 나오면 탈퇴 사유 코드와 매핑
internal enum class MyPageWithdrawReason(val label: StringResource) {
    NOT_USING(Res.string.mypage_withdraw_reason_not_using),
    VERIFICATION_BURDEN(Res.string.mypage_withdraw_reason_verification_burden),
    FREQUENT_ERROR(Res.string.mypage_withdraw_reason_frequent_error),
    OTHER(Res.string.mypage_withdraw_reason_other),
}

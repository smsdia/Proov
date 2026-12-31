package com.proov.proov.presentation.mypage.impl.withdraw.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.common.extension.bottomBorder
import com.proov.proov.core.common.util.TextLengthError
import com.proov.proov.core.designsystem.component.textfield.ProovTextSelection
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.mypage.impl.withdraw.OtherReasonRule
import com.proov.proov.presentation.mypage.impl.withdraw.model.MyPageWithdrawReason
import org.jetbrains.compose.resources.stringResource
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_withdraw_other_reason_count
import proov.presentation.mypage.impl.generated.resources.mypage_withdraw_other_reason_placeholder
import proov.presentation.mypage.impl.generated.resources.mypage_withdraw_other_reason_too_long_error
import proov.presentation.mypage.impl.generated.resources.mypage_withdraw_other_reason_too_short_error

private val TextFieldShape = RoundedCornerShape(12.dp)

/**
 * 기타 사유 입력창의 최소 높이. 화면은 이 값을 키보드 위로 함께 올릴 여백으로도 쓴다.
 * 여러 줄 입력은 커서가 있는 줄만 보이게 스크롤하는데, 첫 줄 아래로 남은 칸과 글자 수 줄의 높이가 이 값과 거의 같다.
 */
internal val OtherReasonFieldMinHeight = 100.dp

/**
 * 탈퇴 사유 카드. [MyPageWithdrawReason] 선언 순서대로 라디오 항목을 보여 주고, 기타를 고르면 그 아래에 입력창을 연다.
 *
 * @param selectedReason 고른 사유. 아직 고르지 않았으면 `null`.
 * @param otherReason 기타 사유 입력 상태.
 * @param otherReasonError 기타 사유 길이 오류. 없으면 `null`.
 */
@Composable
internal fun MyPageWithdrawReasonCard(
    selectedReason: MyPageWithdrawReason?,
    otherReason: TextFieldState,
    otherReasonError: TextLengthError?,
    onReasonSelect: (MyPageWithdrawReason) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = Proov.colors.neutral.n0,
                shape = RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .selectableGroup(),
    ) {
        MyPageWithdrawReason.entries.forEach { reason ->
            MyPageWithdrawReasonItem(
                reason = reason,
                isSelected = reason == selectedReason,
                onClick = { onReasonSelect(reason) },
                showDivider = reason != MyPageWithdrawReason.entries.last(),
            )
        }

        if (selectedReason == MyPageWithdrawReason.OTHER) {
            MyPageWithdrawOtherReasonField(
                state = otherReason,
                error = otherReasonError,
                modifier = Modifier
                    .padding(bottom = 16.dp),
            )
        }
    }
}

/**
 * 사유 카드의 한 줄. 줄 전체를 누르면 [reason]을 고른다.
 *
 * @param showDivider 아래에 구분선을 그릴지 여부. 마지막 줄에서만 끈다.
 */
@Composable
private fun MyPageWithdrawReasonItem(
    reason: MyPageWithdrawReason,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
) {
    val circleBorderColor = if (isSelected) Proov.colors.primary.green300 else Proov.colors.neutral.n300
    val circleBackgroundColor = if (isSelected) Proov.colors.primary.green400 else Proov.colors.neutral.n0

    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectable(
                selected = isSelected,
                onClick = onClick,
                role = Role.RadioButton,
            )
            .then(if (showDivider) Modifier.bottomBorder(color = Proov.colors.neutral.n200) else Modifier)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Spacer(
            modifier = Modifier
                .size(12.dp)
                .background(
                    color = circleBackgroundColor,
                    shape = CircleShape,
                )
                .border(
                    width = 1.dp,
                    color = circleBorderColor,
                    shape = CircleShape,
                ),
        )

        Text(
            text = stringResource(reason.label),
            style = Proov.typography.label.l14,
            color = Proov.colors.neutral.n900,
        )
    }
}

/** 기타 사유 입력창. 입력이 늘면 칸도 함께 늘고, 길이가 어긋나면 [error]를 빨간색으로 보여 준다. */
@Composable
private fun MyPageWithdrawOtherReasonField(
    state: TextFieldState,
    error: TextLengthError?,
    modifier: Modifier = Modifier,
) {
    val isError = error != null
    val accentColor = if (isError) Proov.colors.system.danger800 else Proov.colors.neutral.n300
    val cursorColor = if (isError) Proov.colors.system.danger800 else Proov.colors.primary.green400

    Column(
        modifier = modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ProovTextSelection(color = cursorColor) {
            BasicTextField(
                state = state,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = OtherReasonFieldMinHeight)
                    .background(
                        color = Proov.colors.neutral.n0,
                        shape = TextFieldShape,
                    )
                    .border(
                        width = 1.dp,
                        color = if (isError) Proov.colors.system.danger800 else Proov.colors.neutral.n150,
                        shape = TextFieldShape,
                    )
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                lineLimits = TextFieldLineLimits.MultiLine(),
                textStyle = Proov.typography.body.b14.copy(color = Proov.colors.neutral.n900),
                cursorBrush = SolidColor(cursorColor),
                decorator = { innerTextField ->
                    Box {
                        if (state.text.isEmpty()) {
                            Text(
                                text = stringResource(Res.string.mypage_withdraw_other_reason_placeholder),
                                style = Proov.typography.body.b14,
                                color = Proov.colors.neutral.n400,
                            )
                        }

                        innerTextField()
                    }
                },
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            if (error != null) {
                Text(
                    text = when (error) {
                        TextLengthError.TOO_SHORT -> stringResource(
                            Res.string.mypage_withdraw_other_reason_too_short_error,
                            OtherReasonRule.min,
                        )
                        TextLengthError.TOO_LONG -> stringResource(
                            Res.string.mypage_withdraw_other_reason_too_long_error,
                            OtherReasonRule.max,
                        )
                    },
                    style = Proov.typography.caption.c12,
                    color = Proov.colors.system.danger800,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            Text(
                text = stringResource(
                    Res.string.mypage_withdraw_other_reason_count,
                    state.text.length,
                    OtherReasonRule.max,
                ),
                style = Proov.typography.caption.c12,
                color = accentColor,
                maxLines = 1,
            )
        }
    }
}

@Preview
@Composable
private fun MyPageWithdrawReasonCardPreview() {
    ProovTheme {
        MyPageWithdrawReasonCard(
            selectedReason = MyPageWithdrawReason.OTHER,
            otherReason = TextFieldState("앱을 잘 안 쓰게 됐어요"),
            otherReasonError = null,
            onReasonSelect = {},
            modifier = Modifier
                .background(Proov.colors.neutral.n50)
                .padding(20.dp),
        )
    }
}

@Preview
@Composable
private fun MyPageWithdrawReasonCardErrorPreview() {
    ProovTheme {
        MyPageWithdrawReasonCard(
            selectedReason = MyPageWithdrawReason.OTHER,
            otherReason = TextFieldState("짧아요"),
            otherReasonError = TextLengthError.TOO_SHORT,
            onReasonSelect = {},
            modifier = Modifier
                .background(Proov.colors.neutral.n50)
                .padding(20.dp),
        )
    }
}

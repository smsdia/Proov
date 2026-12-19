package com.proov.proov.presentation.mypage.impl.withdraw.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.checkbox.ProovCheckbox
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_withdraw_notice_check

private val CheckboxSize = 20.dp
private val CheckboxShape = RoundedCornerShape(4.dp)

/** 안내 내용을 확인했다는 체크 줄. 줄 전체를 누르면 [onToggle]을 호출한다. */
@Composable
internal fun MyPageWithdrawNoticeCheck(
    isChecked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(
                value = isChecked,
                onValueChange = { onToggle() },
                role = Role.Checkbox
            ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProovCheckbox(
            modifier = Modifier.size(CheckboxSize),
            shape = CheckboxShape,
            contentPadding = 2.dp,
            checked = isChecked,
        )

        Text(
            text = stringResource(Res.string.mypage_withdraw_notice_check),
            style = Proov.typography.label.l14,
            color = Proov.colors.neutral.n900,
        )
    }
}

@Preview
@Composable
private fun MyPageWithdrawNoticeCheckPreview() {
    ProovTheme {
        MyPageWithdrawNoticeCheck(
            isChecked = true,
            onToggle = {},
        )
    }
}

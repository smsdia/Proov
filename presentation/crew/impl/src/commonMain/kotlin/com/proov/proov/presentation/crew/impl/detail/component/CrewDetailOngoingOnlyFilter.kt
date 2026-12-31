package com.proov.proov.presentation.crew.impl.detail.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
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
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_ongoing_only

private val CheckboxSize = 20.dp
private val CheckboxShape = RoundedCornerShape(5.dp)

/** 공약 탭 아래의 "진행 중인 공약만" 체크박스. 켜면 두 탭 모두에서 종료된 공약을 숨긴다. */
@Composable
internal fun CrewDetailOngoingOnlyFilter(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.toggleable(value = checked, onValueChange = onCheckedChange, role = Role.Checkbox),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProovCheckbox(
            modifier = Modifier.size(CheckboxSize),
            shape = CheckboxShape,
            contentPadding = 2.dp,
            checked = checked,
        )

        Text(
            text = stringResource(Res.string.crew_detail_ongoing_only),
            style = Proov.typography.caption.c12,
            color = Proov.colors.neutral.n900,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewDetailOngoingOnlyFilterPreview() {
    ProovTheme {
        CrewDetailOngoingOnlyFilter(checked = false, onCheckedChange = {})
    }
}

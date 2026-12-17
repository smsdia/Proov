package com.proov.proov.presentation.crew.impl.detail.member.component

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.common.extension.noRippleClickable
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_user_plus
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_member_title
import proov.core.designsystem.generated.resources.Res as DesignRes

@Composable
internal fun CrewMemberTopbar(
    onClickBack: () -> Unit,
    onClickInvite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovTopbar(
        topBarTitle = stringResource(Res.string.crew_member_title),
        onClickBack = onClickBack,
        modifier = modifier,
        content = {
            Icon(
                imageVector = vectorResource(DesignRes.drawable.ic_user_plus),
                contentDescription = null,
                modifier = Modifier
                    .noRippleClickable(onClick = onClickInvite)
            )
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun CrewMemberTopbarPreview() {
    ProovTheme {
        CrewMemberTopbar(
            onClickBack = {},
            onClickInvite = {}
        )
    }
}

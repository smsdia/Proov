package com.proov.proov.presentation.crew.impl.detail.member.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.detail.component.CrewDetailEmptyContent
import org.jetbrains.compose.resources.stringResource
import proov.core.designsystem.generated.resources.ic_user_outline
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_member_empty_action
import proov.presentation.crew.impl.generated.resources.crew_member_empty_description
import proov.presentation.crew.impl.generated.resources.crew_member_empty_title
import proov.core.designsystem.generated.resources.Res as CoreRes

/** 모임장 외에 함께하는 멤버가 없을 때 보여 주는 안내. 친구 초대로 이어진다. */
@Composable
internal fun CrewMemberEmpty(
    onClickInvite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CrewDetailEmptyContent(
        icon = CoreRes.drawable.ic_user_outline,
        title = stringResource(Res.string.crew_member_empty_title),
        description = stringResource(Res.string.crew_member_empty_description),
        actionText = stringResource(Res.string.crew_member_empty_action),
        onClickAction = onClickInvite,
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun CrewMemberEmptyPreview() {
    ProovTheme {
        CrewMemberEmpty(onClickInvite = {})
    }
}

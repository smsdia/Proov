package com.proov.proov.presentation.crew.impl.detail.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.component.CrewEmpty
import org.jetbrains.compose.resources.stringResource
import proov.core.designsystem.generated.resources.ic_user_outline
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_empty_action
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_empty_description
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_empty_title
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_friend_empty_action
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_friend_empty_description
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_friend_empty_title
import proov.core.designsystem.generated.resources.Res as DesignRes

/** 내 공약이 없을 때 보여 주는 안내. 공약 만들기로 이어진다. */
@Composable
internal fun CrewDetailPromiseEmpty(
    onClickCrewPromiseCreate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CrewEmpty(
        title = stringResource(Res.string.crew_detail_promise_empty_title),
        description = stringResource(Res.string.crew_detail_promise_empty_description),
        actionText = stringResource(Res.string.crew_detail_promise_empty_action),
        onClickAction = onClickCrewPromiseCreate,
        modifier = modifier,
    )
}

/** 함께하는 친구가 없을 때 보여 주는 안내. 친구 초대로 이어진다. */
@Composable
internal fun CrewDetailPromiseFriendEmpty(
    onClickCrewPromiseFriendInvite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CrewEmpty(
        icon = DesignRes.drawable.ic_user_outline,
        title = stringResource(Res.string.crew_detail_promise_friend_empty_title),
        description = stringResource(Res.string.crew_detail_promise_friend_empty_description),
        actionText = stringResource(Res.string.crew_detail_promise_friend_empty_action),
        onClickAction = onClickCrewPromiseFriendInvite,
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun CrewDetailPromiseEmptyPreview() {
    ProovTheme {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            CrewDetailPromiseEmpty(onClickCrewPromiseCreate = {})
            CrewDetailPromiseFriendEmpty(onClickCrewPromiseFriendInvite = {})
        }
    }
}

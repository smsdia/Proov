package com.proov.proov.presentation.crew.impl.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_user_outline
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_empty_action
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_empty_description
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_empty_title
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_friend_empty_action
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_friend_empty_description
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_friend_empty_title
import proov.presentation.crew.impl.generated.resources.ic_empty
import proov.core.designsystem.generated.resources.Res as DesignRes

private val IconSize = 44.dp
private val IconShape = RoundedCornerShape(12.dp)

/** 내 공약이 없을 때 보여 주는 안내. 공약 만들기로 이어진다. */
@Composable
internal fun CrewDetailPromiseEmpty(
    onClickCrewPromiseCreate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CrewDetailEmptyContent(
        icon = Res.drawable.ic_empty,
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
    CrewDetailEmptyContent(
        icon = DesignRes.drawable.ic_user_outline,
        title = stringResource(Res.string.crew_detail_promise_friend_empty_title),
        description = stringResource(Res.string.crew_detail_promise_friend_empty_description),
        actionText = stringResource(Res.string.crew_detail_promise_friend_empty_action),
        onClickAction = onClickCrewPromiseFriendInvite,
        modifier = modifier,
    )
}

/** 아이콘, 제목, 설명, 행동 버튼으로 이루어진 빈 상태. 모임 상세와 멤버 관리 화면이 함께 쓴다. */
@Composable
internal fun CrewDetailEmptyContent(
    icon: DrawableResource,
    title: String,
    description: String,
    actionText: String,
    onClickAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(IconSize)
                .background(Proov.colors.neutral.n200, IconShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = vectorResource(icon),
                contentDescription = null,
                tint = Color.Unspecified,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = title,
            style = Proov.typography.title.t18,
            color = Proov.colors.neutral.n900,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = description,
            style = Proov.typography.body.b14,
            color = Proov.colors.neutral.n400,
        )

        Spacer(modifier = Modifier.height(20.dp))

        ProovButton(
            text = actionText,
            onClick = onClickAction,
            size = ProovButtonSize.Large,
        )
    }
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

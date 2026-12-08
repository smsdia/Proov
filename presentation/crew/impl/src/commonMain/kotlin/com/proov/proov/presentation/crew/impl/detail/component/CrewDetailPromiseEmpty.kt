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
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_empty_action
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_empty_description
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_empty_title
import proov.presentation.crew.impl.generated.resources.ic_empty

private val IconSize = 44.dp
private val IconShape = RoundedCornerShape(12.dp)

/** 선택한 필터에 공약이 없을 때 보여 주는 안내. */
@Composable
internal fun CrewDetailPromiseEmpty(
    onClickCrewPromiseCreate: () -> Unit,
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
                imageVector = vectorResource(Res.drawable.ic_empty),
                contentDescription = null,
                tint = Color.Unspecified,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(Res.string.crew_detail_promise_empty_title),
            style = Proov.typography.title.t18,
            color = Proov.colors.neutral.n900,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = stringResource(Res.string.crew_detail_promise_empty_description),
            style = Proov.typography.body.b14,
            color = Proov.colors.neutral.n400,
        )

        Spacer(modifier = Modifier.height(20.dp))

        ProovButton(
            text = stringResource(Res.string.crew_detail_promise_empty_action),
            onClick = onClickCrewPromiseCreate,
            size = ProovButtonSize.Large,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewDetailPromiseEmptyPreview() {
    ProovTheme {
        CrewDetailPromiseEmpty(
            onClickCrewPromiseCreate = {},
        )
    }
}

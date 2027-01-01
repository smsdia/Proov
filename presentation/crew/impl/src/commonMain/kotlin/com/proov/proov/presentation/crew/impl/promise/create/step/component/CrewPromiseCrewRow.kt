package com.proov.proov.presentation.crew.impl.promise.create.step.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.component.CrewInfoItem
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseSelectCrewUiModel
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_input_crew_change

/** 공약 입력 상단에 보여 주는 선택한 모임. [onChangeClick]으로 모임을 다시 고르게 한다. */
@Composable
internal fun CrewPromiseCrewRow(
    crew: CrewPromiseSelectCrewUiModel,
    onChangeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CrewInfoItem(
        imageUrl = crew.imageUrl,
        name = crew.name,
        description = null,
        modifier = modifier
            .background(Proov.colors.neutral.n0, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        trailing = {
            Text(
                text = stringResource(Res.string.crew_promise_input_crew_change),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onChangeClick)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                style = Proov.typography.label.l16,
                color = Proov.colors.neutral.n600,
            )
        },
    )
}

@Preview
@Composable
private fun CrewPromiseCrewRowPreview() {
    ProovTheme {
        CrewPromiseCrewRow(
            crew = CrewPromiseSelectCrewUiModel.fakes().first(),
            onChangeClick = {},
        )
    }
}

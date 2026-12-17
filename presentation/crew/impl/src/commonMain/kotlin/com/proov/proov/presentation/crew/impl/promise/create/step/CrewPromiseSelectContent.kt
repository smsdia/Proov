package com.proov.proov.presentation.crew.impl.promise.create.step

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.component.text.ProovTitleText
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.component.CrewEmpty
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseSelectCrewUiModel
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseSelectUiModel
import com.proov.proov.presentation.crew.impl.promise.create.step.component.CrewPromiseSelectCrewItem
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_plus
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_select_empty_title
import proov.presentation.crew.impl.generated.resources.crew_promise_select_new_crew
import proov.presentation.crew.impl.generated.resources.crew_promise_select_next
import proov.presentation.crew.impl.generated.resources.crew_promise_select_subtitle
import proov.presentation.crew.impl.generated.resources.crew_promise_select_title_badge
import proov.presentation.crew.impl.generated.resources.crew_promise_select_title_line1
import proov.presentation.crew.impl.generated.resources.crew_promise_select_title_suffix
import proov.core.designsystem.generated.resources.Res as DesignRes

private val HorizontalPadding = 20.dp

/** 공약을 걸 모임을 고르는 STEP1 본문. 모임은 하나만 고를 수 있고, 고르면 [onNextClick] 버튼이 켜진다. */
@Composable
internal fun CrewPromiseSelectContent(
    select: CrewPromiseSelectUiModel,
    onCrewClick: (String) -> Unit,
    onNewCrewClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = HorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                CrewPromiseSelectHeader(modifier = Modifier.padding(top = 10.dp, bottom = 16.dp))
            }

            if (select.crews.isEmpty()) {
                item {
                    CrewEmpty(
                        title = stringResource(Res.string.crew_promise_select_empty_title),
                        modifier = Modifier.padding(vertical = 60.dp),
                    )
                }
            } else {
                items(items = select.crews, key = { it.crewId }) { crew ->
                    CrewPromiseSelectCrewItem(
                        crew = crew,
                        isSelected = crew.crewId == select.selectedCrewId,
                        onClick = { onCrewClick(crew.crewId) },
                    )
                }
            }

            item {
                CrewPromiseNewCrewRow(onClick = onNewCrewClick)
            }
        }

        ProovButton(
            text = stringResource(Res.string.crew_promise_select_next),
            onClick = onNextClick,
            modifier = Modifier
                .navigationBarsPadding()
                .fillMaxWidth()
                .padding(horizontal = HorizontalPadding, vertical = 16.dp),
            size = ProovButtonSize.Large,
            enabled = select.isNextEnabled,
        )
    }
}

@Composable
private fun CrewPromiseSelectHeader(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ProovTitleText(
            title = stringResource(Res.string.crew_promise_select_title_line1),
            badgeText = stringResource(Res.string.crew_promise_select_title_badge),
            suffix = stringResource(Res.string.crew_promise_select_title_suffix),
        )

        Text(
            text = stringResource(Res.string.crew_promise_select_subtitle),
            style = Proov.typography.body.b14,
            color = Proov.colors.neutral.n500,
        )
    }
}

@Composable
private fun CrewPromiseNewCrewRow(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = vectorResource(DesignRes.drawable.ic_plus),
            contentDescription = null,
            tint = Proov.colors.neutral.n500,
        )

        Text(
            text = stringResource(Res.string.crew_promise_select_new_crew),
            style = Proov.typography.label.l14,
            color = Proov.colors.neutral.n500,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseSelectContentPreview() {
    ProovTheme {
        CrewPromiseSelectContent(
            select = CrewPromiseSelectUiModel(crews = CrewPromiseSelectCrewUiModel.fakes()),
            onCrewClick = {},
            onNewCrewClick = {},
            onNextClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseSelectContentSelectedPreview() {
    ProovTheme {
        CrewPromiseSelectContent(
            select = CrewPromiseSelectCrewUiModel.fakes().let {
                CrewPromiseSelectUiModel(crews = it, selectedCrewId = it[1].crewId)
            },
            onCrewClick = {},
            onNewCrewClick = {},
            onNextClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseSelectContentEmptyPreview() {
    ProovTheme {
        CrewPromiseSelectContent(
            select = CrewPromiseSelectUiModel(),
            onCrewClick = {},
            onNewCrewClick = {},
            onNextClick = {},
        )
    }
}

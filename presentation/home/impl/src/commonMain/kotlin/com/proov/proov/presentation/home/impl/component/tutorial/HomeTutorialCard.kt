package com.proov.proov.presentation.home.impl.component.tutorial

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialAction
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialStep
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialUiModel
import kotlinx.collections.immutable.ImmutableList

private val CardShape = RoundedCornerShape(12.dp)

@Composable
internal fun HomeTutorialCard(
    tutorials: ImmutableList<HomeTutorialUiModel>,
    onClickAction: (HomeTutorialAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Proov.colors.neutral.n70)
            .border(1.dp, Proov.colors.neutral.n200, CardShape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        tutorials.forEachIndexed { index, tutorial ->
            HomeTutorialItem(
                tutorial = tutorial,
                onClickAction = onClickAction,
                showDivider = index != tutorials.lastIndex,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeTutorialCardPreview() {
    ProovTheme {
        Column(modifier = Modifier.padding(20.dp)) {
            HomeTutorialStep.entries.forEach { current ->
                HomeTutorialCard(
                    tutorials = HomeTutorialUiModel.listFrom(current),
                    onClickAction = {},
                )
            }
        }
    }
}

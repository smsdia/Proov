package com.proov.proov.presentation.home.impl.component.crew

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.common.extension.bottomBorder
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.home.impl.model.crew.HomeCrewUiModel
import org.jetbrains.compose.resources.vectorResource
import proov.presentation.home.impl.generated.resources.Res
import proov.presentation.home.impl.generated.resources.img_state_active
import proov.presentation.home.impl.generated.resources.img_state_default

@Composable
internal fun HomeCrewListItem(
    homeCrewUiModel: HomeCrewUiModel,
    modifier: Modifier = Modifier,
) {
    val stateImage = if (homeCrewUiModel.isCompleted) Res.drawable.img_state_active else Res.drawable.img_state_default

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .bottomBorder(
                color = Proov.colors.neutral.n200
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = homeCrewUiModel.title,
                style = Proov.typography.label.l16,
                color = Proov.colors.neutral.n900,
            )

            Text(
                text = homeCrewUiModel.subtitle,
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n500,
            )
        }

        Image(
            imageVector = vectorResource(stateImage),
            contentDescription = null,
            modifier = Modifier
                .padding(vertical = 14.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeCrewListItemPreview() {
    ProovTheme {
        Column {
            HomeCrewListItem(
                homeCrewUiModel = HomeCrewUiModel(
                    title = "푸루루루부",
                    subtitle = "개발하는 방"
                )
            )

            HomeCrewListItem(
                homeCrewUiModel = HomeCrewUiModel(
                    title = "푸루루루부",
                    subtitle = "개발하는 방",
                    isCompleted = true
                )
            )
        }
    }
}

package com.proov.proov.presentation.crew.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.badge.ProovBadge
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.model.CrewUiModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_mascot_progress
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_average_rate_label
import proov.presentation.crew.impl.generated.resources.crew_average_rate_value
import proov.presentation.crew.impl.generated.resources.crew_completed_badge
import proov.core.designsystem.generated.resources.Res as DesignRes

/** 모임 이름과 정보, 평균 달성률을 보여 주는 모임 카드. */
@Composable
internal fun CrewInProgressItem(
    crew: CrewUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick)
            .background(color = Proov.colors.neutral.n0, shape = shape)
            .border(width = 1.dp, color = Proov.colors.neutral.n200, shape = shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CrewHeader(
            crewName = crew.name,
            crewInfo = crew.info,
            achievementRate = crew.achievementRate,
        )

        CrewMascotProgressbar(
            achievementRate = crew.achievementRate,
            mascot = vectorResource(DesignRes.drawable.img_mascot_progress),
            fillColor = Proov.colors.neutral.n900,
        )
    }
}

@Composable
private fun CrewHeader(
    crewName: String,
    crewInfo: String,
    achievementRate: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = crewName,
                style = Proov.typography.title.t18,
                color = Proov.colors.neutral.n900,
            )

            Text(
                text = crewInfo,
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n500,
            )
        }

        Text(
            text = stringResource(Res.string.crew_average_rate_label),
            style = Proov.typography.caption.c12,
            color = Proov.colors.neutral.n400,
        )

        Spacer(modifier = Modifier.width(10.dp))

        ProovBadge(
            badgeText = stringResource(Res.string.crew_average_rate_value, achievementRate),
            containerColor = Proov.colors.primary.yellow400,
        )
    }
}

@Composable
internal fun CrewCompletedItem(
    crew: CrewUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick)
            .background(color = Proov.colors.neutral.n0, shape = shape)
            .border(width = 1.dp, color = Proov.colors.neutral.n200, shape = shape)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CrewCompletedInfo(
            crewName = crew.name,
            crewInfo = crew.info,
            modifier = Modifier
                .weight(1f)
        )

        Text(
            text = stringResource(Res.string.crew_completed_badge),
            style = Proov.typography.label.l14,
            color = Proov.colors.neutral.n900,
            modifier = Modifier
                .background(
                    color = Proov.colors.neutral.n70,
                    shape = RoundedCornerShape(40.dp)
                )
                .padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun CrewCompletedInfo(
    crewName: String,
    crewInfo: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = crewName,
            style = Proov.typography.title.t18,
            color = Proov.colors.neutral.n900,
        )

        Text(
            text = crewInfo,
            style = Proov.typography.body.b14,
            color = Proov.colors.neutral.n500,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewItemPreview() {
    ProovTheme {
        Column {
            CrewInProgressItem(
                crew = CrewUiModel(
                    crewId = "1",
                    name = "푸루루루부",
                    info = "3/8명 · 매일 인증",
                    achievementRate = 30,
                ),
                onClick = {},
            )

            CrewCompletedItem(
                crew = CrewUiModel(
                    crewId = "1",
                    name = "푸루루루부",
                    info = "3/8명 · 매일 인증",
                    achievementRate = 30,
                ),
                onClick = {},
            )
        }
    }
}

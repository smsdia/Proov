package com.proov.proov.presentation.crew.impl.promise.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.badge.ProovBadge
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.component.CrewMascotProgressbar
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_snail_progress
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_stat_count
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_stat_days
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_stat_goal
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_stat_streak
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_stat_verified
import proov.core.designsystem.generated.resources.Res as DesignRes

@Composable
internal fun CrewPromiseDetailInfoCard(
    crewName: String,
    promiseName: String,
    achievementRate: Int,
    verifiedCount: Int,
    streakDays: Int,
    goalCount: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(
                color = Proov.colors.neutral.n0,
                shape = RoundedCornerShape(12.dp),
            )
            .border(
                width = 1.dp,
                color = Proov.colors.neutral.n200,
                shape = RoundedCornerShape(12.dp),
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        CrewPromiseDetailInfoCardHeader(
            crewName = crewName,
            promiseName = promiseName,
            achievementRate = achievementRate,
        )

        CrewMascotProgressbar(
            achievementRate = achievementRate,
            mascot = vectorResource(DesignRes.drawable.img_snail_progress),
            fillColor = Proov.colors.primary.green400,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CrewPromiseDetailVerificationStatCard(
                label = stringResource(Res.string.crew_promise_detail_stat_verified),
                value = stringResource(Res.string.crew_promise_detail_stat_count, verifiedCount),
                modifier = Modifier.weight(1f),
            )

            CrewPromiseDetailVerificationStatCard(
                label = stringResource(Res.string.crew_promise_detail_stat_streak),
                value = stringResource(Res.string.crew_promise_detail_stat_days, streakDays),
                modifier = Modifier.weight(1f),
            )

            CrewPromiseDetailVerificationStatCard(
                label = stringResource(Res.string.crew_promise_detail_stat_goal),
                value = stringResource(Res.string.crew_promise_detail_stat_count, goalCount),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun CrewPromiseDetailInfoCardHeader(
    crewName: String,
    promiseName: String,
    achievementRate: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = promiseName,
                style = Proov.typography.title.t18,
                color = Proov.colors.neutral.n900,
            )

            Text(
                text = crewName,
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n500,
            )
        }

        ProovBadge(
            badgeText = "$achievementRate%",
        )
    }
}

@Composable
private fun CrewPromiseDetailVerificationStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = Proov.typography.title.t18,
            color = Proov.colors.neutral.n900,
        )

        Text(
            text = label,
            style = Proov.typography.caption.c12,
            color = Proov.colors.neutral.n500,
        )
    }
}

@Preview
@Composable
private fun CrewPromiseDetailInfoCardPreview() {
    ProovTheme {
        CrewPromiseDetailInfoCard(
            crewName = "푸루루루부",
            promiseName = "매일 30분 독서",
            achievementRate = 60,
            verifiedCount = 12,
            streakDays = 5,
            goalCount = 20,
        )
    }
}

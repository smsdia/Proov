package com.proov.proov.presentation.crew.impl.promise.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.badge.ProovBadge
import com.proov.proov.core.designsystem.component.shimmer.proovShimmer
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.component.CrewEndedCard
import com.proov.proov.presentation.crew.impl.component.CrewMascotProgressbar
import com.proov.proov.presentation.crew.impl.model.CrewEndedDate
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseProgressUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseSummaryUiModel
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

private val CardShape = RoundedCornerShape(12.dp)
private val SkeletonShape = RoundedCornerShape(4.dp)

/**
 * 공약 상세 상단 카드. 종료된 공약이면 달성 현황 대신 종료일 카드를 그리고,
 * [summary]나 진행 중인 공약의 달성 현황을 아직 받지 못했으면 값 자리만 스켈레톤으로 그린다.
 */
@Composable
internal fun CrewPromiseDetailInfoCard(
    summary: CrewPromiseSummaryUiModel?,
    modifier: Modifier = Modifier,
) {
    val progress = summary?.progress
    when {
        summary?.endedDate != null -> CrewEndedCard(
            title = summary.promiseName,
            endedDate = summary.endedDate,
            modifier = modifier,
        )

        summary == null || progress == null -> CrewPromiseDetailInfoCardContainer(modifier = modifier) {
            CrewPromiseDetailInfoCardSkeleton()
        }

        else -> CrewPromiseDetailInfoCardContainer(modifier = modifier) {
            CrewPromiseDetailInfoCardHeader(
                crewName = summary.crewName,
                promiseName = summary.promiseName,
                achievementRate = progress.achievementRate,
            )

            CrewMascotProgressbar(
                achievementRate = progress.achievementRate,
                mascot = vectorResource(DesignRes.drawable.img_snail_progress),
                fillColor = Proov.colors.primary.green400,
            )

            CrewPromiseDetailStatRow(
                verified = stringResource(Res.string.crew_promise_detail_stat_count, progress.verifiedCount),
                streak = stringResource(Res.string.crew_promise_detail_stat_days, progress.streakDays),
                goal = stringResource(Res.string.crew_promise_detail_stat_count, progress.goalCount),
            )
        }
    }
}

@Composable
private fun CrewPromiseDetailInfoCardContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .background(color = Proov.colors.neutral.n0, shape = CardShape)
            .border(width = 1.dp, color = Proov.colors.neutral.n200, shape = CardShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
        content = content,
    )
}

/** 요약을 받기 전에 보여 주는 카드 내용. 이름, 달성률, 진행바, 통계 값 자리를 스켈레톤으로 채운다. */
@Composable
private fun CrewPromiseDetailInfoCardSkeleton() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Skeleton(width = 120.dp, height = 20.dp)
            Skeleton(width = 80.dp, height = 16.dp)
        }

        Skeleton(width = 44.dp, height = 24.dp)
    }

    Spacer(modifier = Modifier.height(12.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(SkeletonShape)
            .proovShimmer(),
    )

    Spacer(modifier = Modifier.height(12.dp))

    CrewPromiseDetailStatRow(verified = null, streak = null, goal = null)
}

/** 인증한 횟수, 연속 인증, 목표 인증 세 칸. 값이 `null`이면 그 자리를 스켈레톤으로 그린다. */
@Composable
private fun CrewPromiseDetailStatRow(
    verified: String?,
    streak: String?,
    goal: String?,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CrewPromiseDetailVerificationStatCard(
            label = stringResource(Res.string.crew_promise_detail_stat_verified),
            value = verified,
            modifier = Modifier.weight(1f),
        )

        CrewPromiseDetailVerificationStatCard(
            label = stringResource(Res.string.crew_promise_detail_stat_streak),
            value = streak,
            modifier = Modifier.weight(1f),
        )

        CrewPromiseDetailVerificationStatCard(
            label = stringResource(Res.string.crew_promise_detail_stat_goal),
            value = goal,
            modifier = Modifier.weight(1f),
        )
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
    value: String?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        if (value == null) {
            Skeleton(width = 32.dp, height = 22.dp)
        } else {
            Text(
                text = value,
                style = Proov.typography.title.t18,
                color = Proov.colors.neutral.n900,
            )
        }

        Text(
            text = label,
            style = Proov.typography.caption.c12,
            color = Proov.colors.neutral.n500,
        )
    }
}

@Composable
private fun Skeleton(
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clip(SkeletonShape)
            .proovShimmer(),
    )
}

@Preview
@Composable
private fun CrewPromiseDetailInfoCardPreview() {
    ProovTheme {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CrewPromiseDetailInfoCard(summary = null)

            CrewPromiseDetailInfoCard(
                summary = CrewPromiseSummaryUiModel(
                    crewId = "G1",
                    crewName = "푸루루루부",
                    promiseName = "매일 30분 독서",
                    isMine = true,
                    endedDate = null,
                    progress = CrewPromiseProgressUiModel(
                        achievementRate = 60,
                        verifiedCount = 12,
                        streakDays = 5,
                        goalCount = 20,
                    ),
                    remainingRevisionCount = 3,
                ),
            )

            CrewPromiseDetailInfoCard(
                summary = CrewPromiseSummaryUiModel(
                    crewId = "G1",
                    crewName = "푸루루루부",
                    promiseName = "여름방학 코딩 스터디",
                    isMine = true,
                    endedDate = CrewEndedDate(year = null, month = 8, day = 31),
                    progress = null,
                    remainingRevisionCount = 3,
                ),
            )
        }
    }
}

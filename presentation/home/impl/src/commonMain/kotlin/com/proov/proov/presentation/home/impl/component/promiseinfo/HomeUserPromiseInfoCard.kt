package com.proov.proov.presentation.home.impl.component.promiseinfo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.badge.ProovBadge
import com.proov.proov.core.designsystem.component.shimmer.proovShimmer
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.home.impl.model.promiseinfo.HomeUserPromiseInfoUiModel
import com.proov.proov.presentation.home.impl.model.promiseinfo.PromiseType
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.presentation.home.impl.generated.resources.Res
import proov.presentation.home.impl.generated.resources.home_day_of_week
import proov.presentation.home.impl.generated.resources.home_promise_today_count
import proov.presentation.home.impl.generated.resources.home_promise_today_date
import proov.presentation.home.impl.generated.resources.home_promise_today_title
import proov.presentation.home.impl.generated.resources.home_promise_week_progress
import proov.presentation.home.impl.generated.resources.home_promise_week_subtitle
import proov.presentation.home.impl.generated.resources.home_promise_week_title
import proov.presentation.home.impl.generated.resources.img_mascot_default

private val RingSize = 86.dp
private val RingSkeletonWidth = 44.dp
private val RingSkeletonHeight = 24.dp
private val BadgeSkeletonWidth = 44.dp
private val BadgeSkeletonHeight = 26.dp
private val SkeletonShape = RoundedCornerShape(4.dp)

/** 홈 상단 카드. 값이 아직 없으면 제목은 그대로 두고 값 자리만 스켈레톤으로 그린다. [today]는 오늘 카드의 날짜다. */
@Composable
internal fun HomeUserPromiseInfoCard(
    promiseType: PromiseType,
    today: LocalDate,
    userPromiseInfoUiModel: HomeUserPromiseInfoUiModel,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(Proov.colors.neutral.n800),
    ) {
        when (promiseType) {
            PromiseType.WEEK -> HomeUserPromiseInfoWeekContent(
                weeklyAchievementRate = userPromiseInfoUiModel.weeklyAchievementRate,
            )
            PromiseType.TODAY -> HomeUserPromiseInfoTodayContent(
                today = today,
                verifiedPromiseCount = userPromiseInfoUiModel.todayVerifiedPromiseCount,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun HomeUserPromiseInfoWeekContent(
    weeklyAchievementRate: Int?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Text(
            text = stringResource(Res.string.home_promise_week_subtitle),
            style = Proov.typography.body.b14,
            color = Proov.colors.neutral.n400,
        )
        Text(
            text = stringResource(Res.string.home_promise_week_title),
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n0,
        )

        HomeUserPromiseProgressRing(
            progressRate = weeklyAchievementRate,
            modifier = Modifier
                .padding(top = 16.dp)
                .align(Alignment.End),
        )
    }
}

@Composable
private fun HomeUserPromiseInfoTodayContent(
    today: LocalDate,
    verifiedPromiseCount: Int?,
    modifier: Modifier = Modifier,
) {
    // 카드 높이는 옆 카드가 정하므로 마스코트는 카드에 맞춰 채운다
    Box(modifier = modifier) {
        Image(
            imageVector = vectorResource(Res.drawable.img_mascot_default),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            alignment = Alignment.BottomEnd,
            contentScale = ContentScale.Crop,
        )

        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Text(
                text = stringResource(
                    resource = Res.string.home_promise_today_date,
                    today.month.number,
                    today.day,
                    stringArrayResource(Res.array.home_day_of_week)[today.dayOfWeek.ordinal],
                ),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n400,
            )
            Text(
                text = stringResource(Res.string.home_promise_today_title),
                style = Proov.typography.label.l16,
                color = Proov.colors.neutral.n0,
            )
        }

        val badgeModifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 24.dp, bottom = 18.dp)
        if (verifiedPromiseCount == null) {
            DarkSkeleton(width = BadgeSkeletonWidth, height = BadgeSkeletonHeight, modifier = badgeModifier)
        } else {
            ProovBadge(
                badgeText = stringResource(Res.string.home_promise_today_count, verifiedPromiseCount),
                modifier = badgeModifier,
            )
        }
    }
}

/** 이번 주 달성률 링. [progressRate]가 `null`이면 트랙만 그리고 가운데 숫자 자리를 스켈레톤으로 채운다. */
@Composable
private fun HomeUserPromiseProgressRing(
    progressRate: Int?,
    modifier: Modifier = Modifier,
) {
    val trackColor = Proov.colors.neutral.n600
    val progressColor = Proov.colors.primary.green400
    val rate = progressRate?.coerceIn(0, 100)

    Box(
        modifier = modifier.size(RingSize),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Butt)
            val inset = stroke.width / 2
            val arcSize = Size(size.width - stroke.width, size.height - stroke.width)

            drawCircle(
                color = trackColor,
                radius = arcSize.minDimension / 2,
                style = stroke,
            )
            if (rate != null) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    // 0%에서도 조각이 보이도록 폭 3dp에 해당하는 최소 각도를 보장
                    sweepAngle = maxOf(360f * rate / 100, 4.5f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = stroke,
                )
            }
        }

        if (rate == null) {
            DarkSkeleton(width = RingSkeletonWidth, height = RingSkeletonHeight)
        } else {
            Text(
                text = stringResource(Res.string.home_promise_week_progress, rate),
                style = Proov.typography.point.p32,
                color = Proov.colors.primary.green400,
            )
        }
    }
}

/** 어두운 카드 위의 값 자리 스켈레톤. */
@Composable
private fun DarkSkeleton(
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clip(SkeletonShape)
            .proovShimmer(
                baseColor = Proov.colors.neutral.n600,
                highlightColor = Proov.colors.neutral.n500,
            ),
    )
}

@Preview
@Composable
private fun HomeUserPromiseInfoCardWeekPreview() {
    ProovTheme {
        HomeUserPromiseInfoCard(
            promiseType = PromiseType.WEEK,
            today = LocalDate(2026, 12, 3),
            userPromiseInfoUiModel = HomeUserPromiseInfoUiModel(weeklyAchievementRate = 43),
            modifier = Modifier.width(173.dp),
        )
    }
}

@Preview
@Composable
private fun HomeUserPromiseInfoCardWeekLoadingPreview() {
    ProovTheme {
        HomeUserPromiseInfoCard(
            promiseType = PromiseType.WEEK,
            today = LocalDate(2026, 12, 3),
            userPromiseInfoUiModel = HomeUserPromiseInfoUiModel(),
            modifier = Modifier.width(173.dp),
        )
    }
}

@Preview
@Composable
private fun HomeUserPromiseInfoCardTodayPreview() {
    ProovTheme {
        HomeUserPromiseInfoCard(
            promiseType = PromiseType.TODAY,
            today = LocalDate(2026, 12, 3),
            userPromiseInfoUiModel = HomeUserPromiseInfoUiModel(todayVerifiedPromiseCount = 2),
            modifier = Modifier.size(width = 173.dp, height = 170.dp),
        )
    }
}

@Preview
@Composable
private fun HomeUserPromiseInfoCardTodayLoadingPreview() {
    ProovTheme {
        HomeUserPromiseInfoCard(
            promiseType = PromiseType.TODAY,
            today = LocalDate(2026, 12, 3),
            userPromiseInfoUiModel = HomeUserPromiseInfoUiModel(),
            modifier = Modifier.size(width = 173.dp, height = 170.dp),
        )
    }
}

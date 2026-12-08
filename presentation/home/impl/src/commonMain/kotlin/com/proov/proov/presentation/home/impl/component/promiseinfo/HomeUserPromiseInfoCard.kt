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
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.badge.ProovBadge
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.home.impl.model.promiseinfo.HomeUserPromiseInfoTodayUiModel
import com.proov.proov.presentation.home.impl.model.promiseinfo.HomeUserPromiseInfoUiModel
import com.proov.proov.presentation.home.impl.model.promiseinfo.HomeUserPromiseInfoWeekUiModel
import com.proov.proov.presentation.home.impl.model.promiseinfo.PromiseType
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.presentation.home.impl.generated.resources.Res
import proov.presentation.home.impl.generated.resources.home_day_of_week
import proov.presentation.home.impl.generated.resources.home_promise_today_date
import proov.presentation.home.impl.generated.resources.home_promise_today_title
import proov.presentation.home.impl.generated.resources.home_promise_week_progress
import proov.presentation.home.impl.generated.resources.home_promise_week_subtitle
import proov.presentation.home.impl.generated.resources.home_promise_week_title
import proov.presentation.home.impl.generated.resources.img_mascot_default

@Composable
internal fun HomeUserPromiseInfoCard(
    promiseType: PromiseType,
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
                weekUiModel = userPromiseInfoUiModel.homeUserPromiseInfoWeekUiModel,
            )
            PromiseType.TODAY -> HomeUserPromiseInfoTodayContent(
                todayUiModel = userPromiseInfoUiModel.homeUserPromiseInfoTodayUiModel,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun HomeUserPromiseInfoWeekContent(
    weekUiModel: HomeUserPromiseInfoWeekUiModel,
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
            progressRate = weekUiModel.weekProgressRate,
            modifier = Modifier
                .padding(top = 16.dp)
                .align(Alignment.End),
        )
    }
}

@Composable
private fun HomeUserPromiseInfoTodayContent(
    todayUiModel: HomeUserPromiseInfoTodayUiModel,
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
                    12,
                    2,
                    stringArrayResource(Res.array.home_day_of_week)[2],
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

        ProovBadge(
            badgeText = "${todayUiModel.todayCompletePromiseCount}개",
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 18.dp),
        )
    }
}

@Composable
private fun HomeUserPromiseProgressRing(
    progressRate: Float,
    modifier: Modifier = Modifier,
) {
    val trackColor = Proov.colors.neutral.n600
    val progressColor = Proov.colors.primary.green400
    val rate = progressRate.coerceIn(0f, 1f)

    Box(
        modifier = modifier.size(86.dp),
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
            drawArc(
                color = progressColor,
                startAngle = -90f,
                // 0%에서도 조각이 보이도록 폭 3dp에 해당하는 최소 각도를 보장
                sweepAngle = maxOf(360f * rate, 4.5f),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = stroke,
            )
        }

        Text(
            text = stringResource(Res.string.home_promise_week_progress, (rate * 100).toInt()),
            style = Proov.typography.point.p32,
            color = Proov.colors.primary.green400,
        )
    }
}

@Preview
@Composable
private fun HomeUserPromiseInfoCardWeekPreview() {
    ProovTheme {
        HomeUserPromiseInfoCard(
            promiseType = PromiseType.WEEK,
            userPromiseInfoUiModel = HomeUserPromiseInfoUiModel(),
            modifier = Modifier
                .width(173.dp)
        )
    }
}

@Preview
@Composable
private fun HomeUserPromiseInfoCardTodayPreview() {
    ProovTheme {
        HomeUserPromiseInfoCard(
            promiseType = PromiseType.TODAY,
            userPromiseInfoUiModel = HomeUserPromiseInfoUiModel(),
            modifier = Modifier.size(width = 173.dp, height = 170.dp),
        )
    }
}

package com.proov.proov.presentation.crew.impl.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.badge.ProovBadge
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.component.CrewMascotProgressbar
import com.proov.proov.presentation.crew.impl.detail.model.CrewDetailPromiseFilter
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseUiModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_snail_progress
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_achievement_rate_value
import proov.core.designsystem.generated.resources.Res as DesignRes

/** 공약 이름과 정보, 달성률을 보여 주는 공약 카드. 모임 카드와 같은 구성이고 색은 초록을 쓴다. */
@Composable
internal fun CrewPromiseItem(
    promise: CrewPromiseUiModel,
    onClickPromise: () -> Unit,
    onClickVerify: () -> Unit,
    onClickCheer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClickPromise)
            .background(color = Proov.colors.neutral.n0, shape = shape)
            .border(width = 1.dp, color = Proov.colors.neutral.n200, shape = shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CrewPromiseHeader(
            title = promise.title,
            info = promise.info,
            achievementRate = promise.achievementRate,
        )

        CrewMascotProgressbar(
            achievementRate = promise.achievementRate,
            mascot = vectorResource(DesignRes.drawable.img_snail_progress),
            fillColor = Proov.colors.primary.green400,
        )

        Spacer(modifier = Modifier.height(3.dp))

        if (promise.filter == CrewDetailPromiseFilter.MINE) {
            ProovButton(
                text = "인증하기",
                onClick = onClickVerify,
                modifier = Modifier
                    .align(Alignment.End),
            )
        } else {
            ProovButton(
                text = "이 친구에게 응원보내기",
                onClick = onClickCheer,
                modifier = Modifier
                    .fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CrewPromiseHeader(
    title: String,
    info: String,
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
                text = title,
                style = Proov.typography.title.t18,
                color = Proov.colors.neutral.n900,
            )

            Text(
                text = info,
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n500,
            )
        }

        ProovBadge(
            badgeText = stringResource(Res.string.crew_detail_promise_achievement_rate_value, achievementRate),
            containerColor = Proov.colors.primary.green400,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseItemPreview() {
    ProovTheme {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CrewPromiseUiModel.fakes().forEach {
                CrewPromiseItem(
                    promise = it,
                    onClickPromise = {},
                    onClickVerify = {},
                    onClickCheer = {},
                )
            }
        }
    }
}

package com.proov.proov.presentation.crew.impl.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseAction
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseUiModel
import com.proov.proov.presentation.crew.impl.promise.input.util.crewPromiseCardFrequencyText
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_snail_progress
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_achievement_rate_value
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_cheer
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_cheered
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_ended_badge
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_verify
import proov.core.designsystem.generated.resources.Res as DesignRes

/**
 * 공약 이름과 정보, 달성률을 보여 주는 공약 카드. 모임 카드와 같은 구성이고 색은 초록을 쓴다.
 *
 * @param onClickPromise 카드를 눌렀을 때. `null`이면 카드가 눌리지 않는다. 공약 상세는 내 공약만 연다.
 */
@Composable
internal fun CrewPromiseItem(
    promise: CrewPromiseUiModel,
    onClickPromise: (() -> Unit)?,
    onClickVerify: () -> Unit,
    onClickCheer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)

    if (promise.isEnded) {
        CrewEndedPromiseItem(promise = promise, onClickPromise = onClickPromise, modifier = modifier)
        return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(if (onClickPromise != null) Modifier.clickable(onClick = onClickPromise) else Modifier)
            .background(color = Proov.colors.neutral.n0, shape = shape)
            .border(width = 1.dp, color = Proov.colors.neutral.n200, shape = shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CrewPromiseHeader(
            title = promise.title,
            info = crewPromiseCardFrequencyText(promise.frequency, promise.weeklyDays, promise.dailyCount),
            achievementRate = promise.achievementRate,
        )

        CrewMascotProgressbar(
            achievementRate = promise.achievementRate,
            mascot = vectorResource(DesignRes.drawable.img_snail_progress),
            fillColor = Proov.colors.primary.green400,
        )

        Spacer(modifier = Modifier.height(3.dp))

        CrewPromiseActionButton(
            action = promise.action,
            onClickVerify = onClickVerify,
            onClickCheer = onClickCheer,
        )
    }
}

/** [action]에 맞는 카드 아래 버튼. 인증하기는 오른쪽에 붙이고, 응원 버튼은 가로를 채운다. */
@Composable
private fun ColumnScope.CrewPromiseActionButton(
    action: CrewPromiseAction,
    onClickVerify: () -> Unit,
    onClickCheer: () -> Unit,
) {
    when (action) {
        CrewPromiseAction.VERIFY -> ProovButton(
            text = stringResource(Res.string.crew_detail_promise_verify),
            onClick = onClickVerify,
            modifier = Modifier.align(Alignment.End),
        )
        CrewPromiseAction.CHEER -> ProovButton(
            text = stringResource(Res.string.crew_detail_promise_cheer),
            onClick = onClickCheer,
            modifier = Modifier.fillMaxWidth(),
        )
        CrewPromiseAction.CHEERED -> ProovButton(
            text = stringResource(Res.string.crew_detail_promise_cheered),
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
        )
    }
}

/** 기간이 끝난 공약 카드. 회색 배경에 제목과 주기, 종료된 공약 칩만 보여 주고 달성률과 버튼은 두지 않는다. */
@Composable
private fun CrewEndedPromiseItem(
    promise: CrewPromiseUiModel,
    onClickPromise: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(if (onClickPromise != null) Modifier.clickable(onClick = onClickPromise) else Modifier)
            .background(color = Proov.colors.neutral.n200, shape = shape)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = promise.title,
                style = Proov.typography.title.t18,
                color = Proov.colors.neutral.n600,
            )

            Text(
                text = crewPromiseCardFrequencyText(promise.frequency, promise.weeklyDays, promise.dailyCount),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n500,
            )
        }

        Text(
            text = stringResource(Res.string.crew_detail_promise_ended_badge),
            style = Proov.typography.label.l14,
            color = Proov.colors.neutral.n900,
            modifier = Modifier
                .background(color = Proov.colors.neutral.n70, shape = RoundedCornerShape(40.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp),
        )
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
            (CrewPromiseUiModel.fakes() + CrewPromiseUiModel(promiseId = "E", title = "여름방학 코딩 스터디", isEnded = true))
                .forEach {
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

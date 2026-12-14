package com.proov.proov.presentation.crew.impl.promise.create.complete

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.common.extension.bottomBorder
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonAppearance
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.component.checkbox.ProovCheckbox
import com.proov.proov.core.designsystem.component.text.ProovOutlinedText
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseCompleteUiModel
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseFrequency
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromisePeriod
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseVerifyMethod
import com.proov.proov.presentation.crew.impl.promise.create.util.toMonthDayText
import com.proov.proov.presentation.crew.impl.promise.create.util.toReminderTimeText
import kotlinx.collections.immutable.persistentListOf
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_mascot_background
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_description
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_frequency_daily
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_frequency_label
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_frequency_weekly
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_frequency_weekly_daily
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_home_action
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_period_days
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_period_label
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_period_range
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_reminder_label
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_reminder_off
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_title
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_verify_label
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_verify_now_action
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_verify_separator
import proov.core.designsystem.generated.resources.Res as CoreRes

private val InfoCardShape = RoundedCornerShape(16.dp)

/** 공약 생성 완료 화면. 시작 버튼으로 확정된 [completed]를 요약 카드로 보여 준다. */
@Composable
internal fun CrewPromiseCreateCompleteScreen(
    completed: CrewPromiseCompleteUiModel,
    navigateToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Proov.colors.neutral.n70),
    ) {
        Image(
            imageVector = vectorResource(CoreRes.drawable.img_mascot_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.weight(173f))

            ProovCheckbox()

            Spacer(modifier = Modifier.height(20.dp))

            ProovOutlinedText(
                text = stringResource(Res.string.crew_promise_complete_title),
                style = Proov.typography.point.p28,
                color = Proov.colors.neutral.n0,
                outlineColor = Proov.colors.neutral.n0
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(Res.string.crew_promise_complete_description),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n400,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.weight(40f))

            PromiseCreateCompleteInfo(completed = completed)

            Spacer(modifier = Modifier.weight(100f))

            ProovButton(
                text = stringResource(Res.string.crew_promise_complete_verify_now_action),
                // TODO: 인증 화면이 만들어지면 방금 만든 공약의 인증 화면으로 이동
                onClick = {},
                size = ProovButtonSize.Large,
                appearance = ProovButtonAppearance.Inverted,
                modifier = Modifier
                    .fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(Res.string.crew_promise_complete_home_action),
                color = Proov.colors.neutral.n500,
                style = Proov.typography.body.b14,
                modifier = Modifier
                    .clickable(
                        onClick = navigateToHome
                    ),
            )
        }
    }
}

/** 공약 제목과 모임 이름 아래에 인증 주기, 공약 기간, 인증 방식, 인증 알림을 한 줄씩 보여 주는 요약 카드. */
@Composable
private fun PromiseCreateCompleteInfo(
    completed: CrewPromiseCompleteUiModel,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(InfoCardShape)
            .border(1.dp, Proov.colors.neutral.n150, InfoCardShape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Proov.colors.neutral.n0)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = completed.title,
                style = Proov.typography.title.t18,
                color = Proov.colors.neutral.n900,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = completed.crewName,
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n400,
                maxLines = 1,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Proov.colors.primary.yellow50)
                .padding(horizontal = 20.dp),
        ) {
            PromiseCreateCompleteInfoItem(
                label = stringResource(Res.string.crew_promise_complete_frequency_label),
                value = completed.frequencyText(),
            )
            PromiseCreateCompleteInfoItem(
                label = stringResource(Res.string.crew_promise_complete_period_label),
                value = stringResource(
                    Res.string.crew_promise_complete_period_range,
                    completed.period.start.toMonthDayText(),
                    completed.period.end.toMonthDayText(),
                ),
                subValue = stringResource(Res.string.crew_promise_complete_period_days, completed.period.days),
            )
            PromiseCreateCompleteInfoItem(
                label = stringResource(Res.string.crew_promise_complete_verify_label),
                value = completed.verifyMethodText(),
            )
            PromiseCreateCompleteInfoItem(
                label = stringResource(Res.string.crew_promise_complete_reminder_label),
                // TODO: 알림을 끈 경우의 표기는 기획 확정 후 교체
                value = completed.reminderTime?.toReminderTimeText()
                    ?: stringResource(Res.string.crew_promise_complete_reminder_off),
                showDivider = false,
            )
        }
    }
}

/**
 * 왼쪽에 [label], 오른쪽에 [value]를 두는 요약 카드의 한 줄. [subValue]가 있으면 [value] 아래에 작게 덧붙인다.
 *
 * @param showDivider 아래에 구분선을 그릴지 여부. 마지막 줄에서만 끈다.
 */
@Composable
private fun PromiseCreateCompleteInfoItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    subValue: String? = null,
    showDivider: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (showDivider) Modifier.bottomBorder(color = Proov.colors.neutral.n200) else Modifier)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            style = Proov.typography.body.b16,
            color = Proov.colors.neutral.n400,
            maxLines = 1,
        )

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = Proov.typography.label.l16,
                color = Proov.colors.neutral.n800,
                textAlign = TextAlign.End,
            )
            if (subValue != null) {
                Text(
                    text = subValue,
                    style = Proov.typography.caption.c12,
                    color = Proov.colors.neutral.n400,
                )
            }
        }
    }
}

@Composable
private fun CrewPromiseCompleteUiModel.frequencyText(): String = when (frequency) {
    CrewPromiseFrequency.DAILY -> stringResource(Res.string.crew_promise_complete_frequency_daily, dailyCount)
    CrewPromiseFrequency.WEEKLY -> stringResource(Res.string.crew_promise_complete_frequency_weekly, weeklyDays)
    CrewPromiseFrequency.WEEKLY_DAILY ->
        stringResource(Res.string.crew_promise_complete_frequency_weekly_daily, weeklyDays, dailyCount)
}

@Composable
private fun CrewPromiseCompleteUiModel.verifyMethodText(): String {
    val separator = stringResource(Res.string.crew_promise_complete_verify_separator)
    return verifyMethods.map { stringResource(it.label) }.joinToString(separator)
}

@Preview
@Composable
private fun CrewPromiseCreateCompleteScreenPreview() {
    ProovTheme {
        CrewPromiseCreateCompleteScreen(
            completed = CrewPromiseCompleteUiModel(
                title = "매일 코딩 문제 2개 풀기",
                crewName = "백엔드 취준방",
                frequency = CrewPromiseFrequency.WEEKLY,
                weeklyDays = 3,
                dailyCount = 1,
                period = CrewPromisePeriod(LocalDate(2026, 11, 9), LocalDate(2026, 12, 6)),
                verifyMethods = persistentListOf(CrewPromiseVerifyMethod.PHOTO),
                reminderTime = LocalTime(hour = 8, minute = 0),
            ),
            navigateToHome = {},
        )
    }
}

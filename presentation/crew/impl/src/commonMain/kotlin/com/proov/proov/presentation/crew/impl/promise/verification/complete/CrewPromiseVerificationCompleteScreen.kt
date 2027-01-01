package com.proov.proov.presentation.crew.impl.promise.verification.complete

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.proov.proov.core.common.extension.bottomBorder
import com.proov.proov.core.common.extension.noRippleClickable
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonAppearance
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.component.checkbox.ProovCheckbox
import com.proov.proov.core.designsystem.component.text.ProovOutlinedText
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.promise.verification.model.CrewPromiseVerificationCompleteUiModel
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_mascot_background
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_complete_crew_action
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_complete_description
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_complete_exit_action
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_complete_my_verification_action
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_complete_rate_label
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_complete_rate_value
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_complete_time_label
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_complete_time_value
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_complete_title
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_complete_today_label
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_complete_today_value
import proov.core.designsystem.generated.resources.Res as DesignRes

private val InfoCardShape = RoundedCornerShape(12.dp)

/** 공약 인증 완료 화면. 등록된 인증의 [completed]를 요약 카드로 보여 준다. */
@Composable
internal fun CrewPromiseVerificationCompleteScreen(
    completed: CrewPromiseVerificationCompleteUiModel,
    navigateToMyVerification: () -> Unit,
    navigateToCrewDetail: () -> Unit,
    onExitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Proov.colors.neutral.n70),
    ) {
        Image(
            imageVector = vectorResource(DesignRes.drawable.img_mascot_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.weight(173f))

            ProovCheckbox()

            Spacer(modifier = Modifier.height(20.dp))

            ProovOutlinedText(
                text = stringResource(Res.string.crew_promise_verification_complete_title),
                style = Proov.typography.point.p28,
                color = Proov.colors.neutral.n0,
                outlineColor = Proov.colors.neutral.n0,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(Res.string.crew_promise_verification_complete_description),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n400,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.weight(40f))

            VerificationCompleteInfo(completed = completed)

            Spacer(modifier = Modifier.weight(100f))

            ProovButton(
                text = stringResource(Res.string.crew_promise_verification_complete_my_verification_action),
                onClick = navigateToMyVerification,
                size = ProovButtonSize.Large,
                appearance = ProovButtonAppearance.Inverted,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(10.dp))

            ProovButton(
                text = stringResource(Res.string.crew_promise_verification_complete_crew_action),
                onClick = navigateToCrewDetail,
                size = ProovButtonSize.Large,
                appearance = ProovButtonAppearance.InvertedOutlined,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(Res.string.crew_promise_verification_complete_exit_action),
                color = Proov.colors.neutral.n500,
                style = Proov.typography.body.b14,
                modifier = Modifier
                    .fillMaxWidth()
                    .noRippleClickable(onClick = onExitClick)
                    .padding(vertical = 8.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

/** 인증 완료 시각, 오늘 인증 횟수, 공약 달성률 변화를 한 줄씩 보여 주는 요약 카드. 달성률 줄은 강조 배경을 깐다. */
@Composable
private fun VerificationCompleteInfo(
    completed: CrewPromiseVerificationCompleteUiModel,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Proov.colors.neutral.n0, InfoCardShape)
            .padding(vertical = 8.dp, horizontal = 20.dp),
    ) {
        VerificationCompleteInfoItem(
            label = stringResource(Res.string.crew_promise_verification_complete_time_label),
            value = stringResource(
                Res.string.crew_promise_verification_complete_time_value,
                completed.verifiedTime.hour,
                completed.verifiedTime.minute.toString().padStart(2, '0'),
            ),
            modifier = Modifier.bottomBorder(color = Proov.colors.neutral.n200),
        )
        VerificationCompleteInfoItem(
            label = stringResource(Res.string.crew_promise_verification_complete_today_label),
            value = stringResource(
                Res.string.crew_promise_verification_complete_today_value,
                completed.dailyGoalCount,
                completed.todayVerifiedCount,
            ),
        )
        VerificationCompleteInfoItem(
            label = stringResource(Res.string.crew_promise_verification_complete_rate_label),
            value = stringResource(
                Res.string.crew_promise_verification_complete_rate_value,
                completed.previousAchievementRate,
                completed.achievementRate,
            ),
            modifier = Modifier.background(
                Proov.colors.primary.green100,
                RoundedCornerShape(8.dp)
            ),
            horizontalPadding = 10.dp
        )
    }
}

/** 왼쪽에 [label], 오른쪽에 [value]를 두는 요약 카드의 한 줄. 구분선과 배경은 [modifier]로 받는다. */
@Composable
private fun VerificationCompleteInfoItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 0.dp,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = horizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = Proov.typography.body.b14,
            color = Proov.colors.neutral.n500,
            maxLines = 1,
        )

        Text(
            text = value,
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n900,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
    }
}

@Preview
@Composable
private fun CrewPromiseVerificationCompleteScreenPreview() {
    ProovTheme {
        CrewPromiseVerificationCompleteScreen(
            completed = CrewPromiseVerificationCompleteUiModel.fake(LocalTime(hour = 16, minute = 54)),
            navigateToMyVerification = {},
            navigateToCrewDetail = {},
            onExitClick = {},
        )
    }
}

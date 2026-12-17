package com.proov.proov.presentation.crew.impl.promise.verification.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_today_progress

/**
 * 인증 화면 상단에 공약 이름과 크루 이름, 오늘의 인증 진행 상황을 보여 주는 헤더.
 *
 * @param dailyGoalCount 하루에 인증해야 하는 횟수.
 * @param todayVerifiedCount 오늘 이미 인증한 횟수.
 */
@Composable
internal fun CrewPromiseVerificationHeader(
    promiseName: String,
    crewName: String,
    dailyGoalCount: Int,
    todayVerifiedCount: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = Proov.colors.neutral.n0,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(vertical = 13.dp, horizontal = 18.dp),
    ) {
        Text(
            text = promiseName,
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n900,
        )

        Text(
            text = stringResource(
                Res.string.crew_promise_verification_today_progress,
                crewName,
                dailyGoalCount,
                todayVerifiedCount,
            ),
            style = Proov.typography.body.b14,
            color = Proov.colors.neutral.n700,
        )
    }
}

@Preview
@Composable
private fun CrewPromiseVerificationHeaderPreview() {
    ProovTheme {
        CrewPromiseVerificationHeader(
            promiseName = "매일 30분 독서",
            crewName = "아침 독서 크루",
            dailyGoalCount = 2,
            todayVerifiedCount = 1,
        )
    }
}

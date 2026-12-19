package com.proov.proov.presentation.mypage.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_fire
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_streak_days
import proov.presentation.mypage.impl.generated.resources.mypage_streak_max_days
import proov.presentation.mypage.impl.generated.resources.mypage_streak_title
import proov.core.designsystem.generated.resources.Res as DesignRes

/**
 * 마이페이지의 연속 인증 카드. 지금 이어 가는 [streakDays]를 크게, 최고 기록 [maxStreakDays]를 옆에 보여 준다.
 */
@Composable
internal fun MyPageStreakCard(
    streakDays: Int,
    maxStreakDays: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = Proov.colors.primary.green200,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(vertical = 12.dp, horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.mypage_streak_title),
            style = Proov.typography.label.l14,
            color = Proov.colors.neutral.n900,
            modifier = Modifier
                .weight(1f),
        )

        Icon(
            imageVector = vectorResource(DesignRes.drawable.ic_fire),
            contentDescription = null,
            tint = Proov.colors.neutral.n900,
        )

        Text(
            text = stringResource(Res.string.mypage_streak_days, streakDays),
            style = Proov.typography.point.p28,
            color = Proov.colors.neutral.n900,
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = stringResource(Res.string.mypage_streak_max_days, maxStreakDays),
            style = Proov.typography.body.b14,
            color = Proov.colors.primary.green600,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MyPageStreakCardPreview() {
    ProovTheme {
        MyPageStreakCard(
            streakDays = 10,
            maxStreakDays = 20,
        )
    }
}

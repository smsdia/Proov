package com.proov.proov.presentation.mypage.impl.withdraw.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.text.ProovOutlinedText
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_withdraw_notice_crew
import proov.presentation.mypage.impl.generated.resources.mypage_withdraw_notice_leader
import proov.presentation.mypage.impl.generated.resources.mypage_withdraw_notice_promise
import proov.presentation.mypage.impl.generated.resources.mypage_withdraw_notice_record
import proov.presentation.mypage.impl.generated.resources.mypage_withdraw_notice_title

private val NoticeLines = listOf(
    Res.string.mypage_withdraw_notice_promise,
    Res.string.mypage_withdraw_notice_record,
    Res.string.mypage_withdraw_notice_crew,
    Res.string.mypage_withdraw_notice_leader,
)

/** 탈퇴하면 사라지는 것들을 알리는 제목과 안내 상자. */
@Composable
internal fun MyPageWithdrawNotice(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        ProovOutlinedText(
            text = stringResource(Res.string.mypage_withdraw_notice_title),
            style = Proov.typography.point.p28,
            color = Proov.colors.neutral.n900,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Proov.colors.neutral.n150,
                    shape = RoundedCornerShape(12.dp),
                )
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            NoticeLines.forEach { line ->
                Text(
                    text = stringResource(line),
                    style = Proov.typography.body.b14,
                    color = Proov.colors.neutral.n700,
                )
            }
        }
    }
}

@Preview
@Composable
private fun MyPageWithdrawNoticePreview() {
    ProovTheme {
        MyPageWithdrawNotice(
            modifier = Modifier
                .background(Proov.colors.neutral.n70)
                .padding(20.dp),
        )
    }
}

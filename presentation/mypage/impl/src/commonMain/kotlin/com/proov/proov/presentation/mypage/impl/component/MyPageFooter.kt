package com.proov.proov.presentation.mypage.impl.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_footer_privacy_policy
import proov.presentation.mypage.impl.generated.resources.mypage_footer_terms_of_service
import proov.presentation.mypage.impl.generated.resources.mypage_footer_version

/** 마이페이지 하단의 개인정보처리방침·이용약관 링크와 [appVersion] 표시. */
@Composable
internal fun MyPageFooter(
    appVersion: String,
    onClickPrivacyPolicy: () -> Unit,
    onClickTermsOfService: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        UnderlinedLink(
            text = stringResource(Res.string.mypage_footer_privacy_policy),
            onClick = onClickPrivacyPolicy,
        )

        UnderlinedLink(
            text = stringResource(Res.string.mypage_footer_terms_of_service),
            onClick = onClickTermsOfService,
        )

        Text(
            text = stringResource(Res.string.mypage_footer_version, appVersion),
            style = Proov.typography.caption.c12,
            color = Proov.colors.neutral.n400,
            maxLines = 1,
        )
    }
}

// 로그인 화면의 약관 링크와 같은 모양. 세 번째 기능에서 쓰이면 core:designsystem으로 옮긴다
@Composable
private fun UnderlinedLink(
    text: String,
    onClick: () -> Unit,
) {
    Text(
        text = text,
        style = Proov.typography.caption.c12,
        color = Proov.colors.neutral.n400,
        textDecoration = TextDecoration.Underline,
        maxLines = 1,
        modifier = Modifier
            .clickable(onClick = onClick),
    )
}

@Preview(showBackground = true)
@Composable
private fun MyPageFooterPreview() {
    ProovTheme {
        MyPageFooter(
            appVersion = "1.0.0",
            onClickPrivacyPolicy = {},
            onClickTermsOfService = {},
        )
    }
}

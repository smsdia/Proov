package com.proov.proov.core.designsystem.component.button

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.Res
import proov.core.designsystem.generated.resources.ic_apple
import proov.core.designsystem.generated.resources.ic_google
import proov.core.designsystem.generated.resources.ic_kakao_symbol

// 카카오, Apple, Google 공식 브랜드 가이드라인 값이다. Proov 디자인 토큰이 아니라서 DESIGN.md가 아닌 이 파일에서 관리한다
private val KakaoContainer = Color(0xFFFEE500)
private val KakaoLabel = Color(0xCC000000)
private val AppleLabel = Color(0xFF000000)
private val GoogleLabel = Color(0xFF000000)
private val ButtonShape = RoundedCornerShape(12.dp)

/** [ProovSocialButton]이 지원하는 소셜 로그인 수단. */
enum class ProovSocialProvider { Kakao, Apple, Google }

/**
 * 소셜 로그인 버튼. 수단에 따라 배경색, 글자색, 아이콘이 정해지고 너비는 부모를 가득 채운다.
 *
 * @param provider 소셜 로그인 수단
 * @param text 버튼에 표시할 문자열
 * @param onClick 버튼을 눌렀을 때의 동작
 */
@Composable
fun ProovSocialButton(
    provider: ProovSocialProvider,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = when (provider) {
        ProovSocialProvider.Kakao -> KakaoContainer
        ProovSocialProvider.Apple, ProovSocialProvider.Google -> Proov.colors.neutral.n0
    }
    val labelColor = when (provider) {
        ProovSocialProvider.Kakao -> KakaoLabel
        ProovSocialProvider.Apple -> AppleLabel
        ProovSocialProvider.Google -> GoogleLabel
    }
    val icon = when (provider) {
        ProovSocialProvider.Kakao -> Res.drawable.ic_kakao_symbol
        ProovSocialProvider.Apple -> Res.drawable.ic_apple
        ProovSocialProvider.Google -> Res.drawable.ic_google
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(ButtonShape)
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 17.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = vectorResource(icon),
            contentDescription = null,
            tint = Color.Unspecified,
        )

        Text(
            text = text,
            style = Proov.typography.label.l16,
            color = labelColor,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF2F2F2)
@Composable
private fun ProovSocialButtonGooglePreview() {
    ProovTheme {
        ProovSocialButton(
            provider = ProovSocialProvider.Google,
            text = "Google로 계속하기",
            onClick = {},
            modifier = Modifier.padding(20.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProovSocialButtonPreview() {
    ProovTheme {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ProovSocialButton(
                provider = ProovSocialProvider.Kakao,
                text = "카카오로 시작하기",
                onClick = {},
                modifier = Modifier.weight(1f),
            )
            ProovSocialButton(
                provider = ProovSocialProvider.Apple,
                text = "Apple로 시작하기",
                onClick = {},
                modifier = Modifier.weight(1f),
            )
        }
    }
}

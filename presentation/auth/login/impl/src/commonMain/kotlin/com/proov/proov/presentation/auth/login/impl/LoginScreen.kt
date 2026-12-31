package com.proov.proov.presentation.auth.login.impl

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proov.proov.core.common.extension.collectSideEffect
import com.proov.proov.core.designsystem.component.button.ProovSocialButton
import com.proov.proov.core.designsystem.component.button.ProovSocialProvider
import com.proov.proov.core.designsystem.component.loading.ProovLoadingOverlay
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.core.trigger.LocalGlobalUiEventTrigger
import com.proov.proov.presentation.auth.login.impl.model.SocialLoginProvider
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_logo
import proov.core.designsystem.generated.resources.img_mascot_background
import proov.presentation.auth.login.impl.generated.resources.Res
import proov.presentation.auth.login.impl.generated.resources.login_apple_action
import proov.presentation.auth.login.impl.generated.resources.login_google_action
import proov.presentation.auth.login.impl.generated.resources.login_kakao_action
import proov.presentation.auth.login.impl.generated.resources.login_logo_a11y
import proov.presentation.auth.login.impl.generated.resources.login_privacy_policy
import proov.presentation.auth.login.impl.generated.resources.login_tagline
import proov.presentation.auth.login.impl.generated.resources.login_terms_notice
import proov.presentation.auth.login.impl.generated.resources.login_terms_of_service
import kotlin.math.max
import proov.core.designsystem.generated.resources.Res as DesignRes

// 스플래시 애니메이션 캔버스(402x874)와 같은 좌표계. 스플래시의 마지막 장면과 같은 자리에 그리려고 같은 비율로 맞춘다
private const val CANVAS_WIDTH = 402f
private const val CANVAS_HEIGHT = 874f
private const val LOGO_LEFT = 113.09f
private const val LOGO_TOP = 274.39f
private const val LOGO_WIDTH = 174.83f
private const val TAGLINE_TOP = 352.9f

@Composable
internal fun LoginRoute(
    navigateToHome: () -> Unit,
    navigateToSignup: () -> Unit,
    viewModel: LoginViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val globalUiEventTrigger = LocalGlobalUiEventTrigger.current

    viewModel.sideEffect.collectSideEffect { sideEffect ->
        when (sideEffect) {
            LoginSideEffect.NavigateToHome -> navigateToHome()
            LoginSideEffect.NavigateToSignup -> navigateToSignup()
            is LoginSideEffect.ShowToast -> globalUiEventTrigger.showToast(getString(sideEffect.message))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LoginScreen(
            uiState = uiState,
            onClickSocialLogin = viewModel::login,
            // TODO: 약관 문서 확정 후 연결
            onClickPrivacyPolicy = {},
            onClickTermsOfService = {},
        )

        ProovLoadingOverlay(visible = uiState.isLoggingIn)
    }
}

@Composable
private fun LoginScreen(
    uiState: LoginUiState,
    onClickSocialLogin: (SocialLoginProvider) -> Unit,
    onClickPrivacyPolicy: () -> Unit,
    onClickTermsOfService: () -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .background(Proov.colors.neutral.n50),
    ) {
        // 스플래시의 Crop과 같이 캔버스 비율을 유지하며 화면을 빈틈없이 채우고, 넘치는 가장자리는 잘라낸다
        val scale = max(maxWidth.value / CANVAS_WIDTH, maxHeight.value / CANVAS_HEIGHT)

        BoxWithConstraints(
            modifier = Modifier
                .align(Alignment.Center)
                .requiredSize(width = (CANVAS_WIDTH * scale).dp, height = (CANVAS_HEIGHT * scale).dp),
        ) {
            Image(
                painter = painterResource(DesignRes.drawable.img_mascot_background),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
            )

            Image(
                imageVector = vectorResource(DesignRes.drawable.img_logo),
                contentDescription = stringResource(Res.string.login_logo_a11y),
                modifier = Modifier
                    .offset(x = (LOGO_LEFT * scale).dp, y = (LOGO_TOP * scale).dp)
                    .width((LOGO_WIDTH * scale).dp),
                contentScale = ContentScale.FillWidth,
            )

            Text(
                text = stringResource(Res.string.login_tagline),
                style = Proov.typography.label.l14,
                color = Proov.colors.neutral.n0,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .offset(y = (TAGLINE_TOP * scale).dp)
                    .fillMaxWidth(),
            )
        }

        LoginActions(
            providers = uiState.providers,
            onClickSocialLogin = onClickSocialLogin,
            onClickPrivacyPolicy = onClickPrivacyPolicy,
            onClickTermsOfService = onClickTermsOfService,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 30.dp),
        )
    }
}

@Composable
private fun LoginActions(
    providers: ImmutableList<SocialLoginProvider>,
    onClickSocialLogin: (SocialLoginProvider) -> Unit,
    onClickPrivacyPolicy: () -> Unit,
    onClickTermsOfService: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            providers.forEach { provider ->
                ProovSocialButton(
                    provider = provider.toButtonProvider(),
                    text = stringResource(provider.label()),
                    onClick = { onClickSocialLogin(provider) },
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(Res.string.login_terms_notice),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n400,
                textAlign = TextAlign.Center,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(36.dp)) {
                UnderlinedLink(
                    text = stringResource(Res.string.login_privacy_policy),
                    onClick = onClickPrivacyPolicy,
                )
                UnderlinedLink(
                    text = stringResource(Res.string.login_terms_of_service),
                    onClick = onClickTermsOfService,
                )
            }
        }
    }
}

@Composable
private fun UnderlinedLink(
    text: String,
    onClick: () -> Unit,
) {
    Text(
        text = text,
        style = Proov.typography.label.l14,
        color = Proov.colors.neutral.n400,
        textDecoration = TextDecoration.Underline,
        maxLines = 1,
        modifier = Modifier.clickable(onClick = onClick),
    )
}

private fun SocialLoginProvider.toButtonProvider(): ProovSocialProvider = when (this) {
    SocialLoginProvider.KAKAO -> ProovSocialProvider.Kakao
    SocialLoginProvider.GOOGLE -> ProovSocialProvider.Google
    SocialLoginProvider.APPLE -> ProovSocialProvider.Apple
}

private fun SocialLoginProvider.label(): StringResource = when (this) {
    SocialLoginProvider.KAKAO -> Res.string.login_kakao_action
    SocialLoginProvider.GOOGLE -> Res.string.login_google_action
    SocialLoginProvider.APPLE -> Res.string.login_apple_action
}

@Composable
@Preview
private fun LoginScreenPreview() {
    ProovTheme {
        LoginScreen(
            uiState = LoginUiState(
                providers = persistentListOf(SocialLoginProvider.KAKAO, SocialLoginProvider.APPLE),
            ),
            onClickSocialLogin = {},
            onClickPrivacyPolicy = {},
            onClickTermsOfService = {},
        )
    }
}

@Composable
@Preview
private fun LoginScreenAndroidPreview() {
    ProovTheme {
        LoginScreen(
            uiState = LoginUiState(providers = persistentListOf(SocialLoginProvider.KAKAO, SocialLoginProvider.GOOGLE)),
            onClickSocialLogin = {},
            onClickPrivacyPolicy = {},
            onClickTermsOfService = {},
        )
    }
}

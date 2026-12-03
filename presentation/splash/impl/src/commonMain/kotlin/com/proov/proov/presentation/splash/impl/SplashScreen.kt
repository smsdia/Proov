package com.proov.proov.presentation.splash.impl

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import proov.core.designsystem.generated.resources.img_logo
import proov.presentation.splash.impl.generated.resources.Res
import proov.presentation.splash.impl.generated.resources.img_mascot_background
import proov.presentation.splash.impl.generated.resources.img_mascot_eyes
import kotlin.time.Duration.Companion.milliseconds

// 타이밍
private const val HOLD_MILLIS = 600L
private const val BLINK_MILLIS = 120
private const val SETTLE_MILLIS = 750
private const val LOGO_FADE_MILLIS = 250
private const val FINISH_DELAY_MILLIS = 300L

// 로고와 눈 배치
private const val LOGO_WIDTH_FRACTION = 0.44f
private const val LOGO_CENTER_BIAS = -0.32f
private const val EYES_WIDTH_FRACTION = 59f / 157f
private const val EYES_BIAS_X = 0.097f
private const val EYES_BIAS_Y = -0.254f
private const val EYES_PIVOT_X = 0.548f
private const val EYES_PIVOT_Y = 0.373f
private const val EYES_START_SCALE = 1.64f
private const val EYES_START_OFFSET_FRACTION = 0.10f
private const val BODY_DROP_FRACTION = 0.075f

@Composable
internal fun SplashRoute(
    onFinished: () -> Unit,
) {
    val currentOnFinished by rememberUpdatedState(onFinished)
    val blink = remember { Animatable(1f) }
    val settle = remember { Animatable(0f) }
    val logoAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        delay(HOLD_MILLIS.milliseconds)
        blink.animateTo(0f, tween(BLINK_MILLIS))
        settle.animateTo(1f, tween(SETTLE_MILLIS, easing = FastOutSlowInEasing))
        blink.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        logoAlpha.animateTo(1f, tween(LOGO_FADE_MILLIS))
        delay(FINISH_DELAY_MILLIS.milliseconds)
        currentOnFinished()
    }

    SplashScreen(
        blink = { blink.value },
        settle = { settle.value },
        logoAlpha = { logoAlpha.value },
    )
}

@Composable
private fun SplashScreen(
    blink: () -> Float,
    settle: () -> Float,
    logoAlpha: () -> Float,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Proov.colors.neutral.n50),
    ) {
        Image(
            painter = painterResource(Res.drawable.img_mascot_background),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationY = size.height * BODY_DROP_FRACTION * settle() },
            contentScale = ContentScale.FillWidth,
            alignment = Alignment.TopCenter,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationY = -size.height * EYES_START_OFFSET_FRACTION * (1f - settle()) },
        ) {
            LogoWithEyes(blink = blink, settle = settle, logoAlpha = logoAlpha)
        }
    }
}

@Composable
private fun BoxScope.LogoWithEyes(
    blink: () -> Float,
    settle: () -> Float,
    logoAlpha: () -> Float,
) {
    Box(
        modifier = Modifier
            .align(BiasAlignment(0f, LOGO_CENTER_BIAS))
            .fillMaxWidth(LOGO_WIDTH_FRACTION)
            .graphicsLayer {
                val scale = EYES_START_SCALE + (1f - EYES_START_SCALE) * settle()
                transformOrigin = TransformOrigin(EYES_PIVOT_X, EYES_PIVOT_Y)
                scaleX = scale
                scaleY = scale
            },
    ) {
        Image(
            painter = painterResource(Res.drawable.img_mascot_eyes),
            contentDescription = null,
            modifier = Modifier
                .align(BiasAlignment(EYES_BIAS_X, EYES_BIAS_Y))
                .fillMaxWidth(EYES_WIDTH_FRACTION)
                .graphicsLayer {
                    val open = blink()
                    scaleX = 0.45f + 0.55f * open
                    scaleY = 0.3f + 0.7f * open
                    alpha = 1f - logoAlpha()
                },
            contentScale = ContentScale.FillWidth,
        )
    }
}

@Composable
@Preview
private fun SplashScreenPreview() {
    ProovTheme {
        SplashScreen(
            blink = { 1f },
            settle = { 1f },
            logoAlpha = { 1f },
        )
    }
}

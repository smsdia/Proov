package com.proov.proov.presentation.splash.impl

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import io.github.alexzhirkevich.compottie.LottieComposition
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.rememberLottieAnimatable
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter
import kotlinx.coroutines.delay
import proov.presentation.splash.impl.generated.resources.Res
import kotlin.time.Duration.Companion.milliseconds

private const val SPLASH_ANIMATION_PATH = "files/lottie_splash.json"

// 애니메이션이 끝난 뒤 마지막 장면을 잠시 보여주는 시간
private const val FINISH_DELAY_MILLIS = 300L

@Composable
internal fun SplashRoute(
    onFinished: () -> Unit,
) {
    val currentOnFinished by rememberUpdatedState(onFinished)
    val composition = rememberSplashComposition()
    val animatable = rememberLottieAnimatable()

    LaunchedEffect(composition) {
        val loaded = composition ?: return@LaunchedEffect
        animatable.animate(loaded)
        delay(FINISH_DELAY_MILLIS.milliseconds)
        currentOnFinished()
    }

    SplashScreen(
        composition = composition,
        progress = { animatable.value },
    )
}

@Composable
private fun rememberSplashComposition(): LottieComposition? {
    val composition by rememberLottieComposition {
        LottieCompositionSpec.JsonString(Res.readBytes(SPLASH_ANIMATION_PATH).decodeToString())
    }
    return composition
}

@Composable
private fun SplashScreen(
    composition: LottieComposition?,
    progress: () -> Float,
) {
    Image(
        painter = rememberLottiePainter(
            composition = composition,
            progress = progress,
        ),
        contentDescription = null,
        modifier = Modifier
            .fillMaxSize()
            .background(Proov.colors.neutral.n50),
        contentScale = ContentScale.Crop,
    )
}

@Composable
@Preview
private fun SplashScreenPreview() {
    ProovTheme {
        SplashScreen(
            composition = rememberSplashComposition(),
            progress = { 1f },
        )
    }
}

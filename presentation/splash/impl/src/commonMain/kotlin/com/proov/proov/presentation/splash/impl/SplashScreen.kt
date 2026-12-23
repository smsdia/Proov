package com.proov.proov.presentation.splash.impl

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import dev.zacsweers.metrox.viewmodel.metroViewModel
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
    navigateToHome: () -> Unit,
    navigateToLogin: () -> Unit,
    viewModel: SplashViewModel = metroViewModel(),
) {
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val composition = rememberSplashComposition()
    val animatable = rememberLottieAnimatable()
    var isAnimationFinished by remember { mutableStateOf(false) }

    LaunchedEffect(composition) {
        val loaded = composition ?: return@LaunchedEffect
        animatable.animate(loaded)
        delay(FINISH_DELAY_MILLIS.milliseconds)
        isAnimationFinished = true
    }

    // 애니메이션과 세션 확인이 모두 끝나야 이동한다
    val currentNavigateToHome by rememberUpdatedState(navigateToHome)
    val currentNavigateToLogin by rememberUpdatedState(navigateToLogin)
    LaunchedEffect(isAnimationFinished, destination) {
        if (!isAnimationFinished) return@LaunchedEffect
        when (destination) {
            SplashDestination.HOME -> currentNavigateToHome()
            SplashDestination.LOGIN -> currentNavigateToLogin()
            null -> Unit
        }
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

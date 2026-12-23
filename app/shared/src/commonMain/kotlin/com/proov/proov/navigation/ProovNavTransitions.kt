package com.proov.proov.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.navigation3.scene.Scene

/** 화면 전환 시간. 유리 탭 바가 전환 중 뒤 화면 캡처를 갱신하는 시간도 이 값을 따른다. */
internal const val NAV_TRANSITION_MILLIS = 700

/**
 * 모든 플랫폼이 같은 화면 전환을 쓰도록 하는 fade. Navigation3 기본값은 Android가 fade, iOS가 슬라이드라서
 * 지정하지 않으면 플랫폼마다 달라진다. 이동, 뒤로 가기, 제스처 뒤로 가기 모두 같은 fade를 쓴다.
 */
internal fun <T : Any> proovFadeTransition(): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform = {
    fadeIn(tween(NAV_TRANSITION_MILLIS)) togetherWith fadeOut(tween(NAV_TRANSITION_MILLIS))
}

/** 제스처 뒤로 가기용. 스와이프 가장자리와 관계없이 [proovFadeTransition]과 같다. */
internal fun <T : Any> proovPredictiveFadeTransition(): AnimatedContentTransitionScope<Scene<T>>.(
    Int,
) -> ContentTransform =
    {
        fadeIn(tween(NAV_TRANSITION_MILLIS)) togetherWith fadeOut(tween(NAV_TRANSITION_MILLIS))
    }

package com.proov.proov

import androidx.compose.ui.window.ComposeUIViewController
import com.proov.proov.data.auth.social.IosSocialLoginBridge
import com.proov.proov.ui.ProovRoot
import dev.zacsweers.metro.createGraphFactory
import platform.UIKit.UIViewController
import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.Platform

// MainViewController는 여러 번 호출될 수 있으므로 그래프는 처음 받은 통로로 한 번만 만든다
private var appGraph: IosAppGraph? = null

/** iOS 진입점. Swift가 카카오·Apple·Google SDK를 처리하는 [socialLoginBridge]를 넘긴다. */
@OptIn(ExperimentalNativeApi::class)
fun MainViewController(
    socialLoginBridge: IosSocialLoginBridge,
): UIViewController {
    val graph = appGraph ?: createGraphFactory<IosAppGraph.Factory>().create(socialLoginBridge).also { appGraph = it }
    return ComposeUIViewController(
        configure = { initLogging(isDebug = Platform.isDebugBinary) },
    ) { ProovRoot(graph) }
}

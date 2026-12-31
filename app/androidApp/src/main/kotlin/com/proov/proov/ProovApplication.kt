package com.proov.proov

import android.app.Application
import dev.zacsweers.metro.createGraphFactory

class ProovApplication : Application() {
    // 앱 시작과 함께 만들어 MainActivity 등 외부 진입점이 꺼내 쓴다
    lateinit var appGraph: AndroidAppGraph
        private set

    override fun onCreate() {
        super.onCreate()
        initLogging(isDebug = BuildConfig.DEBUG)
        appGraph = createGraphFactory<AndroidAppGraph.Factory>().create(this, BuildConfig.VERSION_NAME)
    }
}

package com.proov.proov.core.common.di

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import kotlin.time.Clock

/** 현재 시각이 필요한 클래스는 [Clock]을 주입받아 테스트에서 고정된 시각으로 바꿀 수 있게 한다. */
@BindingContainer
@ContributesTo(AppScope::class)
object ClockProvider {
    @Provides
    fun provideClock(): Clock = Clock.System
}

package com.proov.proov.presentation.home.impl.model.calendar

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.proov.proov.core.designsystem.theme.Proov

internal enum class ActivityLevel {
    FUTURE, // 미래 날짜 (아직 인증 x)
    NONE, // 인증 0건
    LEVEL_1, // 인증 1건
    LEVEL_2, // 인증 2건
    LEVEL_3, // 인증 3~4건
    LEVEL_4, // 인증 5
    ;

    @Composable
    fun containerColor(): Color = when (this) {
        FUTURE -> Proov.colors.neutral.n500
        NONE -> Proov.colors.neutral.n400
        LEVEL_1 -> Proov.colors.primary.green200
        LEVEL_2 -> Proov.colors.primary.green300
        LEVEL_3 -> Proov.colors.primary.green500
        LEVEL_4 -> Proov.colors.primary.green600
    }

    companion object {
        fun fromVerificationCount(
            count: Int,
            isFuture: Boolean = false,
        ): ActivityLevel = when {
            isFuture -> FUTURE
            count <= 0 -> NONE
            count == 1 -> LEVEL_1
            count == 2 -> LEVEL_2
            count in 3..4 -> LEVEL_3
            else -> LEVEL_4
        }
    }
}

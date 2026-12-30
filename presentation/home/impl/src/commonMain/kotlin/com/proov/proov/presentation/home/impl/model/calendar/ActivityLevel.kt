package com.proov.proov.presentation.home.impl.model.calendar

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.proov.proov.core.designsystem.theme.Proov

/** 캘린더 날짜의 달성률 단계. 0은 [NONE], 1~100은 25%p씩 네 단계이다. */
internal enum class ActivityLevel {
    FUTURE, // 오늘 이후
    NONE, // 0%
    LEVEL_1, // 1~25%
    LEVEL_2, // 26~50%
    LEVEL_3, // 51~75%
    LEVEL_4, // 76~100%
    ;

    /** 캘린더 표시 도형의 채움 색. */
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
        /** [rate](0~100)에 해당하는 단계. [isFuture]이면 달성률과 관계없이 [FUTURE]다. */
        fun fromAchievementRate(
            rate: Int,
            isFuture: Boolean = false,
        ): ActivityLevel = when {
            isFuture -> FUTURE
            rate <= 0 -> NONE
            rate <= 25 -> LEVEL_1
            rate <= 50 -> LEVEL_2
            rate <= 75 -> LEVEL_3
            else -> LEVEL_4
        }
    }
}

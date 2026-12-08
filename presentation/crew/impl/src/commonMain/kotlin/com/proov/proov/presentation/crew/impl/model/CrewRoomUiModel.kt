package com.proov.proov.presentation.crew.impl.model

import androidx.compose.runtime.Immutable

/** 모임 목록에 보여 줄 모임 한 건. [achievementRate]는 모임 평균 달성률(0~100)이다. */
@Immutable
internal data class CrewRoomUiModel(
    val roomId: String = "",
    val name: String = "",
    val info: String = "",
    val achievementRate: Int = 0,
)

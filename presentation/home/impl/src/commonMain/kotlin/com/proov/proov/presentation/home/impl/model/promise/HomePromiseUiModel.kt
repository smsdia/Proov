package com.proov.proov.presentation.home.impl.model.promise

import androidx.compose.runtime.Immutable
import com.proov.proov.domain.home.model.TodayPromise

/** 홈의 오늘 공약 한 줄. [crewName]은 제목 아래에 보이고, 누르면 [crewId]의 모임 상세로 간다. */
@Immutable
internal data class HomePromiseUiModel(
    val promiseId: String,
    val title: String,
    val crewId: String,
    val crewName: String,
    val isCompleted: Boolean,
)

/** 홈 공약 한 줄의 표시 모델. */
internal fun TodayPromise.toUiModel(): HomePromiseUiModel = HomePromiseUiModel(
    promiseId = promiseId,
    title = title,
    crewId = crewId,
    crewName = crewName,
    isCompleted = isCompleted,
)

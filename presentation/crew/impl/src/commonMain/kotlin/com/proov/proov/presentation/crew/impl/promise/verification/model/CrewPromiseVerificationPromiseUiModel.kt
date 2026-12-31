package com.proov.proov.presentation.crew.impl.promise.verification.model

import androidx.compose.runtime.Immutable

/**
 * 인증 화면 헤더가 그리는 인증 대상 공약.
 *
 * @property dailyGoalCount 하루에 인증해야 하는 횟수.
 * @property todayVerifiedCount 오늘 이미 인증한 횟수.
 */
@Immutable
internal data class CrewPromiseVerificationPromiseUiModel(
    val promiseName: String = "",
    val crewName: String = "",
    val dailyGoalCount: Int = 0,
    val todayVerifiedCount: Int = 0,
) {
    companion object {
        /** 미리보기에 쓰는 공약. */
        fun fake(): CrewPromiseVerificationPromiseUiModel = CrewPromiseVerificationPromiseUiModel(
            promiseName = "매일 30분 독서",
            crewName = "아침 독서 크루",
            dailyGoalCount = 2,
            todayVerifiedCount = 1,
        )
    }
}

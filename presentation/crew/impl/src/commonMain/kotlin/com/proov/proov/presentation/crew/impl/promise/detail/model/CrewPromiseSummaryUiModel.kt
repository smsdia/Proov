package com.proov.proov.presentation.crew.impl.promise.detail.model

import androidx.compose.runtime.Immutable
import com.proov.proov.domain.promise.model.PromiseSummary
import com.proov.proov.presentation.crew.impl.model.CrewEndedDate
import com.proov.proov.presentation.crew.impl.model.toEndedDate
import kotlinx.datetime.LocalDate

/**
 * 공약 상세 상단 카드가 그리는 요약.
 *
 * @property endedDate 종료된 공약의 종료일. 진행 중이면 `null`이고 이때 [progress]를 그린다.
 * @property progress 진행 중인 공약의 달성 현황. 종료된 공약이면 `null`이다.
 * @property remainingRevisionCount 남은 수정 횟수. 작성자가 아니면 `null`이다.
 */
@Immutable
internal data class CrewPromiseSummaryUiModel(
    val crewId: String,
    val crewName: String,
    val promiseName: String,
    val isMine: Boolean,
    val endedDate: CrewEndedDate?,
    val progress: CrewPromiseProgressUiModel?,
    val remainingRevisionCount: Int?,
)

/**
 * 진행 중인 공약의 달성 현황.
 *
 * @property achievementRate 공약 달성률(0~100).
 * @property verifiedCount 지금까지 인증한 횟수.
 * @property streakDays 오늘 또는 어제까지 이어진 연속 인증 일수.
 * @property goalCount 기간 전체의 목표 인증 횟수.
 */
@Immutable
internal data class CrewPromiseProgressUiModel(
    val achievementRate: Int,
    val verifiedCount: Int,
    val streakDays: Int,
    val goalCount: Int,
)

/** 상단 카드로 바꾼다. 종료일은 [today]와 같은 해면 연도를 생략한다. */
internal fun PromiseSummary.toUiModel(
    today: LocalDate,
): CrewPromiseSummaryUiModel = CrewPromiseSummaryUiModel(
    crewId = crewId,
    crewName = crewName,
    promiseName = title,
    isMine = isMine,
    endedDate = if (isEnded) endsOn.toEndedDate(today) else null,
    progress = progress?.let {
        CrewPromiseProgressUiModel(
            // 종료된 모임의 공약은 달성률이 없어 목록 카드와 같이 0으로 그린다
            achievementRate = it.achievementRate ?: 0,
            verifiedCount = it.verificationCount,
            streakDays = it.currentStreakDays,
            goalCount = it.targetVerificationCount,
        )
    },
    remainingRevisionCount = remainingRevisionCount,
)

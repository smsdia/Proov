package com.proov.proov.presentation.crew.impl.promise.detail.model

import androidx.compose.runtime.Immutable
import com.proov.proov.domain.promise.model.PromiseDetail
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseFrequency
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromisePeriod
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseVerifyMethod
import com.proov.proov.presentation.crew.impl.promise.input.model.toUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/**
 * 공약 상세 화면의 상세 정보 탭이 그리는 값.
 *
 * @property weeklyDays 일주일 중 인증할 날 수. 매일 공약은 7이다.
 * @property thisWeekAchievedDays 이번 주(월~일)에 하루 목표를 채운 날 수. 현재 상태 문구 `주 N일 중 M일 달성`의 M이다.
 * @property verifyMethods 선택지 순서대로 정렬한 인증 방식.
 * @property reminderTime 인증 알림 시간. 알림을 껐으면 `null`이다.
 */
@Immutable
internal data class CrewPromiseDetailInfoUiModel(
    val frequency: CrewPromiseFrequency,
    val weeklyDays: Int,
    val thisWeekAchievedDays: Int,
    val dailyCount: Int,
    val period: CrewPromisePeriod,
    val verifyMethods: ImmutableList<CrewPromiseVerifyMethod>,
    val reminderTime: LocalTime?,
) {
    companion object {
        /** 미리보기에 쓰는 상세 정보. */
        fun fake(): CrewPromiseDetailInfoUiModel = CrewPromiseDetailInfoUiModel(
            frequency = CrewPromiseFrequency.WEEKLY,
            weeklyDays = 3,
            thisWeekAchievedDays = 1,
            dailyCount = 1,
            period = CrewPromisePeriod(LocalDate(2026, 11, 9), LocalDate(2026, 12, 6)),
            verifyMethods = persistentListOf(CrewPromiseVerifyMethod.PHOTO),
            reminderTime = LocalTime(hour = 8, minute = 0),
        )
    }
}

/** 상세 정보 탭으로 바꾼다. 알림은 서버가 아니라 기기에 저장한 [reminderTime]을 쓴다. */
internal fun PromiseDetail.toInfoUiModel(
    reminderTime: LocalTime?,
): CrewPromiseDetailInfoUiModel = CrewPromiseDetailInfoUiModel(
    frequency = CrewPromiseFrequency.from(weeklyTargetDays, dailyTargetCount),
    weeklyDays = weeklyTargetDays,
    thisWeekAchievedDays = thisWeekAchievedDays,
    dailyCount = dailyTargetCount,
    period = CrewPromisePeriod(startsOn, endsOn),
    verifyMethods = CrewPromiseVerifyMethod.entries
        .filter { method -> verificationMethods.any { it.toUiModel() == method } }
        .toImmutableList(),
    reminderTime = reminderTime,
)

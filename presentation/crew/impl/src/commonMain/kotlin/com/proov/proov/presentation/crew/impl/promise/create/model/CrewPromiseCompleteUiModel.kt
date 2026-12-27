package com.proov.proov.presentation.crew.impl.promise.create.model

import androidx.compose.runtime.Immutable
import com.proov.proov.domain.promise.model.SavedPromise
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseFrequency
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromisePeriod
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseVerifyMethod
import com.proov.proov.presentation.crew.impl.promise.input.model.toUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalTime

/**
 * 공약 생성 완료 화면의 요약 카드가 그리는 값. 시작 버튼으로 공약이 확정된 뒤에만 만든다.
 *
 * @property period 시작 버튼을 누른 시점에 확정된 기간.
 * @property verifyMethods 선택지 순서대로 정렬한 인증 방식.
 * @property reminderTime 인증 알림 시간. 알림을 껐으면 `null`이다.
 */
@Immutable
internal data class CrewPromiseCompleteUiModel(
    val title: String,
    val crewName: String,
    val frequency: CrewPromiseFrequency,
    val weeklyDays: Int,
    val dailyCount: Int,
    val period: CrewPromisePeriod,
    val verifyMethods: ImmutableList<CrewPromiseVerifyMethod>,
    val reminderTime: LocalTime?,
)

/** 서버가 저장한 공약으로 완료 요약을 만든다. 알림은 기기에만 저장하므로 화면에서 고른 [reminderTime]을 받는다. */
internal fun SavedPromise.toCompleteUiModel(
    reminderTime: LocalTime?,
): CrewPromiseCompleteUiModel = CrewPromiseCompleteUiModel(
    title = title,
    crewName = crewName,
    frequency = CrewPromiseFrequency.from(weeklyTargetDays, dailyTargetCount),
    weeklyDays = weeklyTargetDays,
    dailyCount = dailyTargetCount,
    period = CrewPromisePeriod(start = startsOn, end = endsOn),
    verifyMethods = CrewPromiseVerifyMethod.entries
        .filter { method -> verificationMethods.any { it.toUiModel() == method } }
        .toImmutableList(),
    reminderTime = reminderTime,
)

package com.proov.proov.presentation.crew.impl.promise.input.util

import androidx.compose.runtime.Composable
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseFrequency
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromisePeriod
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseVerifyMethod
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_frequency_daily
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_frequency_weekly
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_frequency_weekly_daily
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_frequency_daily
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_frequency_weekly
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_frequency_weekly_daily
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_period_range
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_reminder_off
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_verify_separator

/** 인증 주기를 `하루 2회`, `주 3일`, `주 3일 하루 2회` 형식으로 만든다. 완료 화면과 공약 상세 화면이 함께 쓴다. */
@Composable
internal fun crewPromiseFrequencyText(
    frequency: CrewPromiseFrequency,
    weeklyDays: Int,
    dailyCount: Int,
): String = when (frequency) {
    CrewPromiseFrequency.DAILY -> stringResource(Res.string.crew_promise_complete_frequency_daily, dailyCount)
    CrewPromiseFrequency.WEEKLY -> stringResource(Res.string.crew_promise_complete_frequency_weekly, weeklyDays)
    CrewPromiseFrequency.WEEKLY_DAILY ->
        stringResource(Res.string.crew_promise_complete_frequency_weekly_daily, weeklyDays, dailyCount)
}

/** 공약 기간을 `11월 9일(월) ~ 12월 6일(일)` 형식으로 만든다. */
@Composable
internal fun crewPromisePeriodText(
    period: CrewPromisePeriod,
): String = stringResource(
    Res.string.crew_promise_complete_period_range,
    period.start.toMonthDayText(),
    period.end.toMonthDayText(),
)

/** 인증 방식을 선택지 순서 그대로 쉼표로 이어 붙인다. */
@Composable
internal fun crewPromiseVerifyMethodText(
    methods: List<CrewPromiseVerifyMethod>,
): String {
    val separator = stringResource(Res.string.crew_promise_complete_verify_separator)
    return methods.map { stringResource(it.label) }.joinToString(separator)
}

/** 인증 알림 시간. 알림을 껐으면([time]이 `null`) 꺼짐 문구를 돌려준다. */
@Composable
internal fun crewPromiseReminderText(
    time: LocalTime?,
): String = time?.toReminderTimeText() ?: stringResource(Res.string.crew_promise_complete_reminder_off)

/** 모임 상세 공약 카드의 인증 주기를 `매일 하루 2회 인증`, `주 3일 인증`, `주 3일 하루 2회 인증` 형식으로 만든다. */
@Composable
internal fun crewPromiseCardFrequencyText(
    frequency: CrewPromiseFrequency,
    weeklyDays: Int,
    dailyCount: Int,
): String = when (frequency) {
    CrewPromiseFrequency.DAILY -> stringResource(Res.string.crew_detail_promise_frequency_daily, dailyCount)
    CrewPromiseFrequency.WEEKLY -> stringResource(Res.string.crew_detail_promise_frequency_weekly, weeklyDays)
    CrewPromiseFrequency.WEEKLY_DAILY ->
        stringResource(Res.string.crew_detail_promise_frequency_weekly_daily, weeklyDays, dailyCount)
}

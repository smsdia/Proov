package com.proov.proov.presentation.crew.impl.promise.create.util

import androidx.compose.runtime.Composable
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_date
import proov.presentation.crew.impl.generated.resources.crew_promise_input_date
import proov.presentation.crew.impl.generated.resources.crew_promise_time
import proov.presentation.crew.impl.generated.resources.crew_promise_time_am
import proov.presentation.crew.impl.generated.resources.crew_promise_time_pm
import proov.presentation.crew.impl.generated.resources.crew_promise_weekday_fri
import proov.presentation.crew.impl.generated.resources.crew_promise_weekday_mon
import proov.presentation.crew.impl.generated.resources.crew_promise_weekday_sat
import proov.presentation.crew.impl.generated.resources.crew_promise_weekday_sun
import proov.presentation.crew.impl.generated.resources.crew_promise_weekday_thu
import proov.presentation.crew.impl.generated.resources.crew_promise_weekday_tue
import proov.presentation.crew.impl.generated.resources.crew_promise_weekday_wed

/** 공약 입력 화면의 기간 상자에 쓰는 `11.09 (월)` 형식의 날짜. */
@Composable
internal fun LocalDate.toShortDateText(): String = stringResource(
    Res.string.crew_promise_input_date,
    (month.ordinal + 1).toString().padStart(2, '0'),
    day.toString().padStart(2, '0'),
    stringResource(dayOfWeek.label),
)

/** 공약 완료 화면의 요약 카드에 쓰는 `11월 9일(월)` 형식의 날짜. */
@Composable
internal fun LocalDate.toMonthDayText(): String = stringResource(
    Res.string.crew_promise_complete_date,
    month.ordinal + 1,
    day,
    stringResource(dayOfWeek.label),
)

/** `오전 8:00`처럼 오전/오후와 12시간제로 보여 주는 알림 시간. */
@Composable
internal fun LocalTime.toReminderTimeText(): String = stringResource(
    Res.string.crew_promise_time,
    stringResource(if (hour < 12) Res.string.crew_promise_time_am else Res.string.crew_promise_time_pm),
    if (hour % 12 == 0) 12 else hour % 12,
    minute.toString().padStart(2, '0'),
)

private val DayOfWeek.label: StringResource
    get() = when (this) {
        DayOfWeek.MONDAY -> Res.string.crew_promise_weekday_mon
        DayOfWeek.TUESDAY -> Res.string.crew_promise_weekday_tue
        DayOfWeek.WEDNESDAY -> Res.string.crew_promise_weekday_wed
        DayOfWeek.THURSDAY -> Res.string.crew_promise_weekday_thu
        DayOfWeek.FRIDAY -> Res.string.crew_promise_weekday_fri
        DayOfWeek.SATURDAY -> Res.string.crew_promise_weekday_sat
        DayOfWeek.SUNDAY -> Res.string.crew_promise_weekday_sun
    }

package com.proov.proov.presentation.crew.impl.promise.input.model

import androidx.compose.runtime.Immutable
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus

/**
 * 공약 기간. 시간과 시간대 없이 날짜만 가지므로 어느 나라에서 봐도 같은 날짜는 같은 요일이다.
 *
 * @property start 시작일(포함).
 * @property end 종료일(포함).
 * @property firstWeekShifted 첫 주 보정으로 시작일이 다음 주 월요일로 밀렸는지 여부.
 */
@Immutable
internal data class CrewPromisePeriod(
    val start: LocalDate,
    val end: LocalDate,
    val firstWeekShifted: Boolean = false,
) {
    /** 시작일과 종료일을 모두 센 공약 일수. */
    val days: Int
        get() = start.daysUntil(end) + 1
}

/** 기간 입력이 지켜야 할 조건을 어긴 경우. */
internal enum class CrewPromisePeriodError {
    /** 하루 n회 공약이 3일보다 짧다. */
    TOO_SHORT_DAILY,

    /** 주 단위 공약이 7일보다 짧다. */
    TOO_SHORT_WEEKLY,

    /** 시작일이 오늘 이전이거나 오늘부터 30일 이후다. */
    START_OUT_OF_RANGE,

    /** 시작일을 포함해 84일(12주)을 넘는다. */
    TOO_LONG,
}

/** 공약 기간의 계산과 검증 규칙. 오늘 날짜는 호출하는 쪽이 넘겨 항상 같은 입력에 같은 결과가 나오게 한다. */
internal object CrewPromisePeriodPolicy {
    private const val DAYS_PER_WEEK = 7
    private const val MIN_DAILY_DAYS = 3
    private const val MAX_START_AFTER_TODAY = 30
    private const val MAX_DAYS = 84

    /**
     * 오늘부터 [weeks]주 동안의 기간. 종료일은 `시작일 + 7 × weeks - 1일`이다.
     *
     * @param weeklyDays 주 n일 공약의 주당 인증일 수. 하루 n회 공약이면 `null`이다.
     * 첫 주에 남은 날(시작일 포함)이 이 값보다 적으면 시작일을 다음 주 월요일로 미루고 기간은 그대로 둔다.
     */
    fun fromWeeks(
        today: LocalDate,
        weeks: Int,
        weeklyDays: Int? = null,
    ): CrewPromisePeriod {
        val length = DAYS_PER_WEEK * weeks
        val remainingInWeek = DAYS_PER_WEEK - today.dayOfWeek.ordinal
        val shifted = weeklyDays != null && remainingInWeek < weeklyDays
        val start = if (shifted) today.plus(DatePeriod(days = remainingInWeek)) else today
        return CrewPromisePeriod(start, start.plus(DatePeriod(days = length - 1)), shifted)
    }

    /** 수정 화면에서 처음 저장된 [start]부터 [weeks]주 동안의 기간. 시작일을 옮기지 않고 첫 주 보정도 다시 하지 않는다. */
    fun fromFixedStart(
        start: LocalDate,
        weeks: Int,
    ): CrewPromisePeriod = CrewPromisePeriod(start, start.plus(DatePeriod(days = DAYS_PER_WEEK * weeks - 1)))

    /**
     * 수정할 [period]가 위반한 조건. 모두 지키면 `null`이다. 시작일은 처음 저장된 값이라 범위를 보지 않는다.
     *
     * @param isWeekly 주 n일 계열 인증 주기인지 여부.
     */
    fun validateEdit(
        period: CrewPromisePeriod,
        isWeekly: Boolean,
    ): CrewPromisePeriodError? = when {
        period.days > MAX_DAYS -> CrewPromisePeriodError.TOO_LONG
        isWeekly && period.days < DAYS_PER_WEEK -> CrewPromisePeriodError.TOO_SHORT_WEEKLY
        !isWeekly && period.days < MIN_DAILY_DAYS -> CrewPromisePeriodError.TOO_SHORT_DAILY
        else -> null
    }

    /**
     * 직접 고른 기간이 [today]보다 과거가 되었으면 기간 일수를 유지한 채 시작일을 오늘로 당긴다.
     * 자정이 지나 고른 시작일이 지난 날짜가 된 경우를 위한 보정이다.
     */
    fun clampToToday(
        today: LocalDate,
        period: CrewPromisePeriod,
    ): CrewPromisePeriod {
        if (period.start >= today) return period
        return period.copy(start = today, end = today.plus(DatePeriod(days = period.days - 1)))
    }

    /**
     * [period]가 위반한 조건. 모두 지키면 `null`이다.
     *
     * @param isWeekly 주 n일 계열 인증 주기인지 여부.
     */
    fun validate(
        today: LocalDate,
        period: CrewPromisePeriod,
        isWeekly: Boolean,
    ): CrewPromisePeriodError? = when {
        period.start < today || today.daysUntil(period.start) > MAX_START_AFTER_TODAY ->
            CrewPromisePeriodError.START_OUT_OF_RANGE
        period.days > MAX_DAYS -> CrewPromisePeriodError.TOO_LONG
        isWeekly && period.days < DAYS_PER_WEEK -> CrewPromisePeriodError.TOO_SHORT_WEEKLY
        !isWeekly && period.days < MIN_DAILY_DAYS -> CrewPromisePeriodError.TOO_SHORT_DAILY
        else -> null
    }
}

package com.proov.proov.presentation.crew.impl.promise.input.model

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import com.proov.proov.core.common.util.NameLengthRule
import com.proov.proov.core.common.util.TextLengthError
import com.proov.proov.core.common.util.normalizeName
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.StringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_input_frequency_daily
import proov.presentation.crew.impl.generated.resources.crew_promise_input_frequency_weekly
import proov.presentation.crew.impl.generated.resources.crew_promise_input_frequency_weekly_daily
import proov.presentation.crew.impl.generated.resources.crew_promise_input_period_1_week
import proov.presentation.crew.impl.generated.resources.crew_promise_input_period_2_weeks
import proov.presentation.crew.impl.generated.resources.crew_promise_input_period_4_weeks
import proov.presentation.crew.impl.generated.resources.crew_promise_input_period_8_weeks
import proov.presentation.crew.impl.generated.resources.crew_promise_input_period_custom
import proov.presentation.crew.impl.generated.resources.crew_promise_input_verify_photo
import proov.presentation.crew.impl.generated.resources.crew_promise_input_verify_text
import kotlin.time.Clock

internal const val PROMISE_DAILY_COUNT_MIN = 1

// TODO: 하루 인증 횟수의 상한이 기획서에 없어 임시로 둔 값. 기획 확정 후 교체
internal const val PROMISE_DAILY_COUNT_MAX = 10

internal const val PROMISE_WEEKLY_DAYS_MIN = 1

/** 주 n일의 n으로 둘 수 있는 최댓값. 7일을 고르면 매일 인증과 같으므로 [CrewPromiseFrequency.DAILY]로 바뀐다. */
internal const val PROMISE_WEEKLY_DAYS_MAX = 6

/** 인증 주기를 나누는 세 가지 방식. [label]은 선택 칩에 쓰는 이름이다. */
internal enum class CrewPromiseFrequency(val label: StringResource) {
    /** 매일 하루에 n번 인증한다. */
    DAILY(Res.string.crew_promise_input_frequency_daily),

    /** 일주일(월~일) 중 n일, 그날은 한 번 인증한다. */
    WEEKLY(Res.string.crew_promise_input_frequency_weekly),

    /** 일주일(월~일) 중 n일, 그날마다 m번 인증한다. */
    WEEKLY_DAILY(Res.string.crew_promise_input_frequency_weekly_daily),
    ;

    /** 화면의 주 n일 [weeklyDays]와 하루 n회 [dailyCount]를 서버에 보낼 목표로 바꾼다. [from]의 반대 방향이다. */
    fun toTargets(
        weeklyDays: Int,
        dailyCount: Int,
    ): CrewPromiseTargets = when (this) {
        DAILY -> CrewPromiseTargets(weeklyTargetDays = PROMISE_WEEKLY_DAYS_MAX + 1, dailyTargetCount = dailyCount)
        WEEKLY -> CrewPromiseTargets(weeklyTargetDays = weeklyDays, dailyTargetCount = PROMISE_DAILY_COUNT_MIN)
        WEEKLY_DAILY -> CrewPromiseTargets(weeklyTargetDays = weeklyDays, dailyTargetCount = dailyCount)
    }

    companion object {
        /** 서버의 주간 인증일 수와 하루 인증 횟수로 주기를 되짚는다. 주 7일은 매일 인증이다. [toTargets]의 반대 방향이다. */
        fun from(
            weeklyDays: Int,
            dailyCount: Int,
        ): CrewPromiseFrequency = when {
            weeklyDays > PROMISE_WEEKLY_DAYS_MAX -> DAILY
            dailyCount <= 1 -> WEEKLY
            else -> WEEKLY_DAILY
        }
    }
}

/** 서버가 받는 공약 목표. [weeklyTargetDays]가 7이면 매일 인증이다. */
internal data class CrewPromiseTargets(val weeklyTargetDays: Int, val dailyTargetCount: Int)

/** 공약 기간 카드. [weeks]가 `null`이면 사용자가 날짜를 직접 고르는 카드다. */
internal enum class CrewPromisePeriodOption(val weeks: Int?, val label: StringResource) {
    ONE_WEEK(1, Res.string.crew_promise_input_period_1_week),
    TWO_WEEKS(2, Res.string.crew_promise_input_period_2_weeks),
    FOUR_WEEKS(4, Res.string.crew_promise_input_period_4_weeks),
    EIGHT_WEEKS(8, Res.string.crew_promise_input_period_8_weeks),
    CUSTOM(null, Res.string.crew_promise_input_period_custom),
}

/** 공약 인증 방식. 하나 이상 골라야 한다. */
internal enum class CrewPromiseVerifyMethod(val label: StringResource) {
    PHOTO(Res.string.crew_promise_input_verify_photo),
    TEXT(Res.string.crew_promise_input_verify_text),
}

/** 오늘 날짜를 기기의 시간대 기준으로 구한다. 시간이 없는 [LocalDate]이므로 서버와 날짜 자체로 주고받는다. */
internal fun currentLocalDate(): LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())

/**
 * [CrewPromiseInputUiModel.startPromise]를 누른 시점에 확정된 값.
 *
 * @property period 서버로 보낼 기간. 버튼을 누른 시점의 날짜로 다시 계산한 값이다.
 */
internal data class CrewPromiseStarted(val period: CrewPromisePeriod)

/**
 * STEP2(공약 상세) 본문이 그리는 값.
 *
 * @property today 기간 계산의 기준 날짜. 화면 진입, 복귀, 시작 버튼 시점에 바꿔 준다.
 * @property weeklyDays 주 n일의 n. [PROMISE_WEEKLY_DAYS_MAX] 이하만 보관한다.
 * @property dailyCount 하루 n회 또는 주 n일 하루 m회의 횟수.
 * @property customPeriod 직접 선택한 기간. 선택 전이면 `null`이다.
 * @property fixedStart 수정 화면에서 처음 저장된 시작일. 있으면 기간을 이 날부터 계산하고 오늘로 옮기지 않는다.
 * 생성 화면은 `null`이다.
 * @property savedEnd 수정 화면에서 저장된 종료일. 지난 날짜여도 그대로 다시 보낼 수 있어 이 날로 끝나는 카드는 끄지 않는다.
 * @property started 시작 버튼으로 확정된 값. 완료 화면이 읽는다.
 */
@Stable
internal data class CrewPromiseInputUiModel(
    val today: LocalDate = currentLocalDate(),
    val title: TextFieldState = TextFieldState(),
    val frequency: CrewPromiseFrequency = CrewPromiseFrequency.DAILY,
    val weeklyDays: Int = PROMISE_WEEKLY_DAYS_MIN,
    val dailyCount: Int = PROMISE_DAILY_COUNT_MIN,
    val periodOption: CrewPromisePeriodOption = CrewPromisePeriodOption.FOUR_WEEKS,
    val customPeriod: CrewPromisePeriod? = null,
    val fixedStart: LocalDate? = null,
    val savedEnd: LocalDate? = null,
    // TODO: 사진 업로드 API 배포 후 사진 인증을 열면서 기본값을 기획에 맞춰 다시 정한다
    val verifyMethods: ImmutableSet<CrewPromiseVerifyMethod> = persistentSetOf(CrewPromiseVerifyMethod.TEXT),
    val isReminderEnabled: Boolean = true,
    val reminderTime: LocalTime = LocalTime(hour = 8, minute = 0),
    val started: CrewPromiseStarted? = null,
) {
    val isWeekly: Boolean
        get() = frequency != CrewPromiseFrequency.DAILY

    /** 첫 주 보정과 선택 범위를 반영해 지금 화면에 보여 줄 기간. */
    val period: CrewPromisePeriod
        get() {
            val weeks = periodOption.weeks
            if (fixedStart != null) {
                return when {
                    weeks != null -> CrewPromisePeriodPolicy.fromFixedStart(fixedStart, weeks)
                    customPeriod != null -> customPeriod
                    savedEnd != null -> CrewPromisePeriod(fixedStart, savedEnd)
                    else -> CrewPromisePeriodPolicy.fromFixedStart(fixedStart, weeks = 4)
                }
            }
            val weeklyArg = if (isWeekly) weeklyDays else null
            return when {
                weeks != null -> CrewPromisePeriodPolicy.fromWeeks(today, weeks, weeklyArg)
                customPeriod != null -> CrewPromisePeriodPolicy.clampToToday(today, customPeriod)
                else -> CrewPromisePeriodPolicy.fromWeeks(today, weeks = 4, weeklyDays = weeklyArg)
            }
        }

    val normalizedTitle: String
        get() = normalizeName(title.text)

    /** 입력이 있을 때만 오류로 본다. 처음부터 빈 칸에 오류를 보이지 않기 위해서다. */
    val titleError: TextLengthError?
        get() = if (title.text.isEmpty()) null else NameLengthRule.validate(normalizedTitle)

    val periodError: CrewPromisePeriodError?
        get() = if (fixedStart != null) {
            CrewPromisePeriodPolicy.validateEdit(period, isWeekly)
        } else {
            CrewPromisePeriodPolicy.validate(today, period, isWeekly)
        }

    /**
     * 기간 카드 [option]을 고를 수 있는지 여부. 수정 화면에서는 종료일이 오늘보다 과거가 되는 카드를 끈다.
     * 저장된 종료일로 끝나는 카드는 그대로 다시 보낼 수 있어 켜 둔다.
     */
    fun isPeriodOptionEnabled(
        option: CrewPromisePeriodOption,
    ): Boolean {
        val weeks = option.weeks
        if (fixedStart == null || weeks == null) return true
        val end = CrewPromisePeriodPolicy.fromFixedStart(fixedStart, weeks).end
        return end >= today || end == savedEnd
    }

    val isVerifyMethodError: Boolean
        get() = verifyMethods.isEmpty()

    /** 제목, 기간, 인증 방식이 모두 조건을 지킬 때 시작 버튼을 켠다. */
    val isStartEnabled: Boolean
        get() = NameLengthRule.validate(normalizedTitle) == null && periodError == null && !isVerifyMethodError

    /** 주 n일 계열에서 n=7을 고르면 매일 인증과 같으므로 하루 n회로 바꾼다. 주 n일은 하루 1회로, 주 n일 하루 m회는 m회로 옮긴다. */
    fun withWeeklyDays(
        days: Int,
    ): CrewPromiseInputUiModel {
        if (days < PROMISE_WEEKLY_DAYS_MAX + 1) {
            return copy(weeklyDays = days.coerceAtLeast(PROMISE_WEEKLY_DAYS_MIN))
        }
        val count = if (frequency == CrewPromiseFrequency.WEEKLY_DAILY) dailyCount else PROMISE_DAILY_COUNT_MIN
        return copy(
            frequency = CrewPromiseFrequency.DAILY,
            weeklyDays = PROMISE_WEEKLY_DAYS_MAX,
            dailyCount = count,
        )
    }

    /**
     * 시작 버튼을 눌러 [today]로 기간을 다시 계산해 확정한다. 직접 선택한 기간이 과거가 된 경우도 같은 규칙으로 오늘에 맞춰진다.
     * 화면에 보이던 기간과 달라졌는지는 서버가 저장한 날짜와 비교해 ViewModel이 판단한다.
     */
    fun startPromise(
        today: LocalDate,
    ): CrewPromiseInputUiModel {
        val refreshed = copy(today = today)
        if (!refreshed.isStartEnabled) return refreshed
        return refreshed.copy(started = CrewPromiseStarted(refreshed.period))
    }
}

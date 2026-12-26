package com.proov.proov.presentation.crew.impl.promise.input.model

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import com.proov.proov.core.common.util.NameLengthError
import com.proov.proov.core.common.util.normalizeName
import com.proov.proov.core.common.util.validateNameLength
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

    companion object {
        /** 서버의 주간 인증일 수와 하루 인증 횟수로 주기를 되짚는다. 주 7일은 매일 인증이다. */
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
 * @property periodChanged 화면에 보이던 기간과 달라졌는지 여부. `true`이면 완료 화면에서 안내한다.
 */
internal data class CrewPromiseStarted(val period: CrewPromisePeriod, val periodChanged: Boolean)

/**
 * STEP2(공약 상세) 본문이 그리는 값.
 *
 * @property today 기간 계산의 기준 날짜. 화면 진입, 복귀, 시작 버튼 시점에 바꿔 준다.
 * @property weeklyDays 주 n일의 n. [PROMISE_WEEKLY_DAYS_MAX] 이하만 보관한다.
 * @property dailyCount 하루 n회 또는 주 n일 하루 m회의 횟수.
 * @property customPeriod 직접 선택한 기간. 선택 전이면 `null`이다.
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
    val verifyMethods: ImmutableSet<CrewPromiseVerifyMethod> = persistentSetOf(CrewPromiseVerifyMethod.PHOTO),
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
    val titleError: NameLengthError?
        get() = if (title.text.isEmpty()) null else validateNameLength(normalizedTitle)

    val periodError: CrewPromisePeriodError?
        get() = CrewPromisePeriodPolicy.validate(today, period, isWeekly)

    val isVerifyMethodError: Boolean
        get() = verifyMethods.isEmpty()

    /** 제목, 기간, 인증 방식이 모두 조건을 지킬 때 시작 버튼을 켠다. */
    val isStartEnabled: Boolean
        get() = validateNameLength(normalizedTitle) == null && periodError == null && !isVerifyMethodError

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
     * 시작 버튼을 눌러 기간을 확정한다. [today]로 기간을 다시 계산해 화면에 보이던 [period]와 달라졌는지도 함께 남긴다.
     * 직접 선택한 기간이 과거가 된 경우도 같은 규칙으로 오늘에 맞춰진다.
     */
    fun startPromise(
        today: LocalDate,
    ): CrewPromiseInputUiModel {
        val shown = period
        val refreshed = copy(today = today)
        if (!refreshed.isStartEnabled) return refreshed
        val confirmed = refreshed.period
        return refreshed.copy(started = CrewPromiseStarted(confirmed, periodChanged = confirmed != shown))
    }
}

package com.proov.proov.presentation.crew.impl.promise.create.step

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.common.util.NameInputTransformation
import com.proov.proov.core.common.util.NameLengthError
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonAppearance
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.component.textfield.ProovTextField
import com.proov.proov.core.designsystem.component.toggle.ProovSwitch
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.component.CrewInfoItem
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseFrequency
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseInputUiModel
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromisePeriodError
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromisePeriodOption
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseSelectCrewUiModel
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseVerifyMethod
import com.proov.proov.presentation.crew.impl.promise.create.model.PROMISE_DAILY_COUNT_MAX
import com.proov.proov.presentation.crew.impl.promise.create.model.PROMISE_DAILY_COUNT_MIN
import com.proov.proov.presentation.crew.impl.promise.create.model.PROMISE_WEEKLY_DAYS_MAX
import com.proov.proov.presentation.crew.impl.promise.create.model.PROMISE_WEEKLY_DAYS_MIN
import com.proov.proov.presentation.crew.impl.promise.create.step.component.CrewPromiseStepper
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_input_crew_change
import proov.presentation.crew.impl.generated.resources.crew_promise_input_daily_prefix
import proov.presentation.crew.impl.generated.resources.crew_promise_input_daily_suffix
import proov.presentation.crew.impl.generated.resources.crew_promise_input_date
import proov.presentation.crew.impl.generated.resources.crew_promise_input_first_week_shifted
import proov.presentation.crew.impl.generated.resources.crew_promise_input_frequency_daily
import proov.presentation.crew.impl.generated.resources.crew_promise_input_frequency_section
import proov.presentation.crew.impl.generated.resources.crew_promise_input_frequency_weekly
import proov.presentation.crew.impl.generated.resources.crew_promise_input_frequency_weekly_daily
import proov.presentation.crew.impl.generated.resources.crew_promise_input_period_1_week
import proov.presentation.crew.impl.generated.resources.crew_promise_input_period_2_weeks
import proov.presentation.crew.impl.generated.resources.crew_promise_input_period_4_weeks
import proov.presentation.crew.impl.generated.resources.crew_promise_input_period_8_weeks
import proov.presentation.crew.impl.generated.resources.crew_promise_input_period_custom
import proov.presentation.crew.impl.generated.resources.crew_promise_input_period_range
import proov.presentation.crew.impl.generated.resources.crew_promise_input_period_section
import proov.presentation.crew.impl.generated.resources.crew_promise_input_period_too_short_daily_error
import proov.presentation.crew.impl.generated.resources.crew_promise_input_period_too_short_weekly_error
import proov.presentation.crew.impl.generated.resources.crew_promise_input_reminder_section
import proov.presentation.crew.impl.generated.resources.crew_promise_input_start
import proov.presentation.crew.impl.generated.resources.crew_promise_input_time
import proov.presentation.crew.impl.generated.resources.crew_promise_input_time_am
import proov.presentation.crew.impl.generated.resources.crew_promise_input_time_pm
import proov.presentation.crew.impl.generated.resources.crew_promise_input_title_count
import proov.presentation.crew.impl.generated.resources.crew_promise_input_title_placeholder
import proov.presentation.crew.impl.generated.resources.crew_promise_input_title_section
import proov.presentation.crew.impl.generated.resources.crew_promise_input_title_too_long_error
import proov.presentation.crew.impl.generated.resources.crew_promise_input_title_too_short_error
import proov.presentation.crew.impl.generated.resources.crew_promise_input_verify_error
import proov.presentation.crew.impl.generated.resources.crew_promise_input_verify_photo
import proov.presentation.crew.impl.generated.resources.crew_promise_input_verify_section
import proov.presentation.crew.impl.generated.resources.crew_promise_input_verify_text
import proov.presentation.crew.impl.generated.resources.crew_promise_input_weekday_fri
import proov.presentation.crew.impl.generated.resources.crew_promise_input_weekday_mon
import proov.presentation.crew.impl.generated.resources.crew_promise_input_weekday_sat
import proov.presentation.crew.impl.generated.resources.crew_promise_input_weekday_sun
import proov.presentation.crew.impl.generated.resources.crew_promise_input_weekday_thu
import proov.presentation.crew.impl.generated.resources.crew_promise_input_weekday_tue
import proov.presentation.crew.impl.generated.resources.crew_promise_input_weekday_wed
import proov.presentation.crew.impl.generated.resources.crew_promise_input_weekly_prefix
import proov.presentation.crew.impl.generated.resources.crew_promise_input_weekly_suffix

private val HorizontalPadding = 20.dp
private val FieldShape = RoundedCornerShape(12.dp)

/**
 * 공약 내용을 정하는 STEP2 본문. 입력이 모두 조건을 지키면 [onStartClick] 버튼이 켜진다.
 *
 * @param crew STEP1에서 고른 모임. 상단에 보여 주고 [onCrewChangeClick]으로 다시 고르게 한다.
 */
@Composable
internal fun CrewPromiseInputContent(
    crew: CrewPromiseSelectCrewUiModel?,
    input: CrewPromiseInputUiModel,
    onCrewChangeClick: () -> Unit,
    onFrequencyClick: (CrewPromiseFrequency) -> Unit,
    onWeeklyDaysChange: (Int) -> Unit,
    onDailyCountChange: (Int) -> Unit,
    onPeriodOptionClick: (CrewPromisePeriodOption) -> Unit,
    onVerifyMethodClick: (CrewPromiseVerifyMethod) -> Unit,
    onReminderToggle: (Boolean) -> Unit,
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.imePadding()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = HorizontalPadding)
                .padding(top = 10.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            if (crew != null) {
                CrewRow(crew = crew, onChangeClick = onCrewChangeClick)
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                TitleSection(
                    title = input.title,
                    normalizedLength = input.normalizedTitle.length,
                    error = input.titleError,
                )
                FrequencySection(
                    input = input,
                    onFrequencyClick = onFrequencyClick,
                    onWeeklyDaysChange = onWeeklyDaysChange,
                    onDailyCountChange = onDailyCountChange,
                )
                PeriodSection(input = input, onOptionClick = onPeriodOptionClick)
                VerifySection(input = input, onMethodClick = onVerifyMethodClick)
                ReminderSection(input = input, onToggle = onReminderToggle)
            }
        }

        ProovButton(
            text = stringResource(Res.string.crew_promise_input_start),
            onClick = onStartClick,
            modifier = Modifier
                .navigationBarsPadding()
                .fillMaxWidth()
                .padding(horizontal = HorizontalPadding, vertical = 16.dp),
            size = ProovButtonSize.Large,
            enabled = input.isStartEnabled,
        )
    }
}

@Composable
private fun CrewRow(
    crew: CrewPromiseSelectCrewUiModel,
    onChangeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CrewInfoItem(
        imageUrl = crew.imageUrl,
        name = crew.name,
        description = null,
        modifier = modifier
            .background(Proov.colors.neutral.n0, FieldShape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        trailing = {
            ProovButton(
                text = stringResource(Res.string.crew_promise_input_crew_change),
                onClick = onChangeClick,
                appearance = ProovButtonAppearance.Tonal,
            )
        },
    )
}

@Composable
private fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = Proov.typography.label.l16,
        color = Proov.colors.neutral.n700,
        modifier = modifier,
    )
}

@Composable
private fun TitleSection(
    title: TextFieldState,
    normalizedLength: Int,
    error: NameLengthError?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(Res.string.crew_promise_input_title_section))

        ProovTextField(
            state = title,
            placeholder = stringResource(Res.string.crew_promise_input_title_placeholder),
            isError = error != null,
            inputTransformation = NameInputTransformation,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Text(
                text = error?.let { stringResource(it.messageRes()) }.orEmpty(),
                style = Proov.typography.body.b14,
                color = Proov.colors.system.danger800,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )

            Text(
                text = stringResource(Res.string.crew_promise_input_title_count, normalizedLength),
                style = Proov.typography.caption.c12,
                color = if (error == null) Proov.colors.neutral.n300 else Proov.colors.system.danger800,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun FrequencySection(
    input: CrewPromiseInputUiModel,
    onFrequencyClick: (CrewPromiseFrequency) -> Unit,
    onWeeklyDaysChange: (Int) -> Unit,
    onDailyCountChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(Res.string.crew_promise_input_frequency_section))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CrewPromiseFrequency.entries.forEach { frequency ->
                OptionChip(
                    text = stringResource(frequency.labelRes()),
                    isSelected = frequency == input.frequency,
                    onClick = { onFrequencyClick(frequency) },
                )
            }
        }

        if (input.isWeekly) {
            StepperLine(
                prefix = stringResource(Res.string.crew_promise_input_weekly_prefix),
                value = input.weeklyDays,
                suffix = stringResource(Res.string.crew_promise_input_weekly_suffix),
                onValueChange = onWeeklyDaysChange,
                min = PROMISE_WEEKLY_DAYS_MIN,
                // 7일을 고르면 하루 n회로 바뀌므로 스테퍼는 한 칸 더 열어 둔다
                max = PROMISE_WEEKLY_DAYS_MAX + 1,
            )
        }

        if (input.frequency != CrewPromiseFrequency.WEEKLY) {
            StepperLine(
                prefix = stringResource(Res.string.crew_promise_input_daily_prefix),
                value = input.dailyCount,
                suffix = stringResource(Res.string.crew_promise_input_daily_suffix),
                onValueChange = onDailyCountChange,
                min = PROMISE_DAILY_COUNT_MIN,
                max = PROMISE_DAILY_COUNT_MAX,
            )
        }
    }
}

@Composable
private fun StepperLine(
    prefix: String,
    value: Int,
    suffix: String,
    onValueChange: (Int) -> Unit,
    min: Int,
    max: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text = prefix, style = Proov.typography.body.b16, color = Proov.colors.neutral.n600)
        CrewPromiseStepper(value = value, onValueChange = onValueChange, min = min, max = max)
        Text(text = suffix, style = Proov.typography.body.b16, color = Proov.colors.neutral.n600)
    }
}

@Composable
private fun PeriodSection(
    input: CrewPromiseInputUiModel,
    onOptionClick: (CrewPromisePeriodOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    val period = input.period

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(Res.string.crew_promise_input_period_section))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // TODO: 직접 선택은 캘린더 바텀시트가 만들어지면 CUSTOM 카드까지 보여 준다
            CrewPromisePeriodOption.entries.filter { it.weeks != null }.forEach { option ->
                OptionChip(
                    text = stringResource(option.labelRes()),
                    isSelected = option == input.periodOption,
                    onClick = { onOptionClick(option) },
                )
            }
        }

        ValueBox(
            text = stringResource(
                Res.string.crew_promise_input_period_range,
                period.start.formatted(),
                period.end.formatted(),
                period.days,
            ),
        )

        val message = when {
            input.periodError == CrewPromisePeriodError.TOO_SHORT_DAILY ->
                stringResource(Res.string.crew_promise_input_period_too_short_daily_error)
            input.periodError == CrewPromisePeriodError.TOO_SHORT_WEEKLY ->
                stringResource(Res.string.crew_promise_input_period_too_short_weekly_error)
            period.firstWeekShifted ->
                stringResource(Res.string.crew_promise_input_first_week_shifted, input.weeklyDays)
            else -> null
        }
        if (message != null) {
            Text(
                text = message,
                style = Proov.typography.body.b14,
                color = if (input.periodError != null) Proov.colors.system.danger800 else Proov.colors.neutral.n500,
            )
        }
    }
}

@Composable
private fun VerifySection(
    input: CrewPromiseInputUiModel,
    onMethodClick: (CrewPromiseVerifyMethod) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(Res.string.crew_promise_input_verify_section))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CrewPromiseVerifyMethod.entries.forEach { method ->
                OptionChip(
                    text = stringResource(method.labelRes()),
                    isSelected = method in input.verifyMethods,
                    onClick = { onMethodClick(method) },
                )
            }
        }

        if (input.isVerifyMethodError) {
            Text(
                text = stringResource(Res.string.crew_promise_input_verify_error),
                style = Proov.typography.body.b14,
                color = Proov.colors.system.danger800,
            )
        }
    }
}

@Composable
private fun ReminderSection(
    input: CrewPromiseInputUiModel,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            SectionTitle(stringResource(Res.string.crew_promise_input_reminder_section))
            ProovSwitch(checked = input.isReminderEnabled, onCheckedChange = onToggle)
        }

        // TODO: 시간 영역을 누르면 타임피커로 시간을 고를 수 있게 한다
        if (input.isReminderEnabled) {
            ValueBox(text = input.reminderTime.formatted())
        }
    }
}

@Composable
private fun OptionChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        appearance = if (isSelected) ProovButtonAppearance.Filled else ProovButtonAppearance.Outlined,
    )
}

@Composable
private fun ValueBox(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Proov.colors.neutral.n0, FieldShape)
            .border(1.dp, Proov.colors.neutral.n150, FieldShape)
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Text(text = text, style = Proov.typography.body.b16, color = Proov.colors.neutral.n400)
    }
}

@Composable
private fun LocalDate.formatted(): String = stringResource(
    Res.string.crew_promise_input_date,
    (month.ordinal + 1).toString().padStart(2, '0'),
    day.toString().padStart(2, '0'),
    stringResource(dayOfWeek.labelRes()),
)

@Composable
private fun LocalTime.formatted(): String = stringResource(
    Res.string.crew_promise_input_time,
    stringResource(if (hour < 12) Res.string.crew_promise_input_time_am else Res.string.crew_promise_input_time_pm),
    if (hour % 12 == 0) 12 else hour % 12,
    minute.toString().padStart(2, '0'),
)

private fun NameLengthError.messageRes(): StringResource = when (this) {
    NameLengthError.TOO_SHORT -> Res.string.crew_promise_input_title_too_short_error
    NameLengthError.TOO_LONG -> Res.string.crew_promise_input_title_too_long_error
}

private fun CrewPromiseFrequency.labelRes(): StringResource = when (this) {
    CrewPromiseFrequency.DAILY -> Res.string.crew_promise_input_frequency_daily
    CrewPromiseFrequency.WEEKLY -> Res.string.crew_promise_input_frequency_weekly
    CrewPromiseFrequency.WEEKLY_DAILY -> Res.string.crew_promise_input_frequency_weekly_daily
}

private fun CrewPromisePeriodOption.labelRes(): StringResource = when (this) {
    CrewPromisePeriodOption.ONE_WEEK -> Res.string.crew_promise_input_period_1_week
    CrewPromisePeriodOption.TWO_WEEKS -> Res.string.crew_promise_input_period_2_weeks
    CrewPromisePeriodOption.FOUR_WEEKS -> Res.string.crew_promise_input_period_4_weeks
    CrewPromisePeriodOption.EIGHT_WEEKS -> Res.string.crew_promise_input_period_8_weeks
    CrewPromisePeriodOption.CUSTOM -> Res.string.crew_promise_input_period_custom
}

private fun CrewPromiseVerifyMethod.labelRes(): StringResource = when (this) {
    CrewPromiseVerifyMethod.PHOTO -> Res.string.crew_promise_input_verify_photo
    CrewPromiseVerifyMethod.TEXT -> Res.string.crew_promise_input_verify_text
}

private fun DayOfWeek.labelRes(): StringResource = when (this) {
    DayOfWeek.MONDAY -> Res.string.crew_promise_input_weekday_mon
    DayOfWeek.TUESDAY -> Res.string.crew_promise_input_weekday_tue
    DayOfWeek.WEDNESDAY -> Res.string.crew_promise_input_weekday_wed
    DayOfWeek.THURSDAY -> Res.string.crew_promise_input_weekday_thu
    DayOfWeek.FRIDAY -> Res.string.crew_promise_input_weekday_fri
    DayOfWeek.SATURDAY -> Res.string.crew_promise_input_weekday_sat
    DayOfWeek.SUNDAY -> Res.string.crew_promise_input_weekday_sun
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseInputContentPreview() {
    ProovTheme {
        CrewPromiseInputContent(
            crew = CrewPromiseSelectCrewUiModel.fakes().first(),
            input = CrewPromiseInputUiModel(today = LocalDate(2026, 11, 9), title = TextFieldState("가나디랑 산책하기")),
            onCrewChangeClick = {},
            onFrequencyClick = {},
            onWeeklyDaysChange = {},
            onDailyCountChange = {},
            onPeriodOptionClick = {},
            onVerifyMethodClick = {},
            onReminderToggle = {},
            onStartClick = {},
        )
    }
}

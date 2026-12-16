package com.proov.proov.presentation.crew.impl.promise.input.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_down
import proov.core.designsystem.generated.resources.ic_up
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_input_stepper_decrease_a11y
import proov.presentation.crew.impl.generated.resources.crew_promise_input_stepper_increase_a11y
import proov.core.designsystem.generated.resources.Res as DesignRes

private val StepperShape = RoundedCornerShape(12.dp)

/**
 * 값을 [min]~[max] 안에서 한 칸씩 바꾸는 스테퍼. 끝값에서는 해당 방향 화살표가 비활성으로 바뀐다.
 * 호출하는 쪽이 [max]에서 값을 바꾸는 규칙(예: 주 7일)을 가지므로 [max]까지의 값을 [onValueChange]로 그대로 전달한다.
 */
@Composable
internal fun CrewPromiseStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    min: Int,
    max: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(StepperShape)
            .background(Proov.colors.neutral.n0, StepperShape)
            .border(1.dp, Proov.colors.neutral.n100, StepperShape)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        StepperArrow(
            icon = vectorResource(DesignRes.drawable.ic_down),
            contentDescription = stringResource(Res.string.crew_promise_input_stepper_decrease_a11y),
            enabled = value > min,
            onClick = { onValueChange(value - 1) },
        )

        Text(
            text = value.toString(),
            style = Proov.typography.body.b16,
            color = Proov.colors.neutral.n600,
        )

        StepperArrow(
            icon = vectorResource(DesignRes.drawable.ic_up),
            contentDescription = stringResource(Res.string.crew_promise_input_stepper_increase_a11y),
            enabled = value < max,
            onClick = { onValueChange(value + 1) },
        )
    }
}

@Composable
private fun StepperArrow(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = if (enabled) Proov.colors.neutral.n900 else Proov.colors.neutral.n300,
        modifier = Modifier
            .size(24.dp)
            .clickable(enabled = enabled, onClick = onClick),
    )
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseStepperPreview() {
    ProovTheme {
        CrewPromiseStepper(value = 3, onValueChange = {}, min = 1, max = 7, modifier = Modifier.padding(20.dp))
    }
}

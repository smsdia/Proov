package com.proov.proov.presentation.crew.impl.promise.create.component

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.progressbar.ProovProgressbar
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseCreateStep
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_create_title

/** 공약 만들기 상단바. 제목 오른쪽에 [step]까지 채운 진행 표시줄을 보여 준다. */
@Composable
internal fun CrewPromiseCreateTopbar(
    step: CrewPromiseCreateStep,
    onClickBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovTopbar(
        topBarTitle = stringResource(Res.string.crew_promise_create_title),
        onClickBack = onClickBack,
        modifier = modifier,
        content = {
            ProovProgressbar(
                progress = step.progress,
                fillColor = Proov.colors.primary.green400,
                trackColor = Proov.colors.neutral.n200,
                modifier = Modifier
                    .width(56.dp)
            )
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseCreateTopbarStep1Preview() {
    ProovTheme {
        CrewPromiseCreateTopbar(step = CrewPromiseCreateStep.STEP1, onClickBack = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseCreateTopbarStep2Preview() {
    ProovTheme {
        CrewPromiseCreateTopbar(step = CrewPromiseCreateStep.STEP2, onClickBack = {})
    }
}

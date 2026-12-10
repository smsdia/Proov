package com.proov.proov.presentation.crew.impl.promise.create.step

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseInputUiModel

/** 공약 내용을 정하는 STEP2 본문. */
@Composable
internal fun CrewPromiseInputContent(
    input: CrewPromiseInputUiModel,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseInputContentPreview() {
    ProovTheme {
        CrewPromiseInputContent(input = CrewPromiseInputUiModel)
    }
}

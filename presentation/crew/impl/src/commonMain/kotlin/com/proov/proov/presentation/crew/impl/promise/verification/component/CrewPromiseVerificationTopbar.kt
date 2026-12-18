package com.proov.proov.presentation.crew.impl.promise.verification.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.theme.ProovTheme

@Composable
internal fun CrewPromiseVerificationTopbar(
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovTopbar(
        topBarTitle = "인증하기",
        modifier = modifier,
        onClickBack = navigateUp
    )
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseVerificationTopbarPreview() {
    ProovTheme {
        CrewPromiseVerificationTopbar(
            navigateUp = {}
        )
    }
}

package com.proov.proov.presentation.crew.impl.promise.verification.detail.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_detail_title

@Composable
internal fun CrewPromiseVerificationDetailTopbar(
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovTopbar(
        topBarTitle = stringResource(Res.string.crew_promise_verification_detail_title),
        onClickBack = navigateUp,
        modifier = modifier
            .fillMaxWidth()
    )
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseVerificationDetailTopbarPreview() {
    ProovTheme {
        CrewPromiseVerificationDetailTopbar(
            navigateUp = {}
        )
    }
}

package com.proov.proov.presentation.crew.impl.create.component

import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_create_topbar_later_action
import proov.presentation.crew.impl.generated.resources.crew_create_topbar_title

@Composable
internal fun CrewCreateTopbar(
    navigateToHome: () -> Unit,
    onClickBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovTopbar(
        modifier = modifier,
        topBarTitle = stringResource(Res.string.crew_create_topbar_title),
        onClickBack = onClickBack,
        content = {
            Text(
                text = stringResource(Res.string.crew_create_topbar_later_action),
                style = Proov.typography.label.l14,
                color = Proov.colors.neutral.n400,
                modifier = Modifier.clickable(onClick = navigateToHome),
            )
        },
    )
}

@Preview
@Composable
private fun CrewCreateTopbarPreview() {
    ProovTheme {
        CrewCreateTopbar(
            navigateToHome = {},
            onClickBack = {},
        )
    }
}

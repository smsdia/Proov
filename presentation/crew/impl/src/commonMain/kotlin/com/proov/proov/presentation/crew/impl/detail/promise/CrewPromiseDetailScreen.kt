package com.proov.proov.presentation.crew.impl.detail.promise

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_topbar_title

@Composable
internal fun CrewPromiseDetailRoute(
    navigateUp: () -> Unit,
) {
    CrewPromiseDetailScreen(onClickBack = navigateUp)
}

@Composable
private fun CrewPromiseDetailScreen(
    onClickBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        ProovTopbar(
            topBarTitle = stringResource(Res.string.crew_promise_detail_topbar_title),
            onClickBack = onClickBack,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseDetailScreenPreview() {
    ProovTheme {
        CrewPromiseDetailScreen(onClickBack = {})
    }
}

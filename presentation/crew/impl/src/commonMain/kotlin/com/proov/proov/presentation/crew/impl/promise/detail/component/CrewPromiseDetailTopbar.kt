package com.proov.proov.presentation.crew.impl.promise.detail.component

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.common.extension.noRippleClickable
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_more
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_topbar_title
import proov.core.designsystem.generated.resources.Res as DesignRes

@Composable
internal fun CrewPromiseDetailTopbar(
    onClickBack: () -> Unit,
    onClickMore: () -> Unit,
    modifier: Modifier = Modifier,
    isMe: Boolean = false,
) {
    ProovTopbar(
        modifier = modifier,
        topBarTitle = stringResource(Res.string.crew_promise_detail_topbar_title),
        onClickBack = onClickBack,
        content = {
            if (isMe) {
                Icon(
                    imageVector = vectorResource(DesignRes.drawable.ic_more),
                    contentDescription = null,
                    modifier = Modifier
                        .noRippleClickable(onClick = onClickMore)
                )
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseDetailTopbarPreview() {
    ProovTheme {
        CrewPromiseDetailTopbar(
            onClickBack = {},
            onClickMore = {},
        )
    }
}

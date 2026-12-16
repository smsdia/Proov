package com.proov.proov.presentation.crew.impl.detail.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_more
import proov.core.designsystem.generated.resources.ic_share
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_more_a11y
import proov.presentation.crew.impl.generated.resources.crew_detail_share_a11y
import proov.core.designsystem.generated.resources.Res as DesignRes

/** 모임 이름과 공유, 더보기 아이콘을 둔 상단바. 더보기 아이콘의 루트 좌표 위치는 [onMoreIconPositioned]로 알린다. */
@Composable
internal fun CrewDetailTopbar(
    crewName: String,
    onClickBack: () -> Unit,
    onClickShare: () -> Unit,
    onClickMore: () -> Unit,
    modifier: Modifier = Modifier,
    onMoreIconPositioned: (Rect) -> Unit = {},
) {
    ProovTopbar(
        topBarTitle = crewName,
        onClickBack = onClickBack,
        modifier = modifier
            .fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = vectorResource(DesignRes.drawable.ic_share),
                contentDescription = stringResource(Res.string.crew_detail_share_a11y),
                tint = Proov.colors.neutral.n800,
                modifier = Modifier
                    .clickable(
                        onClick = onClickShare
                    )
            )

            Icon(
                imageVector = vectorResource(DesignRes.drawable.ic_more),
                contentDescription = stringResource(Res.string.crew_detail_more_a11y),
                tint = Proov.colors.neutral.n800,
                modifier = Modifier
                    .onGloballyPositioned { onMoreIconPositioned(it.boundsInRoot()) }
                    .clickable(
                        onClick = onClickMore
                    )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewDetailTopbarPreview() {
    ProovTheme {
        CrewDetailTopbar(
            crewName = "푸루루루부",
            onClickBack = {},
            onClickShare = {},
            onClickMore = {}
        )
    }
}

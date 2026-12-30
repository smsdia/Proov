package com.proov.proov.presentation.home.impl.component.promise

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.common.extension.bottomBorder
import com.proov.proov.core.designsystem.component.shimmer.proovShimmer
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme

private val StateSlotSize = 85.dp
private val StateCircleSize = 64.dp
private const val TITLE_BAR_WIDTH_FRACTION = 0.48f
private const val SUBTITLE_BAR_WIDTH_FRACTION = 0.32f
private val BarShape = RoundedCornerShape(4.dp)

/** [HomePromiseListItem]이 로딩 중일 때 같은 높이와 구분선으로 자리를 잡는 스켈레톤. */
@Composable
internal fun HomePromiseListItemSkeleton(
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .bottomBorder(
                color = Proov.colors.neutral.n200
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            SkeletonTextBar(
                textStyle = Proov.typography.label.l16,
                widthFraction = TITLE_BAR_WIDTH_FRACTION,
            )

            SkeletonTextBar(
                textStyle = Proov.typography.body.b14,
                widthFraction = SUBTITLE_BAR_WIDTH_FRACTION,
            )
        }

        Box(
            modifier = Modifier
                .padding(vertical = 14.dp)
                .size(StateSlotSize),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(StateCircleSize)
                    .clip(CircleShape)
                    .proovShimmer(),
            )
        }
    }
}

/** 높이는 [textStyle]의 줄 높이를 따라가므로 실제 텍스트와 같은 자리를 차지한다. */
@Composable
private fun SkeletonTextBar(
    textStyle: TextStyle,
    widthFraction: Float,
    modifier: Modifier = Modifier,
) {
    val height = with(LocalDensity.current) { textStyle.lineHeight.toDp() }

    Box(
        modifier = modifier
            .fillMaxWidth(widthFraction)
            .height(height)
            .clip(BarShape)
            .proovShimmer(),
    )
}

@Preview(showBackground = true)
@Composable
private fun HomePromiseListItemSkeletonPreview() {
    ProovTheme {
        Column {
            HomePromiseListItemSkeleton()
            HomePromiseListItemSkeleton()
        }
    }
}

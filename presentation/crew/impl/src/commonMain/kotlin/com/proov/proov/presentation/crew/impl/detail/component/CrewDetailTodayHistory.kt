package com.proov.proov.presentation.crew.impl.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.detail.model.CrewTodayHistoryUiModel
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_today_history_photo_a11y
import proov.presentation.crew.impl.generated.resources.crew_detail_today_history_title

// 목록 폭 대비 카드 폭. 4장이 간격 때문에 다 들어오지 않아 다음 카드가 조금 보인다
private const val CARD_WIDTH_FRACTION = 0.26f
private val CardShape = RoundedCornerShape(12.dp)

/**
 * 오늘 올라온 인증 사진을 가로로 나열하는 영역.
 *
 * @param onClickHistory 인증 사진을 눌렀을 때 그 인증 id로 호출된다.
 */
@Composable
internal fun CrewDetailTodayHistory(
    histories: ImmutableList<CrewTodayHistoryUiModel>,
    onClickHistory: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(Res.string.crew_detail_today_history_title),
            style = Proov.typography.caption.c12,
            color = Proov.colors.neutral.n900,
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(items = histories, key = { it.verificationId }) { history ->
                CrewDetailTodayHistoryCard(
                    imageUrl = history.imageUrl,
                    onClick = { onClickHistory(history.verificationId) },
                    modifier = Modifier.fillParentMaxWidth(CARD_WIDTH_FRACTION),
                )
            }
        }
    }
}

@Composable
private fun CrewDetailTodayHistoryCard(
    imageUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .aspectRatio(85f / 104f)
            .clip(CardShape)
            .clickable(onClick = onClick)
            .background(
                color = Proov.colors.neutral.n0,
                shape = CardShape
            )
            .border(
                width = 1.dp,
                color = Proov.colors.neutral.n0,
                shape = CardShape
            ),
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = stringResource(Res.string.crew_detail_today_history_photo_a11y),
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewDetailTodayHistoryPreview() {
    ProovTheme {
        CrewDetailTodayHistory(
            histories = CrewTodayHistoryUiModel.fakes(),
            onClickHistory = {},
        )
    }
}

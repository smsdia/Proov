package com.proov.proov.presentation.crew.impl.promise.detail.history.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.promise.detail.history.model.CrewPromiseHistoryEntryUiModel
import kotlinx.datetime.number
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_history_group_count
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_detail_date

/** 인증 내역 그룹의 헤더. 누르면 그 공약의 기록을 펼치거나 접는다. */
@Composable
internal fun CrewPromiseHistoryGroupHeader(
    promiseName: String,
    verificationCount: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = Proov.colors.neutral.n0,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = Proov.colors.neutral.n200,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = promiseName,
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n900,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Text(
            text = stringResource(Res.string.crew_promise_history_group_count, verificationCount),
            style = Proov.typography.body.b14,
            color = Proov.colors.neutral.n700,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** 펼친 그룹 안의 인증 기록 한 건. 날짜는 `12월 15일`처럼 보여 준다. */
@Composable
internal fun CrewPromiseHistoryGroupItem(
    entry: CrewPromiseHistoryEntryUiModel,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = Proov.colors.neutral.n0,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = Proov.colors.neutral.n200,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(14.dp),
    ) {
        Text(
            text = stringResource(
                Res.string.crew_promise_verification_detail_date,
                entry.date.month.number,
                entry.date.day
            ),
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n900,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(3.dp))

        if (entry.content != null) {
            Text(
                text = entry.content,
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n500,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            entry.cheers.forEach { (cheerType, cheerValue) ->
                CrewPromiseHistoryGroupItemCheerCard(
                    cheerType = cheerType,
                    cheerValue = cheerValue,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun CrewPromiseHistoryGroupItemCheerCard(
    cheerType: CrewCheerType,
    cheerValue: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(
                    color = Proov.colors.neutral.n50,
                    shape = RoundedCornerShape(7.dp)
                )
                .border(
                    width = 0.5.dp,
                    color = Proov.colors.neutral.n100,
                    shape = RoundedCornerShape(7.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = vectorResource(cheerType.icon),
                contentDescription = null,
                tint = Proov.colors.neutral.n700
            )
        }

        Text(
            text = cheerValue.toString(),
            style = Proov.typography.caption.c12,
            color = Proov.colors.neutral.n500,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview
@Composable
private fun CrewPromiseHistoryGroupPreview() {
    ProovTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CrewPromiseHistoryGroupHeader(promiseName = "매일 30분 독서", verificationCount = 2)
            CrewPromiseHistoryEntryUiModel.fakes().forEach { CrewPromiseHistoryGroupItem(entry = it) }
        }
    }
}

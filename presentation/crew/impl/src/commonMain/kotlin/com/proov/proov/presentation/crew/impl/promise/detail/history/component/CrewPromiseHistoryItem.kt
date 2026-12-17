package com.proov.proov.presentation.crew.impl.promise.detail.history.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.promise.detail.history.model.CrewPromiseHistoryEntryUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_history_group_count

/** 헤더만 보이다가 클릭하면 [items]가 펼쳐지는 인증 내역 그룹. */
@Composable
internal fun CrewPromiseHistoryExpandableGroup(
    promiseName: String,
    items: ImmutableList<CrewPromiseHistoryEntryUiModel>,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
    ) {
        CrewPromiseHistoryGroupHeader(
            promiseName = promiseName,
            verificationCount = items.size,
            modifier = Modifier.clickable { expanded = !expanded },
        )
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items.forEach {
                    CrewPromiseHistoryGroupItem(
                        verificationDate = it.date,
                        verificationContent = it.content,
                        cheers = it.cheers,
                    )
                }
            }
        }
    }
}

@Composable
private fun CrewPromiseHistoryGroupHeader(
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

@Composable
private fun CrewPromiseHistoryGroupItem(
    verificationDate: String,
    verificationContent: String,
    cheers: ImmutableMap<CrewCheerType, Int>,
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
            text = verificationDate,
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n900,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = verificationContent,
            style = Proov.typography.body.b14,
            color = Proov.colors.neutral.n500,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(3.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            cheers.forEach { (cheerType, cheerValue) ->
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
private fun CrewPromiseHistoryExpandableGroupPreview() {
    ProovTheme {
        CrewPromiseHistoryExpandableGroup(
            promiseName = "매일 30분 독서",
            items = CrewPromiseHistoryEntryUiModel.fakes(),
        )
    }
}

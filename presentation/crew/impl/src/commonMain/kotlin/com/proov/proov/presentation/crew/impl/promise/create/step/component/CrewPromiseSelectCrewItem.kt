package com.proov.proov.presentation.crew.impl.promise.create.step.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.component.CrewInfoItem
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseSelectCrewUiModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_check
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_select_member_count
import proov.core.designsystem.generated.resources.Res as DesignRes

private val CardShape = RoundedCornerShape(12.dp)

/** 공약을 걸 모임 한 건을 보여 주는 카드. [isSelected]이면 어두운 배경에 체크 아이콘을 붙인다. */
@Composable
internal fun CrewPromiseSelectCrewItem(
    crew: CrewPromiseSelectCrewUiModel,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val neutral = Proov.colors.neutral

    CrewInfoItem(
        imageUrl = crew.imageUrl,
        name = crew.name,
        description = stringResource(Res.string.crew_promise_select_member_count, crew.memberCount),
        modifier = modifier
            .clip(CardShape)
            .background(if (isSelected) neutral.n900 else neutral.n0)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 13.dp),
        descriptionStyle = Proov.typography.body.b14,
        descriptionColor = if (isSelected) neutral.n500 else neutral.n700,
        nameColor = if (isSelected) neutral.n0 else neutral.n900,
        imageSpacing = 14.dp,
        trailing = if (isSelected) {
            {
                Icon(
                    imageVector = vectorResource(DesignRes.drawable.ic_check),
                    contentDescription = null,
                    tint = neutral.n0,
                    modifier = Modifier.size(32.dp),
                )
            }
        } else {
            null
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseSelectCrewItemPreview() {
    ProovTheme {
        CrewPromiseSelectCrewItem(
            crew = CrewPromiseSelectCrewUiModel.fakes().first(),
            isSelected = false,
            onClick = {},
            modifier = Modifier.padding(20.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseSelectCrewItemSelectedPreview() {
    ProovTheme {
        CrewPromiseSelectCrewItem(
            crew = CrewPromiseSelectCrewUiModel.fakes().first(),
            isSelected = true,
            onClick = {},
            modifier = Modifier.padding(20.dp),
        )
    }
}

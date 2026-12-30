package com.proov.proov.presentation.home.impl.component.promise

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.common.extension.bottomBorder
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.home.impl.model.promise.HomePromiseUiModel
import org.jetbrains.compose.resources.vectorResource
import proov.presentation.home.impl.generated.resources.Res
import proov.presentation.home.impl.generated.resources.img_state_active
import proov.presentation.home.impl.generated.resources.img_state_default

/** 오늘 공약 한 줄. 제목과 모임 이름, 오늘 완료 여부 그림을 보여 주고 누르면 [onClick]을 부른다. */
@Composable
internal fun HomePromiseListItem(
    promise: HomePromiseUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stateImage = if (promise.isCompleted) Res.drawable.img_state_active else Res.drawable.img_state_default

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
            .bottomBorder(
                color = Proov.colors.neutral.n200
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = promise.title,
                style = Proov.typography.label.l16,
                color = Proov.colors.neutral.n900,
            )

            Text(
                text = promise.crewName,
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n500,
            )
        }

        Image(
            imageVector = vectorResource(stateImage),
            contentDescription = null,
            modifier = Modifier
                .padding(vertical = 14.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomePromiseListItemPreview() {
    ProovTheme {
        Column {
            HomePromiseListItem(
                promise = HomePromiseUiModel(
                    promiseId = "1",
                    title = "책 읽기",
                    crewId = "1",
                    crewName = "매일 한 걸음",
                    isCompleted = false,
                ),
                onClick = {},
            )

            HomePromiseListItem(
                promise = HomePromiseUiModel(
                    promiseId = "2",
                    title = "아침 러닝",
                    crewId = "2",
                    crewName = "매일 6시 기상",
                    isCompleted = true,
                ),
                onClick = {},
            )
        }
    }
}

package com.proov.proov.presentation.crew.impl.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.badge.ProovBadge
import com.proov.proov.core.designsystem.component.progressbar.ProovProgressbar
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.model.CrewRoomUiModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_mascot_progress
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_room_average_rate_label
import proov.presentation.crew.impl.generated.resources.crew_room_average_rate_value
import proov.core.designsystem.generated.resources.Res as DesignRes

private const val PERCENT_MAX = 100f

/** 모임 이름과 정보, 평균 달성률을 보여 주는 모임 카드. */
@Composable
internal fun CrewRoomItem(
    room: CrewRoomUiModel,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = Proov.colors.neutral.n0, shape = shape)
            .border(width = 1.dp, color = Proov.colors.neutral.n200, shape = shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CrewRoomHeader(
            roomName = room.name,
            roomInfo = room.info,
            achievementRate = room.achievementRate,
        )

        CrewRoomProgressbar(progress = room.achievementRate / PERCENT_MAX)
    }
}

@Composable
private fun CrewRoomHeader(
    roomName: String,
    roomInfo: String,
    achievementRate: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = roomName,
                style = Proov.typography.title.t18,
                color = Proov.colors.neutral.n900,
            )

            Text(
                text = roomInfo,
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n500,
            )
        }

        Text(
            text = stringResource(Res.string.crew_room_average_rate_label),
            style = Proov.typography.caption.c12,
            color = Proov.colors.neutral.n400,
        )

        Spacer(modifier = Modifier.width(10.dp))

        ProovBadge(
            badgeText = stringResource(Res.string.crew_room_average_rate_value, achievementRate),
            containerColor = Proov.colors.primary.yellow400,
        )
    }
}

@Composable
private fun CrewRoomProgressbar(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Image(
            imageVector = vectorResource(DesignRes.drawable.img_mascot_progress),
            contentDescription = null,
        )

        ProovProgressbar(progress = progress)
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewRoomItemPreview() {
    ProovTheme {
        CrewRoomItem(
            room = CrewRoomUiModel(
                roomId = "1",
                name = "푸루루루부",
                info = "3/8명 · 매일 인증",
                achievementRate = 30,
            ),
        )
    }
}

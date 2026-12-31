package com.proov.proov.presentation.crew.impl.create.preview.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.create.model.CrewInvitePreviewUiModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_mascot_image_picker
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_create_image_a11y
import proov.presentation.crew.impl.generated.resources.crew_create_invite_preview_crew_description
import proov.core.designsystem.generated.resources.Res as DesignRes

/** 조회한 모임의 이미지, 이름, 모임장과 인원 수를 보여 주는 카드. */
@Composable
internal fun CrewInvitePreviewCard(
    preview: CrewInvitePreviewUiModel,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(color = Proov.colors.neutral.n0, shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 18.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val imageModifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(width = 1.dp, color = Proov.colors.neutral.n300, shape = RoundedCornerShape(16.dp))
        if (preview.crewImageUrl.isBlank()) {
            Image(
                imageVector = vectorResource(DesignRes.drawable.img_mascot_image_picker),
                contentDescription = stringResource(Res.string.crew_create_image_a11y),
                modifier = imageModifier,
                contentScale = ContentScale.Crop,
            )
        } else {
            AsyncImage(
                model = preview.crewImageUrl,
                contentDescription = stringResource(Res.string.crew_create_image_a11y),
                modifier = imageModifier,
                contentScale = ContentScale.Crop,
            )
        }

        Column {
            Text(
                text = preview.crewName,
                style = Proov.typography.label.l16,
                color = Proov.colors.neutral.n900,
            )

            Text(
                text = stringResource(
                    Res.string.crew_create_invite_preview_crew_description,
                    preview.leaderNickname,
                    preview.memberCount,
                    preview.maxMemberCount,
                ),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n700,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewInvitePreviewCardPreview() {
    ProovTheme {
        CrewInvitePreviewCard(preview = CrewInvitePreviewUiModel.fake(inviteCode = "238W1PE2"))
    }
}

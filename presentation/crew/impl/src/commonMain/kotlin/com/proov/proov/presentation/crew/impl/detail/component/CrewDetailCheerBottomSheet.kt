package com.proov.proov.presentation.crew.impl.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.border
import androidx.compose.foundation.style.styleable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.bottomsheet.ProovBottomSheet
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_cheer_description
import proov.presentation.crew.impl.generated.resources.crew_detail_cheer_send
import proov.presentation.crew.impl.generated.resources.crew_detail_cheer_title

/**
 * 친구 공약에 보낼 응원을 고르는 바텀시트. [selectedCheerType] 카드를 선택 상태로 그리고,
 * 누른 응원은 [onClickCheer], 응원 보내기 버튼은 [onClickSend]로 전달한다.
 */
@Composable
internal fun CrewDetailCheerBottomSheet(
    friendPromise: String,
    selectedCheerType: CrewCheerType?,
    onClickCheer: (CrewCheerType) -> Unit,
    onClickSend: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovBottomSheet(
        modifier = modifier,
        onDismiss = onDismiss,
    ) {
        CrewDetailCheerContent(
            friendPromise = friendPromise,
            selectedCheerType = selectedCheerType,
            onClickCheer = onClickCheer,
            onClickSend = onClickSend,
            modifier = Modifier
                .padding(top = 14.dp)
        )
    }
}

@Composable
internal fun CrewDetailCheerContent(
    friendPromise: String,
    selectedCheerType: CrewCheerType?,
    onClickCheer: (CrewCheerType) -> Unit,
    onClickSend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                color = Proov.colors.neutral.n70
            ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        CrewDetailCheerHeader(
            friendPromise = friendPromise,
        )

        Row(
            modifier = Modifier,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CrewCheerType.entries.forEach { cheerType ->
                CrewDetailCheerCard(
                    cheerType = cheerType,
                    isSelected = cheerType == selectedCheerType,
                    onClick = { onClickCheer(cheerType) },
                    modifier = Modifier
                        .weight(1f)
                )
            }
        }

        ProovButton(
            text = stringResource(Res.string.crew_detail_cheer_send),
            onClick = onClickSend,
            enabled = selectedCheerType != null,
            modifier = Modifier.fillMaxWidth(),
            size = ProovButtonSize.Large
        )
    }
}

@Composable
private fun CrewDetailCheerHeader(
    friendPromise: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = stringResource(Res.string.crew_detail_cheer_title),
            style = Proov.typography.title.t18,
            color = Proov.colors.neutral.n900,
        )

        Text(
            text = stringResource(Res.string.crew_detail_cheer_description, friendPromise),
            style = Proov.typography.title.t18,
            color = Proov.colors.neutral.n900,
        )
    }
}

@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
private fun CrewDetailCheerCard(
    cheerType: CrewCheerType,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    val colors = Proov.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick)
            .styleable {
                shape(shape)
                background(colors.neutral.n0)
                if (isSelected) border(width = 1.dp, color = colors.primary.yellow400)
            }
            .padding(top = 15.dp)
            .padding(horizontal = 17.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(size = 40.dp)
                .styleable {
                    shape(shape)
                    background(if (isSelected) colors.primary.yellow400 else colors.neutral.n50)
                    if (!isSelected) border(width = 1.dp, color = colors.neutral.n100)
                },
        ) {
            Icon(
                imageVector = vectorResource(cheerType.icon),
                contentDescription = null,
                tint = if (isSelected) Proov.colors.primary.yellow100 else Proov.colors.neutral.n700
            )
        }

        Text(
            text = stringResource(cheerType.label),
            style = Proov.typography.label.l16,
            color = if (isSelected) Proov.colors.neutral.n900 else Proov.colors.neutral.n600,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewDetailCheerCardPreview() {
    ProovTheme {
        CrewDetailCheerContent(
            friendPromise = "아침 6시 기상",
            selectedCheerType = CrewCheerType.GREAT,
            onClickCheer = {},
            onClickSend = {},
        )
    }
}

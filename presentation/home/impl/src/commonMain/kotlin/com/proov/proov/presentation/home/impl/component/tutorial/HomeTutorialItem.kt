package com.proov.proov.presentation.home.impl.component.tutorial

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.common.extension.bottomBorder
import com.proov.proov.core.designsystem.component.badge.ProovBadge
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonAppearance
import com.proov.proov.core.designsystem.component.checkbox.ProovCheckbox
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialAction
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialStatus
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialStep
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialUiModel
import org.jetbrains.compose.resources.stringResource
import proov.presentation.home.impl.generated.resources.Res
import proov.presentation.home.impl.generated.resources.home_tutorial_step_badge

private val LeadingSlotMinWidth = 44.dp
private val CheckboxSize = 30.dp
private val CheckboxShape = RoundedCornerShape(8.dp)
private val CheckboxContentPadding = 4.dp

@Composable
internal fun HomeTutorialItem(
    tutorial: HomeTutorialUiModel,
    onClickAction: (HomeTutorialAction) -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
) {
    val status = tutorial.status
    val isDone = status == HomeTutorialStatus.DONE
    val isCurrent = status == HomeTutorialStatus.CURRENT
    val titleColor = if (isCurrent) Proov.colors.neutral.n900 else Proov.colors.neutral.n400
    val descriptionColor = if (isCurrent) Proov.colors.neutral.n500 else Proov.colors.neutral.n400
    val textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (showDivider) Modifier.bottomBorder(color = Proov.colors.neutral.n200) else Modifier,
            )
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier.widthIn(min = LeadingSlotMinWidth),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (isDone) {
                ProovCheckbox(
                    modifier = Modifier.size(CheckboxSize),
                    shape = CheckboxShape,
                    contentPadding = CheckboxContentPadding,
                )
            } else {
                ProovBadge(
                    badgeText = stringResource(Res.string.home_tutorial_step_badge, tutorial.step.ordinal + 1),
                    modifier = Modifier.wrapContentWidth(unbounded = true),
                    contentColor = titleColor,
                    containerColor = if (isCurrent) Proov.colors.primary.green400 else Proov.colors.primary.green100,
                    outlineColor = titleColor,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(tutorial.step.title),
                    style = Proov.typography.label.l16,
                    color = titleColor,
                    textDecoration = textDecoration,
                    maxLines = 1,
                )

                Text(
                    text = stringResource(tutorial.step.description),
                    style = Proov.typography.body.b14,
                    color = descriptionColor,
                    textDecoration = textDecoration,
                )
            }

            if (isCurrent) {
                // 좁은 화면에서 버튼 글자가 줄바꿈되지 않도록 공간이 부족하면 다음 줄로 넘긴다
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    tutorial.step.actions.forEach { action ->
                        ProovButton(
                            text = stringResource(action.label),
                            onClick = { onClickAction(action) },
                            appearance = if (action.isPrimary) {
                                ProovButtonAppearance.Filled
                            } else {
                                ProovButtonAppearance.Outlined
                            },
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeTutorialItemPreview() {
    ProovTheme {
        Column {
            HomeTutorialStatus.entries.forEach { status ->
                HomeTutorialItem(
                    tutorial = HomeTutorialUiModel(HomeTutorialStep.CREATE_CREW, status),
                    onClickAction = {},
                )
            }
        }
    }
}

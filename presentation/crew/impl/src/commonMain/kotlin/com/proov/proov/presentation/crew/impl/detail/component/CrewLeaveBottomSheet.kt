package com.proov.proov.presentation.crew.impl.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.bottomsheet.ProovBottomSheet
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonAppearance
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.component.checkbox.ProovCheckbox
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.detail.model.CrewLeaveSummaryUiModel
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_dialog_cancel
import proov.presentation.crew.impl.generated.resources.crew_detail_leave_check
import proov.presentation.crew.impl.generated.resources.crew_detail_leave_confirm
import proov.presentation.crew.impl.generated.resources.crew_detail_leave_description
import proov.presentation.crew.impl.generated.resources.crew_detail_leave_summary_cheers
import proov.presentation.crew.impl.generated.resources.crew_detail_leave_summary_irreversible
import proov.presentation.crew.impl.generated.resources.crew_detail_leave_summary_irreversible_continued
import proov.presentation.crew.impl.generated.resources.crew_detail_leave_summary_next_leader
import proov.presentation.crew.impl.generated.resources.crew_detail_leave_summary_records
import proov.presentation.crew.impl.generated.resources.crew_detail_leave_title

private val CheckboxSize = 20.dp
private val CheckboxShape = RoundedCornerShape(5.dp)

/**
 * 모임에서 나가기 전에 사라질 기록을 안내하는 바텀시트. [isChecked] 체크박스를 눌러 [onToggleCheck]로 확인해야 나가기 버튼이 켜지고,
 * 나가기는 [onConfirm], 취소는 [onDismiss]로 전달한다.
 */
@Composable
internal fun CrewLeaveBottomSheet(
    crewName: String,
    summary: CrewLeaveSummaryUiModel,
    isChecked: Boolean,
    onToggleCheck: () -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovBottomSheet(
        modifier = modifier,
        onDismiss = onDismiss,
    ) {
        CrewLeaveContent(
            crewName = crewName,
            summary = summary,
            isChecked = isChecked,
            onToggleCheck = onToggleCheck,
            onConfirm = onConfirm,
            onCancel = onDismiss,
            modifier = Modifier.padding(top = 14.dp),
        )
    }
}

@Composable
private fun CrewLeaveContent(
    crewName: String,
    summary: CrewLeaveSummaryUiModel,
    isChecked: Boolean,
    onToggleCheck: () -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(Res.string.crew_detail_leave_title, crewName),
                style = Proov.typography.title.t18,
                color = Proov.colors.neutral.n900,
            )

            Text(
                text = stringResource(Res.string.crew_detail_leave_description),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n500,
            )
        }

        CrewLeaveSummary(summary = summary)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = isChecked, onValueChange = { onToggleCheck() }, role = Role.Checkbox),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProovCheckbox(
                modifier = Modifier.size(CheckboxSize),
                shape = CheckboxShape,
                contentPadding = 2.dp,
                checked = isChecked,
            )

            Text(
                text = stringResource(Res.string.crew_detail_leave_check),
                style = Proov.typography.label.l14,
                color = Proov.colors.neutral.n900,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ProovButton(
                text = stringResource(Res.string.crew_detail_dialog_cancel),
                onClick = onCancel,
                modifier = Modifier.weight(1f),
                appearance = ProovButtonAppearance.Outlined,
                size = ProovButtonSize.Large,
            )

            ProovButton(
                text = stringResource(Res.string.crew_detail_leave_confirm),
                onClick = onConfirm,
                modifier = Modifier.weight(1f),
                size = ProovButtonSize.Large,
                enabled = isChecked,
            )
        }
    }
}

/** 사라질 기록을 줄마다 보여 준다. 모임장이 나갈 때만 권한이 넘어간다는 마지막 줄이 붙고, 그에 맞춰 앞 줄 문장이 이어진다. */
@Composable
private fun CrewLeaveSummary(
    summary: CrewLeaveSummaryUiModel,
    modifier: Modifier = Modifier,
) {
    val nextLeaderNickname = summary.nextLeaderNickname

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Proov.colors.neutral.n150, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        val lines = buildList {
            add(
                stringResource(
                    Res.string.crew_detail_leave_summary_records,
                    summary.promiseCount,
                    summary.verificationCount
                )
            )
            add(stringResource(Res.string.crew_detail_leave_summary_cheers, summary.cheerCount))
            if (nextLeaderNickname == null) {
                add(stringResource(Res.string.crew_detail_leave_summary_irreversible))
            } else {
                add(stringResource(Res.string.crew_detail_leave_summary_irreversible_continued))
                add(stringResource(Res.string.crew_detail_leave_summary_next_leader, nextLeaderNickname))
            }
        }

        lines.forEach { line ->
            Text(
                text = line,
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n700,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewLeaveContentPreview() {
    ProovTheme {
        CrewLeaveContent(
            crewName = "백엔드 취준방",
            summary = CrewLeaveSummaryUiModel.fake(nextLeaderNickname = "달리는 판다"),
            isChecked = false,
            onToggleCheck = {},
            onConfirm = {},
            onCancel = {},
            modifier = Modifier.padding(20.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewLeaveContentCheckedPreview() {
    ProovTheme {
        CrewLeaveContent(
            crewName = "백엔드 취준방",
            summary = CrewLeaveSummaryUiModel.fake(nextLeaderNickname = null),
            isChecked = true,
            onToggleCheck = {},
            onConfirm = {},
            onCancel = {},
            modifier = Modifier.padding(20.dp),
        )
    }
}

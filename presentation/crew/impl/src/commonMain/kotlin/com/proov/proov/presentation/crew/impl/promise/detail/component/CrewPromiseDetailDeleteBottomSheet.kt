package com.proov.proov.presentation.crew.impl.promise.detail.component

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.bottomsheet.ProovBottomSheet
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonAppearance
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.component.checkbox.ProovCheckbox
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_delete_verification_count

@Composable
internal fun CrewPromiseDetailDeleteBottomSheet(
    promiseName: String,
    verificationCount: Int,
    isChecked: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onToggleCheck: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovBottomSheet(
        onDismiss = onDismiss,
        modifier = modifier,
    ) {
        CrewPromiseDetailDeleteBottomSheetContent(
            promiseName = promiseName,
            verificationCount = verificationCount,
            isChecked = isChecked,
            onToggleCheck = onToggleCheck,
            onConfirm = onConfirm,
            onCancel = onDismiss,
            modifier = Modifier
                .padding(top = 14.dp, bottom = 30.dp),
        )
    }
}

@Composable
private fun CrewPromiseDetailDeleteBottomSheetContent(
    promiseName: String,
    verificationCount: Int,
    isChecked: Boolean,
    onToggleCheck: () -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "${promiseName}을 삭제할까요?",
            style = Proov.typography.title.t18,
            color = Proov.colors.neutral.n900,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Proov.colors.neutral.n150,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 12.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(Res.string.crew_promise_detail_delete_verification_count, verificationCount),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n700,
            )

            Text(
                text = "끝내기 횟수는 차감되지 않아요.",
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n700,
            )

            Text(
                text = "같은 모임에 바로 새 공약을 만들 수 있어요.",
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n700,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = isChecked, onValueChange = { onToggleCheck() }),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProovCheckbox(
                modifier = Modifier.size(20.dp),
                shape = RoundedCornerShape(4.dp),
                checked = isChecked,
            )

            Text(
                text = "내 기록이 모두 사라지는 것을 확인했어요",
                style = Proov.typography.label.l14,
                color = Proov.colors.neutral.n900,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ProovButton(
                text = "취소",
                onClick = onCancel,
                modifier = Modifier.weight(1f),
                appearance = ProovButtonAppearance.Outlined,
                size = ProovButtonSize.Large,
            )

            ProovButton(
                text = "삭제하기",
                onClick = onConfirm,
                modifier = Modifier.weight(1f),
                enabled = isChecked,
                size = ProovButtonSize.Large,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseDetailDeleteBottomSheetPreview() {
    ProovTheme {
        CrewPromiseDetailDeleteBottomSheetContent(
            onConfirm = {},
            modifier = Modifier.padding(20.dp),
            promiseName = "백엔드 취준방",
            verificationCount = 1,
            isChecked = false,
            onToggleCheck = {},
            onCancel = {}
        )
    }
}

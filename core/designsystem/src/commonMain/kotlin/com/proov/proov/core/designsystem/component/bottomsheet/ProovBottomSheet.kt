package com.proov.proov.core.designsystem.component.bottomsheet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.common.extension.disableUpWardEvent
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProovBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Proov.colors.neutral.n0,
    content: @Composable () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = containerColor,
        modifier = modifier
            .background(
                color = Proov.colors.neutral.n70
            )
    ) {
        // 위로 당기는 제스처를 시트 안에서 소비해 시트가 위로 끌려 올라가지 않게 한다
        Box(modifier = Modifier.disableUpWardEvent()) {
            content()
        }
    }
}

@Preview
@Composable
private fun ProovBottomSheetPreview() {
    ProovTheme {
        ProovBottomSheet(
            onDismiss = {},
            content = { }
        )
    }
}

package com.proov.proov.core.designsystem.component.bottomsheet

import androidx.compose.foundation.background
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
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
        content()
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

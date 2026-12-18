package com.proov.proov.presentation.crew.impl.promise.verification.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.bottomsheet.ProovBottomSheet
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.promise.verification.model.CrewPromiseVerificationImageSource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/** 인증 사진을 카메라로 찍을지 앨범에서 고를지 묻는 바텀시트. 항목을 고르면 [onSourceClick]을 호출한다. */
@Composable
internal fun CrewPromiseVerificationCameraBottomSheet(
    onSourceClick: (CrewPromiseVerificationImageSource) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovBottomSheet(
        onDismiss = onDismiss,
        modifier = modifier,
    ) {
        CrewPromiseVerificationCameraContent(
            onSourceClick = onSourceClick,
        )
    }
}

@Composable
private fun CrewPromiseVerificationCameraContent(
    onSourceClick: (CrewPromiseVerificationImageSource) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp, bottom = 30.dp),
    ) {
        CrewPromiseVerificationImageSource.entries.forEach { source ->
            CrewPromiseVerificationCameraTypeCard(
                source = source,
                onClick = { onSourceClick(source) },
            )
        }
    }
}

@Composable
private fun CrewPromiseVerificationCameraTypeCard(
    source: CrewPromiseVerificationImageSource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = vectorResource(source.icon),
            contentDescription = null,
            tint = Proov.colors.neutral.n900,
        )

        Text(
            text = stringResource(source.label),
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n900,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseVerificationCameraBottomSheetPreview() {
    ProovTheme {
        CrewPromiseVerificationCameraContent(
            onSourceClick = {},
        )
    }
}

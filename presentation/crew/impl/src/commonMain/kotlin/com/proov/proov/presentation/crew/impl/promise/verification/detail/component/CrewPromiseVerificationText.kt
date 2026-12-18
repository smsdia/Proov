package com.proov.proov.presentation.crew.impl.promise.verification.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_text_title

@Composable
internal fun CrewPromiseVerificationText(
    verificationText: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = Proov.colors.neutral.n0,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = Proov.colors.neutral.n200,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(Res.string.crew_promise_verification_text_title),
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n900
        )

        Text(
            text = verificationText,
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n900
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseVerificationTextPreview() {
    ProovTheme {
        CrewPromiseVerificationText(
            verificationText = "푸푸푸ㅜ푸"
        )
    }
}

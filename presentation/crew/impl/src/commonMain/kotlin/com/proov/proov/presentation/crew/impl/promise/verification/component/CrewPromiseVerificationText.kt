package com.proov.proov.presentation.crew.impl.promise.verification.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.textfield.ProovTextSelection
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_text_count
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_text_placeholder
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_text_title

/** 글 인증 입력 영역. 입력은 [VERIFICATION_TEXT_MAX_LENGTH]자까지 받는다. */
@Composable
internal fun CrewPromiseVerificationText(
    textFieldState: TextFieldState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(Res.string.crew_promise_verification_text_title),
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n700,
        )

        CrewPromiseVerificationTextContent(
            textFieldState = textFieldState,
        )
    }
}

@Composable
private fun CrewPromiseVerificationTextContent(
    textFieldState: TextFieldState,
    modifier: Modifier = Modifier,
) {
    // 입력이 늘면 칸도 함께 늘고, 짧을 때는 최소 높이를 지키며 글자 수를 아래에 붙인다
    Column(
        modifier = modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ProovTextSelection(color = Proov.colors.primary.green400) {
            BasicTextField(
                state = textFieldState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 100.dp)
                    .background(
                        color = Proov.colors.neutral.n0,
                        shape = RoundedCornerShape(12.dp),
                    )
                    .border(
                        width = 1.dp,
                        color = Proov.colors.neutral.n150,
                        shape = RoundedCornerShape(12.dp),
                    )
                    .padding(vertical = 12.dp, horizontal = 20.dp),
                inputTransformation = InputTransformation.maxLength(VERIFICATION_TEXT_MAX_LENGTH),
                lineLimits = TextFieldLineLimits.MultiLine(),
                textStyle = Proov.typography.body.b16.copy(color = Proov.colors.neutral.n900),
                cursorBrush = SolidColor(Proov.colors.primary.green400),
                decorator = { innerTextField ->
                    Box {
                        if (textFieldState.text.isEmpty()) {
                            Text(
                                text = stringResource(Res.string.crew_promise_verification_text_placeholder),
                                style = Proov.typography.body.b16,
                                color = Proov.colors.neutral.n400,
                            )
                        }

                        innerTextField()
                    }
                },
            )
        }

        Text(
            text = stringResource(
                Res.string.crew_promise_verification_text_count,
                textFieldState.text.length,
                VERIFICATION_TEXT_MAX_LENGTH,
            ),
            style = Proov.typography.caption.c12,
            color = Proov.colors.neutral.n300,
            modifier = Modifier
                .fillMaxWidth(),
            textAlign = TextAlign.End,
        )
    }
}

private const val VERIFICATION_TEXT_MAX_LENGTH = 300

@Preview(showBackground = true)
@Composable
private fun CrewPromiseVerificationTextPreview() {
    ProovTheme {
        CrewPromiseVerificationText(
            textFieldState = TextFieldState("푸푸푸ㅜ푸"),
        )
    }
}

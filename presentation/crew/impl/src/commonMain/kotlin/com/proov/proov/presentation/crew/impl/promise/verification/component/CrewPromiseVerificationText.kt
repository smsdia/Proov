package com.proov.proov.presentation.crew.impl.promise.verification.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.common.util.TextLengthError
import com.proov.proov.core.designsystem.component.textfield.ProovTextSelection
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.promise.verification.VerificationTextRule
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_text_count
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_text_placeholder
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_text_title
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_text_too_long_error
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_text_too_short_error

/**
 * 글 인증 입력 영역. 입력은 막지 않고, 길이가 어긋나면 테두리와 글자 수를 빨간색으로 바꾸고 [error]를 아래에 보여 준다.
 *
 * @param textLength 앞뒤 공백을 뺀 글자 수. 입력마다 바뀌므로 이 영역 안에서만 읽도록 람다로 받는다.
 * @param error 글 길이 오류. 없으면 `null`. [textLength]와 같은 이유로 람다로 받는다.
 */
@Composable
internal fun CrewPromiseVerificationText(
    textFieldState: TextFieldState,
    textLength: () -> Int,
    error: () -> TextLengthError?,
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
            textLength = textLength(),
            error = error(),
        )
    }
}

@Composable
private fun CrewPromiseVerificationTextContent(
    textFieldState: TextFieldState,
    textLength: Int,
    error: TextLengthError?,
    modifier: Modifier = Modifier,
) {
    val isError = error != null
    val cursorColor = if (isError) Proov.colors.system.danger800 else Proov.colors.primary.green400

    // 입력이 늘면 칸도 함께 늘고, 짧을 때는 최소 높이를 지키며 글자 수를 아래에 붙인다
    Column(
        modifier = modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ProovTextSelection(color = cursorColor) {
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
                        color = if (isError) Proov.colors.system.danger800 else Proov.colors.neutral.n150,
                        shape = RoundedCornerShape(12.dp),
                    )
                    .padding(vertical = 12.dp, horizontal = 20.dp),
                lineLimits = TextFieldLineLimits.MultiLine(),
                textStyle = Proov.typography.body.b16.copy(color = Proov.colors.neutral.n900),
                cursorBrush = SolidColor(cursorColor),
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

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            if (error != null) {
                Text(
                    text = when (error) {
                        TextLengthError.TOO_SHORT -> stringResource(
                            Res.string.crew_promise_verification_text_too_short_error,
                            VerificationTextRule.min,
                        )
                        TextLengthError.TOO_LONG -> stringResource(
                            Res.string.crew_promise_verification_text_too_long_error,
                            VerificationTextRule.max,
                        )
                    },
                    style = Proov.typography.caption.c12,
                    color = Proov.colors.system.danger800,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            Text(
                text = stringResource(
                    Res.string.crew_promise_verification_text_count,
                    textLength,
                    VerificationTextRule.max,
                ),
                style = Proov.typography.caption.c12,
                color = if (isError) Proov.colors.system.danger800 else Proov.colors.neutral.n300,
                maxLines = 1,
                textAlign = TextAlign.End,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseVerificationTextPreview() {
    ProovTheme {
        CrewPromiseVerificationText(
            textFieldState = TextFieldState("푸푸푸ㅜ푸"),
            textLength = { 5 },
            error = { TextLengthError.TOO_SHORT },
        )
    }
}

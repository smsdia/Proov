package com.proov.proov.core.designsystem.component.textfield

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.border
import androidx.compose.foundation.style.contentPadding
import androidx.compose.foundation.style.fillWidth
import androidx.compose.foundation.style.styleable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.common.extension.noRippleClickable
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun ProovTextField(
    state: TextFieldState,
    placeholder: String,
    modifier: Modifier = Modifier,
    fieldModifier: Modifier = Modifier,
    leadingIcon: DrawableResource? = null,
    trailingIcon: DrawableResource? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.SingleLine,
    shape: Shape = RoundedCornerShape(12.dp),
    containerColor: Color = Proov.colors.neutral.n0,
    textColor: Color = Proov.colors.neutral.n900,
    tint: Color = Color.Unspecified,
    onTrailingIconClick: () -> Unit = {},
) {
    val interactionSource = remember { MutableInteractionSource() }
    val borderColor = if (isError) Proov.colors.system.danger800 else Proov.colors.neutral.n150
    val cursorColor = if (isError) Proov.colors.system.danger800 else Proov.colors.primary.green400
    ProovTextSelection(color = cursorColor) {
        BasicTextField(
            state = state,
            modifier = fieldModifier,
            enabled = enabled,
            readOnly = readOnly,
            inputTransformation = inputTransformation,
            outputTransformation = outputTransformation,
            keyboardOptions = keyboardOptions,
            onKeyboardAction = onKeyboardAction,
            lineLimits = lineLimits,
            textStyle = Proov.typography.body.b16.copy(color = textColor),
            cursorBrush = SolidColor(cursorColor),
            interactionSource = interactionSource,
            decorator = { innerTextField ->
                Row(
                    modifier = modifier
                        .styleable {
                            fillWidth()
                            background(containerColor)
                            shape(shape)
                            border(1.dp, color = borderColor)
                            contentPadding(vertical = 15.dp, horizontal = 20.dp)
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = vectorResource(resource = leadingIcon),
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                    }

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (state.text.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = Proov.typography.body.b16,
                                color = Proov.colors.neutral.n400
                            )
                        }

                        innerTextField()
                    }

                    if (trailingIcon != null) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = vectorResource(resource = trailingIcon),
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier
                                .size(20.dp)
                                .noRippleClickable(
                                    onClick = onTrailingIconClick
                                )
                        )
                    }
                }
            }
        )
    }
}

@Preview
@Composable
private fun ProovTextFieldPreview() {
    ProovTheme {
        Column {
            ProovTextField(
                state = TextFieldState(),
                placeholder = "성실한 하늘색 수달",
                leadingIcon = null,
                trailingIcon = null
            )

            ProovTextField(
                state = TextFieldState(),
                placeholder = "성실한 하늘색 수달",
                leadingIcon = null,
                trailingIcon = null,
                isError = true
            )
        }
    }
}

package com.proov.proov.presentation.auth.signup.impl

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.proov.proov.core.common.util.NameInputTransformation
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.component.text.ProovTitleText
import com.proov.proov.core.designsystem.component.textfield.ProovTextField
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.platform.rememberImagePicker
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_mascot_eyes
import proov.core.designsystem.generated.resources.img_mascot_image_picker
import proov.presentation.auth.signup.impl.generated.resources.Res
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_image_a11y
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_image_change
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_name_count
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_name_duplicated_error
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_name_generated_hint
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_name_placeholder
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_name_too_long_error
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_name_too_short_error
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_next_action
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_subtitle
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_title_badge
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_title_line1
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_title_suffix
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_topbar_title
import proov.core.designsystem.generated.resources.Res as DesignRes

@Composable
internal fun SignupRoute(
    navigateUp: () -> Unit,
    navigateToCrew: () -> Unit,
    viewModel: SignupViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val imagePicker = rememberImagePicker(onPicked = viewModel::changeImage)

    SignupScreen(
        uiState = uiState,
        onClickBack = navigateUp,
        onClickNext = navigateToCrew,
        onClickImage = imagePicker::launch,
    )
}

@Composable
private fun SignupScreen(
    uiState: SignupUiState,
    onClickBack: () -> Unit,
    onClickNext: () -> Unit,
    onClickImage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                color = Proov.colors.neutral.n70
            )
            .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ProovTopbar(
            topBarTitle = stringResource(Res.string.signup_profile_topbar_title),
            onClickBack = onClickBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
            ) {
                ProovTitleText(
                    title = stringResource(Res.string.signup_profile_title_line1),
                    badgeText = stringResource(Res.string.signup_profile_title_badge),
                    suffix = stringResource(Res.string.signup_profile_title_suffix),
                    modifier = Modifier.weight(1f)
                )

                Image(
                    painter = painterResource(DesignRes.drawable.img_mascot_eyes),
                    contentDescription = null,
                )
            }

            Text(
                text = stringResource(Res.string.signup_profile_subtitle),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n500,
                maxLines = 1,
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .width(IntrinsicSize.Min)
                    .clip(RoundedCornerShape(40.dp))
                    .clickable(onClick = onClickImage),
            ) {
                if (uiState.imageUrl.isEmpty()) {
                    Image(
                        imageVector = vectorResource(DesignRes.drawable.img_mascot_image_picker),
                        contentDescription = null,
                        contentScale = ContentScale.Fit
                    )

                    Text(
                        text = stringResource(Res.string.signup_profile_image_change),
                        color = Proov.colors.neutral.n0,
                        style = Proov.typography.caption.c12,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(color = Proov.colors.neutral.n700)
                            .padding(top = 4.dp, bottom = 6.dp)
                    )
                } else {
                    AsyncImage(
                        model = uiState.imageUrl,
                        contentDescription = stringResource(Res.string.signup_profile_image_a11y),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val nameError = uiState.nameError

            ProovTextField(
                state = uiState.name,
                placeholder = stringResource(Res.string.signup_profile_name_placeholder),
                isError = nameError != null,
                inputTransformation = NameInputTransformation,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.Top
            ) {
                if (nameError == null) {
                    Text(
                        text = stringResource(Res.string.signup_profile_name_generated_hint),
                        style = Proov.typography.body.b14,
                        color = Proov.colors.neutral.n500,
                        maxLines = 2,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Text(
                        text = stringResource(nameError.messageRes()),
                        style = Proov.typography.body.b14,
                        color = Proov.colors.system.danger800,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = stringResource(Res.string.signup_profile_name_count, uiState.normalizedName.length),
                    style = Proov.typography.caption.c12,
                    color = if (nameError == null) Proov.colors.neutral.n300 else Proov.colors.system.danger800,
                    maxLines = 1,
                )
            }
        }

        ProovButton(
            text = stringResource(Res.string.signup_profile_next_action),
            onClick = onClickNext,
            modifier = Modifier
                .navigationBarsPadding()
                .imePadding()
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 50.dp),
            size = ProovButtonSize.Large
        )
    }
}

private fun SignupNameError.messageRes(): StringResource = when (this) {
    SignupNameError.TOO_SHORT -> Res.string.signup_profile_name_too_short_error
    SignupNameError.TOO_LONG -> Res.string.signup_profile_name_too_long_error
    SignupNameError.DUPLICATED -> Res.string.signup_profile_name_duplicated_error
}

@Composable
@Preview(showBackground = true)
private fun SignupScreenPreview() {
    ProovTheme {
        SignupScreen(
            uiState = SignupUiState(
                name = TextFieldState(initialText = "성실한 하늘색 수달"),
            ),
            onClickBack = {},
            onClickNext = {},
            onClickImage = {},
        )
    }
}

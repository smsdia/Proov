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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.proov.proov.core.common.extension.collectSideEffect
import com.proov.proov.core.common.util.NameInputTransformation
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.component.dialog.ProovCancelAction
import com.proov.proov.core.designsystem.component.dialog.ProovConfirmAction
import com.proov.proov.core.designsystem.component.dialog.ProovDialog
import com.proov.proov.core.designsystem.component.loading.ProovLoadingOverlay
import com.proov.proov.core.designsystem.component.text.ProovTitleText
import com.proov.proov.core.designsystem.component.textfield.ProovFieldScrollMargin
import com.proov.proov.core.designsystem.component.textfield.ProovTextField
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.platform.rememberAppSettingsOpener
import com.proov.proov.core.designsystem.platform.rememberCameraCapturer
import com.proov.proov.core.designsystem.platform.rememberImagePicker
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.core.trigger.LocalGlobalUiEventTrigger
import com.proov.proov.presentation.auth.signup.impl.component.SignupProfileImageBottomSheet
import com.proov.proov.presentation.auth.signup.impl.model.SignupProfileImageSource
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_mascot_eyes
import proov.core.designsystem.generated.resources.img_mascot_image_picker
import proov.presentation.auth.signup.impl.generated.resources.Res
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_camera_permission_cancel
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_camera_permission_description
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_camera_permission_settings
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_camera_permission_title
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_image_a11y
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_image_change
import proov.presentation.auth.signup.impl.generated.resources.signup_profile_image_size_exceeded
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

// 기획: 10MB가 넘는 사진은 첨부할 수 없다
private const val MAX_PROFILE_IMAGE_BYTES = 10L * 1024 * 1024

@Composable
internal fun SignupRoute(
    navigateUp: () -> Unit,
    navigateToCrewCreate: () -> Unit,
    navigateToLogin: () -> Unit,
    viewModel: SignupViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val globalUiEventTrigger = LocalGlobalUiEventTrigger.current
    var isPermissionDialogVisible by remember { mutableStateOf(false) }

    val sizeExceededMessage = stringResource(Res.string.signup_profile_image_size_exceeded)
    val showSizeExceeded = { globalUiEventTrigger.showToast(sizeExceededMessage) }
    val imagePicker = rememberImagePicker(
        onPicked = viewModel::changeImage,
        maxSizeBytes = MAX_PROFILE_IMAGE_BYTES,
        onSizeExceeded = showSizeExceeded,
    )
    val cameraCapturer = rememberCameraCapturer(
        onCaptured = viewModel::changeImage,
        onPermissionDenied = { isPermissionDialogVisible = true },
        maxSizeBytes = MAX_PROFILE_IMAGE_BYTES,
        onSizeExceeded = showSizeExceeded,
    )
    val appSettingsOpener = rememberAppSettingsOpener()

    viewModel.sideEffect.collectSideEffect { sideEffect ->
        when (sideEffect) {
            SignupSideEffect.NavigateToCrewCreate -> navigateToCrewCreate()
            SignupSideEffect.NavigateToLogin -> navigateToLogin()
            is SignupSideEffect.ShowToast -> globalUiEventTrigger.showToast(getString(sideEffect.message))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        SignupScreen(
            uiState = uiState,
            isPermissionDialogVisible = isPermissionDialogVisible,
            onAction = { action ->
                when (action) {
                    SignupAction.BackClick -> navigateUp()
                    SignupAction.NextClick -> viewModel.submit()
                    is SignupAction.ImageSourceSelect -> when (action.source) {
                        SignupProfileImageSource.GALLERY -> imagePicker.launch()
                        SignupProfileImageSource.CAMERA -> cameraCapturer.launch()
                        SignupProfileImageSource.DEFAULT -> viewModel.clearImage()
                    }
                    SignupAction.PermissionDialogDismiss -> isPermissionDialogVisible = false
                    SignupAction.PermissionSettingsClick -> {
                        isPermissionDialogVisible = false
                        appSettingsOpener.open()
                    }
                }
            },
        )

        ProovLoadingOverlay(visible = uiState.isSubmitting)
    }
}

@Composable
private fun SignupScreen(
    uiState: SignupUiState,
    isPermissionDialogVisible: Boolean,
    onAction: (SignupAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val nicknameError = uiState.nicknameError
    var isImageSourceSheetVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                color = Proov.colors.neutral.n70,
            )
            .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ProovTopbar(
            topBarTitle = stringResource(Res.string.signup_profile_topbar_title),
            onClickBack = { onAction(SignupAction.BackClick) },
        )

        // 포커스된 입력 칸 아래 오류 문구까지 키보드를 따라 함께 올라가게 한다
        ProovFieldScrollMargin {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SignupProfileTitle()

                Spacer(modifier = Modifier.height(24.dp))

                SignupProfileImage(
                    imageUrl = uiState.imageUrl,
                    onClick = { isImageSourceSheetVisible = true },
                )

                Spacer(modifier = Modifier.height(24.dp))

                ProovTextField(
                    state = uiState.nickname,
                    placeholder = stringResource(Res.string.signup_profile_name_placeholder),
                    isError = nicknameError != null,
                    inputTransformation = NameInputTransformation,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    if (nicknameError == null) {
                        Text(
                            text = stringResource(Res.string.signup_profile_name_generated_hint),
                            style = Proov.typography.body.b14,
                            color = Proov.colors.neutral.n500,
                            maxLines = 2,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Text(
                            text = stringResource(nicknameError.messageRes()),
                            style = Proov.typography.body.b14,
                            color = Proov.colors.system.danger800,
                            maxLines = 1,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Text(
                        text = stringResource(Res.string.signup_profile_name_count, uiState.normalizedNickname.length),
                        style = Proov.typography.caption.c12,
                        color = if (nicknameError == null) Proov.colors.neutral.n300 else Proov.colors.system.danger800,
                        maxLines = 1,
                    )
                }
            }
        }

        ProovButton(
            text = stringResource(Res.string.signup_profile_next_action),
            onClick = { onAction(SignupAction.NextClick) },
            modifier = Modifier
                .navigationBarsPadding()
                .imePadding()
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 50.dp),
            size = ProovButtonSize.Large,
        )
    }

    if (isImageSourceSheetVisible) {
        SignupProfileImageBottomSheet(
            onSourceClick = { source ->
                isImageSourceSheetVisible = false
                onAction(SignupAction.ImageSourceSelect(source))
            },
            onDismiss = { isImageSourceSheetVisible = false },
        )
    }

    if (isPermissionDialogVisible) {
        ProovDialog(
            title = stringResource(Res.string.signup_profile_camera_permission_title),
            description = AnnotatedString(
                stringResource(Res.string.signup_profile_camera_permission_description),
            ),
            confirmAction = ProovConfirmAction(
                text = stringResource(Res.string.signup_profile_camera_permission_settings),
                onClick = { onAction(SignupAction.PermissionSettingsClick) },
            ),
            cancelAction = ProovCancelAction(
                text = stringResource(Res.string.signup_profile_camera_permission_cancel),
                onClick = { onAction(SignupAction.PermissionDialogDismiss) },
            ),
            onDismissRequest = { onAction(SignupAction.PermissionDialogDismiss) },
        )
    }
}

/** 회원가입 프로필 설정 상단의 제목과 안내 문구. */
@Composable
private fun SignupProfileTitle(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth(),
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .padding(horizontal = 20.dp),
        ) {
            ProovTitleText(
                title = stringResource(Res.string.signup_profile_title_line1),
                badgeText = stringResource(Res.string.signup_profile_title_badge),
                suffix = stringResource(Res.string.signup_profile_title_suffix),
                modifier = Modifier.weight(1f),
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
                .padding(horizontal = 20.dp),
        )
    }
}

/**
 * 프로필 사진 영역. 사진이 없으면 기본 마스코트를, 있으면 [imageUrl]의 사진을 보여 주고
 * 사진 여부와 상관없이 아래에 프로필 변경 라벨을 붙인다.
 */
@Composable
private fun SignupProfileImage(
    imageUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .width(IntrinsicSize.Min)
            .clip(RoundedCornerShape(40.dp))
            .clickable(onClick = onClick),
    ) {
        // 사진이 있어도 마스코트를 밑에 두어 사진 영역의 크기를 마스코트에 맞춘다
        Image(
            imageVector = vectorResource(DesignRes.drawable.img_mascot_image_picker),
            contentDescription = null,
            contentScale = ContentScale.Fit,
        )

        if (imageUrl.isNotEmpty()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = stringResource(Res.string.signup_profile_image_a11y),
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }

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
                .padding(top = 4.dp, bottom = 6.dp),
        )
    }
}

private fun SignupNicknameError.messageRes(): StringResource = when (this) {
    SignupNicknameError.TOO_SHORT -> Res.string.signup_profile_name_too_short_error
    SignupNicknameError.TOO_LONG -> Res.string.signup_profile_name_too_long_error
    SignupNicknameError.DUPLICATED -> Res.string.signup_profile_name_duplicated_error
}

@Composable
@Preview(showBackground = true)
private fun SignupScreenPreview() {
    ProovTheme {
        SignupScreen(
            uiState = SignupUiState(
                nickname = TextFieldState(initialText = "성실한 하늘색 수달"),
            ),
            isPermissionDialogVisible = false,
            onAction = {},
        )
    }
}

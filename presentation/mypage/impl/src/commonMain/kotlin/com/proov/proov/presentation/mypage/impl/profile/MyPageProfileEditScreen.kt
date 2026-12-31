package com.proov.proov.presentation.mypage.impl.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proov.proov.core.common.extension.collectSideEffect
import com.proov.proov.core.common.util.NameInputTransformation
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.component.dialog.ProovCancelAction
import com.proov.proov.core.designsystem.component.dialog.ProovConfirmAction
import com.proov.proov.core.designsystem.component.dialog.ProovDialog
import com.proov.proov.core.designsystem.component.loading.ProovLoadingOverlay
import com.proov.proov.core.designsystem.component.textfield.ProovFieldScrollMargin
import com.proov.proov.core.designsystem.component.textfield.ProovTextField
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.platform.rememberAppSettingsOpener
import com.proov.proov.core.designsystem.platform.rememberCameraCapturer
import com.proov.proov.core.designsystem.platform.rememberImagePicker
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.core.trigger.LocalGlobalUiEventTrigger
import com.proov.proov.presentation.mypage.impl.profile.component.MyPageProfileImage
import com.proov.proov.presentation.mypage.impl.profile.component.MyPageProfileImageBottomSheet
import com.proov.proov.presentation.mypage.impl.profile.model.MyPageNicknameError
import com.proov.proov.presentation.mypage.impl.profile.model.MyPageProfileImageSource
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_camera_permission_cancel
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_camera_permission_description
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_camera_permission_settings
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_camera_permission_title
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_image_size_exceeded
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_nickname_count
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_nickname_duplicated_error
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_nickname_label
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_nickname_placeholder
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_nickname_too_long_error
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_nickname_too_short_error
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_save_action
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_saved
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_topbar_title

// 기획: 10MB가 넘는 사진은 첨부할 수 없다
private const val MAX_PROFILE_IMAGE_BYTES = 10L * 1024 * 1024

private val HorizontalPadding = 20.dp

@Composable
internal fun MyPageProfileEditRoute(
    navigateUp: () -> Unit,
    viewModel: MyPageProfileEditViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val globalUiEventTrigger = LocalGlobalUiEventTrigger.current
    var isPermissionDialogVisible by remember { mutableStateOf(false) }

    viewModel.sideEffect.collectSideEffect { sideEffect ->
        when (sideEffect) {
            is MyPageProfileEditSideEffect.ShowToast -> globalUiEventTrigger.showToast(getString(sideEffect.message))
            is MyPageProfileEditSideEffect.CloseWithToast -> {
                globalUiEventTrigger.showToast(getString(sideEffect.message))
                navigateUp()
            }
            MyPageProfileEditSideEffect.ProfileSaved -> {
                globalUiEventTrigger.showToast(getString(Res.string.mypage_profile_edit_saved))
                navigateUp()
            }
        }
    }

    val sizeExceededMessage = stringResource(Res.string.mypage_profile_edit_image_size_exceeded)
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

    Box(modifier = Modifier.fillMaxSize()) {
        MyPageProfileEditScreen(
            uiState = uiState,
            isPermissionDialogVisible = isPermissionDialogVisible,
            onAction = { action ->
                when (action) {
                    MyPageProfileEditAction.BackClick -> navigateUp()
                    MyPageProfileEditAction.SaveClick -> viewModel.saveProfile()
                    is MyPageProfileEditAction.ImageSourceSelect -> when (action.source) {
                        MyPageProfileImageSource.GALLERY -> imagePicker.launch()
                        MyPageProfileImageSource.CAMERA -> cameraCapturer.launch()
                        MyPageProfileImageSource.DEFAULT -> viewModel.clearImage()
                    }
                    MyPageProfileEditAction.PermissionDialogDismiss -> isPermissionDialogVisible = false
                    MyPageProfileEditAction.PermissionSettingsClick -> {
                        isPermissionDialogVisible = false
                        appSettingsOpener.open()
                    }
                }
            },
        )

        ProovLoadingOverlay(visible = uiState.isSaving)
    }
}

@Composable
private fun MyPageProfileEditScreen(
    uiState: MyPageProfileEditUiState,
    isPermissionDialogVisible: Boolean,
    onAction: (MyPageProfileEditAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val nicknameError = uiState.nicknameError
    var isImageSourceSheetVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = Proov.colors.neutral.n70)
            .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ProovTopbar(
            topBarTitle = stringResource(Res.string.mypage_profile_edit_topbar_title),
            onClickBack = { onAction(MyPageProfileEditAction.BackClick) },
        )

        // 포커스된 입력 칸 아래 오류 문구까지 키보드를 따라 함께 올라가게 한다
        ProovFieldScrollMargin {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                MyPageProfileImage(
                    profileImage = uiState.profileImage,
                    onClick = { isImageSourceSheetVisible = true },
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = stringResource(Res.string.mypage_profile_edit_nickname_label),
                    style = Proov.typography.label.l14,
                    color = Proov.colors.neutral.n700,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = HorizontalPadding),
                )

                Spacer(modifier = Modifier.height(8.dp))

                ProovTextField(
                    state = uiState.nickname,
                    placeholder = stringResource(Res.string.mypage_profile_edit_nickname_placeholder),
                    isError = nicknameError != null,
                    inputTransformation = NameInputTransformation,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = HorizontalPadding),
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = HorizontalPadding),
                    verticalAlignment = Alignment.Top,
                ) {
                    if (nicknameError != null) {
                        Text(
                            text = stringResource(nicknameError.messageRes()),
                            style = Proov.typography.body.b14,
                            color = Proov.colors.system.danger800,
                            maxLines = 1,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    Text(
                        text = stringResource(
                            Res.string.mypage_profile_edit_nickname_count,
                            uiState.normalizedNickname.length,
                        ),
                        style = Proov.typography.caption.c12,
                        color = if (nicknameError == null) Proov.colors.neutral.n300 else Proov.colors.system.danger800,
                        maxLines = 1,
                    )
                }
            }
        }

        ProovButton(
            text = stringResource(Res.string.mypage_profile_edit_save_action),
            onClick = { onAction(MyPageProfileEditAction.SaveClick) },
            modifier = Modifier
                .navigationBarsPadding()
                .imePadding()
                .fillMaxWidth()
                .padding(horizontal = HorizontalPadding)
                .padding(bottom = 50.dp),
            size = ProovButtonSize.Large,
            enabled = nicknameError == null,
        )
    }

    if (isImageSourceSheetVisible) {
        MyPageProfileImageBottomSheet(
            onSourceClick = { source ->
                isImageSourceSheetVisible = false
                onAction(MyPageProfileEditAction.ImageSourceSelect(source))
            },
            onDismiss = { isImageSourceSheetVisible = false },
        )
    }

    if (isPermissionDialogVisible) {
        ProovDialog(
            title = stringResource(Res.string.mypage_profile_edit_camera_permission_title),
            description = AnnotatedString(
                stringResource(Res.string.mypage_profile_edit_camera_permission_description),
            ),
            confirmAction = ProovConfirmAction(
                text = stringResource(Res.string.mypage_profile_edit_camera_permission_settings),
                onClick = { onAction(MyPageProfileEditAction.PermissionSettingsClick) },
            ),
            cancelAction = ProovCancelAction(
                text = stringResource(Res.string.mypage_profile_edit_camera_permission_cancel),
                onClick = { onAction(MyPageProfileEditAction.PermissionDialogDismiss) },
            ),
            onDismissRequest = { onAction(MyPageProfileEditAction.PermissionDialogDismiss) },
        )
    }
}

private fun MyPageNicknameError.messageRes(): StringResource = when (this) {
    MyPageNicknameError.TOO_SHORT -> Res.string.mypage_profile_edit_nickname_too_short_error
    MyPageNicknameError.TOO_LONG -> Res.string.mypage_profile_edit_nickname_too_long_error
    MyPageNicknameError.DUPLICATED -> Res.string.mypage_profile_edit_nickname_duplicated_error
}

@Composable
@Preview(showBackground = true)
private fun MyPageProfileEditScreenPreview() {
    ProovTheme {
        MyPageProfileEditScreen(
            uiState = MyPageProfileEditUiState(
                nickname = TextFieldState(initialText = "가나디 안경 빡빡빡 닦아주기"),
                savedNickname = "가나디 안경 빡빡빡 닦아주기",
            ),
            isPermissionDialogVisible = false,
            onAction = {},
        )
    }
}

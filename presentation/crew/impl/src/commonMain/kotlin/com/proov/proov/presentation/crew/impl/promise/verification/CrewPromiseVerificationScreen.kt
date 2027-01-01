package com.proov.proov.presentation.crew.impl.promise.verification

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.proov.proov.core.common.extension.collectSideEffect
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.component.dialog.ProovCancelAction
import com.proov.proov.core.designsystem.component.dialog.ProovConfirmAction
import com.proov.proov.core.designsystem.component.dialog.ProovDialog
import com.proov.proov.core.designsystem.component.loading.ProovLoadingOverlay
import com.proov.proov.core.designsystem.platform.rememberAppSettingsOpener
import com.proov.proov.core.designsystem.platform.rememberCameraCapturer
import com.proov.proov.core.designsystem.platform.rememberImagePicker
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.core.trigger.LocalGlobalUiEventTrigger
import com.proov.proov.core.trigger.model.SnackbarState
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseVerifyMethod
import com.proov.proov.presentation.crew.impl.promise.verification.complete.CrewPromiseVerificationCompleteScreen
import com.proov.proov.presentation.crew.impl.promise.verification.component.CrewPromiseVerificationCamera
import com.proov.proov.presentation.crew.impl.promise.verification.component.CrewPromiseVerificationCameraBottomSheet
import com.proov.proov.presentation.crew.impl.promise.verification.component.CrewPromiseVerificationHeader
import com.proov.proov.presentation.crew.impl.promise.verification.component.CrewPromiseVerificationText
import com.proov.proov.presentation.crew.impl.promise.verification.component.CrewPromiseVerificationTopbar
import com.proov.proov.presentation.crew.impl.promise.verification.model.CrewPromiseVerificationImageSource
import com.proov.proov.presentation.crew.impl.promise.verification.model.CrewPromiseVerificationPromiseUiModel
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.collections.immutable.toImmutableSet
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_not_member
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_camera_permission_cancel
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_camera_permission_description
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_camera_permission_settings
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_camera_permission_title
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_submit

@Composable
internal fun CrewPromiseVerificationRoute(
    promiseId: String,
    navigateUp: () -> Unit,
    navigateToMyVerification: (String) -> Unit,
    navigateToCrewDetail: () -> Unit,
    viewModel: CrewPromiseVerificationViewModel =
        assistedMetroViewModel<CrewPromiseVerificationViewModel, CrewPromiseVerificationViewModel.Factory> {
            create(promiseId)
        },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val globalUiEventTrigger = LocalGlobalUiEventTrigger.current
    val completed = uiState.completed
    var isPermissionDialogVisible by remember { mutableStateOf(false) }

    val imagePicker = rememberImagePicker(onPicked = viewModel::changeImage)
    val cameraCapturer = rememberCameraCapturer(
        onCaptured = viewModel::changeImage,
        onPermissionDenied = { isPermissionDialogVisible = true },
    )
    val appSettingsOpener = rememberAppSettingsOpener()

    viewModel.sideEffect.collectSideEffect { sideEffect ->
        when (sideEffect) {
            is CrewPromiseVerificationSideEffect.ShowToast -> globalUiEventTrigger.showToast(
                getString(sideEffect.message)
            )
            CrewPromiseVerificationSideEffect.CloseAsNotMember -> {
                globalUiEventTrigger.showSnackbar(SnackbarState.Info(getString(Res.string.crew_detail_not_member)))
                navigateUp()
            }
            is CrewPromiseVerificationSideEffect.CloseWithToast -> {
                globalUiEventTrigger.showToast(getString(sideEffect.message))
                navigateUp()
            }
        }
    }

    // 등록 후 뒤로 가면 같은 인증을 다시 등록할 수 있는 폼으로 돌아가므로 화면을 나간다
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = completed != null,
        onBackCompleted = navigateUp,
    )

    if (completed != null) {
        CrewPromiseVerificationCompleteScreen(
            completed = completed,
            navigateToMyVerification = { navigateToMyVerification(completed.verificationId) },
            navigateToCrewDetail = navigateToCrewDetail,
            onExitClick = navigateUp,
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CrewPromiseVerificationScreen(
            uiState = uiState,
            isPermissionDialogVisible = isPermissionDialogVisible,
            onAction = { action ->
                when (action) {
                    CrewPromiseVerificationAction.BackClick -> navigateUp()
                    is CrewPromiseVerificationAction.ImageSourceSelect -> when (action.source) {
                        CrewPromiseVerificationImageSource.CAMERA -> cameraCapturer.launch()
                        CrewPromiseVerificationImageSource.GALLERY -> imagePicker.launch()
                    }
                    CrewPromiseVerificationAction.PermissionDialogDismiss -> isPermissionDialogVisible = false
                    CrewPromiseVerificationAction.PermissionSettingsClick -> {
                        isPermissionDialogVisible = false
                        appSettingsOpener.open()
                    }
                    CrewPromiseVerificationAction.SubmitClick -> viewModel.submit()
                }
            },
        )

        ProovLoadingOverlay(visible = uiState.isSubmitting)
    }
}

@Composable
private fun CrewPromiseVerificationScreen(
    uiState: CrewPromiseVerificationUiState,
    isPermissionDialogVisible: Boolean,
    onAction: (CrewPromiseVerificationAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isImageSourceSheetVisible by remember { mutableStateOf(false) }
    // 글은 TextFieldState라 입력마다 바뀌므로 버튼 활성 여부가 바뀔 때만 다시 그린다
    // TODO: Compose runtime 1.13 이상으로 올리면 캐시가 필요 없는 가벼운 계산이므로 computedStateOf로 바꾼다
    val isSubmitEnabled by remember(uiState) { derivedStateOf { uiState.isSubmitEnabled } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                color = Proov.colors.neutral.n70,
            ),
    ) {
        CrewPromiseVerificationTopbar(
            navigateUp = { onAction(CrewPromiseVerificationAction.BackClick) },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            CrewPromiseVerificationHeader(
                promiseName = uiState.promise.promiseName,
                crewName = uiState.promise.crewName,
                dailyGoalCount = uiState.promise.dailyGoalCount,
                todayVerifiedCount = uiState.promise.todayVerifiedCount,
            )

            if (uiState.isPhotoVisible) {
                CrewPromiseVerificationCamera(
                    image = uiState.imageUri,
                    onClick = { isImageSourceSheetVisible = true },
                )
            }

            if (uiState.isTextVisible) {
                CrewPromiseVerificationText(
                    textFieldState = uiState.text,
                    // 글자마다 바뀌는 값이라 람다로 넘겨 입력 영역에서만 읽게 한다
                    textLength = { uiState.textLength },
                    error = { uiState.textError },
                )
            }
        }

        ProovButton(
            text = stringResource(Res.string.crew_promise_verification_submit),
            onClick = { onAction(CrewPromiseVerificationAction.SubmitClick) },
            modifier = Modifier
                .navigationBarsPadding()
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            size = ProovButtonSize.Large,
            enabled = isSubmitEnabled,
        )
    }

    if (isImageSourceSheetVisible) {
        CrewPromiseVerificationCameraBottomSheet(
            onSourceClick = { source ->
                isImageSourceSheetVisible = false
                onAction(CrewPromiseVerificationAction.ImageSourceSelect(source))
            },
            onDismiss = { isImageSourceSheetVisible = false },
        )
    }

    if (isPermissionDialogVisible) {
        ProovDialog(
            title = stringResource(Res.string.crew_promise_verification_camera_permission_title),
            description = AnnotatedString(
                stringResource(Res.string.crew_promise_verification_camera_permission_description)
            ),
            confirmAction = ProovConfirmAction(
                text = stringResource(Res.string.crew_promise_verification_camera_permission_settings),
                onClick = { onAction(CrewPromiseVerificationAction.PermissionSettingsClick) },
            ),
            cancelAction = ProovCancelAction(
                text = stringResource(Res.string.crew_promise_verification_camera_permission_cancel),
                onClick = { onAction(CrewPromiseVerificationAction.PermissionDialogDismiss) },
            ),
            onDismissRequest = { onAction(CrewPromiseVerificationAction.PermissionDialogDismiss) },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseVerificationScreenPreview() {
    ProovTheme {
        CrewPromiseVerificationScreen(
            uiState = CrewPromiseVerificationUiState(
                promise = CrewPromiseVerificationPromiseUiModel.fake(),
                inputMethods = CrewPromiseVerifyMethod.entries.toImmutableSet(),
                requiresAllMethods = true,
            ),
            isPermissionDialogVisible = false,
            onAction = {},
        )
    }
}

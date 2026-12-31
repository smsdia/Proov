package com.proov.proov.presentation.crew.impl.create

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.proov.proov.core.common.extension.collectSideEffect
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.component.loading.ProovLoadingOverlay
import com.proov.proov.core.designsystem.component.text.ProovTitleText
import com.proov.proov.core.designsystem.component.textfield.ProovFieldScrollMargin
import com.proov.proov.core.designsystem.platform.rememberImagePicker
import com.proov.proov.core.designsystem.platform.rememberTextCopier
import com.proov.proov.core.designsystem.platform.rememberTextSharer
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.core.trigger.LocalGlobalUiEventTrigger
import com.proov.proov.presentation.crew.impl.create.complete.CrewCompleteScreen
import com.proov.proov.presentation.crew.impl.create.component.CrewCreateSection
import com.proov.proov.presentation.crew.impl.create.component.CrewCreateTopbar
import com.proov.proov.presentation.crew.impl.create.component.CrewImageSection
import com.proov.proov.presentation.crew.impl.create.component.CrewMemberSection
import com.proov.proov.presentation.crew.impl.create.component.CrewNameSection
import com.proov.proov.presentation.crew.impl.create.invite.CrewInviteCodeDialog
import com.proov.proov.presentation.crew.impl.create.preview.CrewInvitePreviewScreen
import com.proov.proov.presentation.crew.impl.create.preview.component.CrewJoinLoadingDialog
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_mascot_eyes
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_create_action
import proov.presentation.crew.impl.generated.resources.crew_create_image_section_title
import proov.presentation.crew.impl.generated.resources.crew_create_invite_link
import proov.presentation.crew.impl.generated.resources.crew_create_member_section_title
import proov.presentation.crew.impl.generated.resources.crew_create_name_section_title
import proov.presentation.crew.impl.generated.resources.crew_create_subtitle
import proov.presentation.crew.impl.generated.resources.crew_create_title_badge
import proov.presentation.crew.impl.generated.resources.crew_create_title_line1
import proov.presentation.crew.impl.generated.resources.crew_create_title_suffix
import proov.presentation.crew.impl.generated.resources.crew_invite_code_copied
import proov.presentation.crew.impl.generated.resources.crew_invite_share_text
import proov.core.designsystem.generated.resources.Res as DesignRes

@Composable
internal fun CrewCreateRoute(
    isOnboarding: Boolean,
    startWithInviteCode: Boolean,
    navigateUp: () -> Unit,
    navigateToHome: () -> Unit,
    navigateToCrewDetail: (String) -> Unit,
    navigateToPromiseCreate: (String) -> Unit,
    viewModel: CrewCreateViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val createdCrew = uiState.createdCrew
    val invitePreview = uiState.invitePreview
    val imagePicker = rememberImagePicker(onPicked = viewModel::changeCrewImage)
    val globalUiEventTrigger = LocalGlobalUiEventTrigger.current
    val textCopier = rememberTextCopier()
    val textSharer = rememberTextSharer()
    val coroutineScope = rememberCoroutineScope()

    viewModel.sideEffect.collectSideEffect { sideEffect ->
        when (sideEffect) {
            is CrewCreateSideEffect.ShowToast -> globalUiEventTrigger.showToast(getString(sideEffect.message))
            is CrewCreateSideEffect.NavigateToCrewDetail -> navigateToCrewDetail(sideEffect.crewId)
        }
    }

    // 초대 코드 진입에서 생성 폼을 고른 여부
    var hasChosenCreate by rememberSaveable { mutableStateOf(false) }
    // 첫 진입과 프로세스 복원 시 다이얼로그 열기
    if (startWithInviteCode && !hasChosenCreate) {
        LaunchedEffect(Unit) {
            val state = viewModel.uiState.value
            if (!state.isInviteCodeDialogVisible && state.invitePreview == null) viewModel.showInviteCodeDialog()
        }
    }
    val exitsOnInviteClose = startWithInviteCode && !hasChosenCreate
    val closeInvitePreview = if (exitsOnInviteClose) navigateUp else viewModel::closeInvitePreview

    // 생성 폼과 미리보기 모두에서 열리므로 화면 분기 밖에 둔다
    if (uiState.isInviteCodeDialogVisible) {
        CrewInviteCodeDialog(
            code = uiState.inviteCode,
            isError = uiState.isInviteCodeError,
            isConfirmEnabled = uiState.isInviteCodeConfirmEnabled,
            onConfirm = viewModel::openInvitePreview,
            onDismissRequest = {
                viewModel.dismissInviteCodeDialog()
                if (exitsOnInviteClose && invitePreview == null) navigateUp()
            },
        )
    }

    // 생성이 끝난 뒤 뒤로 가면 같은 모임이 다시 만들어질 수 있는 폼으로 돌아가므로 홈으로 보내고, 미리보기에서는 생성 폼으로 돌아간다
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = createdCrew != null || invitePreview != null,
        onBackCompleted = if (createdCrew != null) navigateToHome else closeInvitePreview,
    )

    if (createdCrew != null) {
        CrewCompleteScreen(
            crewName = createdCrew.name,
            crewImageUri = createdCrew.imageUri,
            inviteCode = createdCrew.inviteCode,
            // Android 13 이상은 시스템이 복사 안내를 띄우므로 그 외에서만 토스트를 띄운다
            onClickCopyInviteCode = {
                textCopier.copy(createdCrew.inviteCode)
                if (!textCopier.showsSystemFeedback) {
                    coroutineScope.launch {
                        globalUiEventTrigger.showToast(getString(Res.string.crew_invite_code_copied))
                    }
                }
            },
            // 초대 시트와 같은 문구로 시스템 공유 시트를 연다
            onClickShareInviteCode = {
                coroutineScope.launch {
                    val shareText = getString(
                        Res.string.crew_invite_share_text,
                        createdCrew.name,
                        createdCrew.inviteCode,
                    )
                    textSharer.share(shareText, app = null)
                }
            },
            onClickFirstPromise = { navigateToPromiseCreate(createdCrew.crewId) },
            navigateToHome = navigateToHome,
        )
        return
    }

    if (invitePreview != null) {
        CrewInvitePreviewScreen(
            preview = invitePreview,
            onClickBack = closeInvitePreview,
            onClickInviteCode = viewModel::showInviteCodeDialog,
            onClickEnter = viewModel::joinInvitedCrew,
            onClickCreate = {
                hasChosenCreate = true
                viewModel.closeInvitePreview()
            },
        )
        if (uiState.isJoiningCrew) {
            CrewJoinLoadingDialog()
        }
        return
    }

    // 초대 코드 진입의 다이얼로그 배경
    if (exitsOnInviteClose) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Proov.colors.neutral.n70),
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CrewCreateScreen(
            uiState = uiState,
            // 회원가입 직후에만 모임 만들기를 건너뛰고 홈으로 갈 수 있다
            onClickLater = navigateToHome.takeIf { isOnboarding },
            onClickBack = navigateUp,
            onAction = { action ->
                when (action) {
                    CrewCreateAction.ImageClick -> imagePicker.launch()
                    CrewCreateAction.MemberMinusClick -> viewModel.changeMemberCount(-1)
                    CrewCreateAction.MemberPlusClick -> viewModel.changeMemberCount(1)
                    CrewCreateAction.CreateClick -> viewModel.createCrew()
                    CrewCreateAction.InviteCodeLinkClick -> viewModel.showInviteCodeDialog()
                }
            },
        )

        ProovLoadingOverlay(visible = uiState.isCreatingCrew)
    }
}

@Composable
private fun CrewCreateScreen(
    uiState: CrewCreateUiState,
    onClickLater: (() -> Unit)?,
    onClickBack: () -> Unit,
    onAction: (CrewCreateAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = Proov.colors.neutral.n70)
            .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CrewCreateTopbar(
            onClickLater = onClickLater,
            onClickBack = onClickBack,
        )

        // 포커스된 입력 칸 아래 오류 문구까지 키보드를 따라 함께 올라가게 한다
        ProovFieldScrollMargin {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.padding(horizontal = 20.dp)) {
                    ProovTitleText(
                        title = stringResource(Res.string.crew_create_title_line1),
                        badgeText = stringResource(Res.string.crew_create_title_badge),
                        suffix = stringResource(Res.string.crew_create_title_suffix),
                        modifier = Modifier.weight(1f),
                    )

                    Image(
                        imageVector = vectorResource(DesignRes.drawable.img_mascot_eyes),
                        contentDescription = null,
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(Res.string.crew_create_subtitle),
                    style = Proov.typography.caption.c12,
                    color = Proov.colors.neutral.n500,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                )

                Spacer(modifier = Modifier.height(24.dp))

                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    CrewCreateSection(
                        sectionTitleText = stringResource(Res.string.crew_create_image_section_title)
                    ) {
                        CrewImageSection(
                            imageUri = uiState.crewImageUri,
                            onClickImage = { onAction(CrewCreateAction.ImageClick) },
                        )
                    }

                    CrewCreateSection(
                        sectionTitleText = stringResource(Res.string.crew_create_name_section_title)
                    ) {
                        CrewNameSection(
                            name = uiState.crewName,
                            normalizedLength = uiState.normalizedCrewName.length,
                            error = uiState.crewNameError,
                        )
                    }

                    CrewCreateSection(
                        sectionTitleText = stringResource(Res.string.crew_create_member_section_title)
                    ) {
                        CrewMemberSection(
                            crewMemberCount = uiState.crewMemberCount,
                            onClickPlus = { onAction(CrewCreateAction.MemberPlusClick) },
                            onClickMinus = { onAction(CrewCreateAction.MemberMinusClick) },
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .imePadding()
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ProovButton(
                text = stringResource(Res.string.crew_create_action),
                onClick = { onAction(CrewCreateAction.CreateClick) },
                modifier = Modifier.fillMaxWidth(),
                size = ProovButtonSize.Large,
                enabled = uiState.isCreateEnabled,
            )

            Text(
                text = stringResource(Res.string.crew_create_invite_link),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n500,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAction(CrewCreateAction.InviteCodeLinkClick) },
            )
        }
    }
}

@Composable
@Preview(showBackground = true, widthDp = 360, heightDp = 800)
private fun CrewCreateScreenPreview() {
    ProovTheme {
        CrewCreateScreen(
            uiState = CrewCreateUiState(
                crewName = TextFieldState(initialText = "30분 아침 독서 모임"),
                crewMemberCount = 5,
            ),
            onClickLater = {},
            onClickBack = {},
            onAction = {},
        )
    }
}

@Composable
@Preview(showBackground = true, widthDp = 360, heightDp = 800)
private fun CrewCreateScreenEmptyPreview() {
    ProovTheme {
        CrewCreateScreen(
            uiState = CrewCreateUiState(),
            onClickLater = {},
            onClickBack = {},
            onAction = {},
        )
    }
}

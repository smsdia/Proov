package com.proov.proov.presentation.crew.impl.detail.member

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proov.proov.core.common.extension.bottomBorder
import com.proov.proov.core.common.extension.collectSideEffect
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonAppearance
import com.proov.proov.core.designsystem.component.button.ProovButtonTone
import com.proov.proov.core.designsystem.component.loading.ProovLoadingOverlay
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.core.trigger.LocalGlobalUiEventTrigger
import com.proov.proov.core.trigger.model.SnackbarState
import com.proov.proov.presentation.crew.impl.component.CrewInfoItem
import com.proov.proov.presentation.crew.impl.component.CrewInviteCodeBottomSheet
import com.proov.proov.presentation.crew.impl.detail.member.component.CrewKickDialog
import com.proov.proov.presentation.crew.impl.detail.member.component.CrewMemberEmpty
import com.proov.proov.presentation.crew.impl.detail.member.component.CrewMemberSectionTitle
import com.proov.proov.presentation.crew.impl.detail.member.component.CrewMemberTopbar
import com.proov.proov.presentation.crew.impl.detail.member.model.CrewMemberUiModel
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_not_member
import proov.presentation.crew.impl.generated.resources.crew_member_kick
import proov.presentation.crew.impl.generated.resources.crew_member_kick_done
import proov.presentation.crew.impl.generated.resources.crew_member_leader_section
import proov.presentation.crew.impl.generated.resources.crew_member_me
import proov.presentation.crew.impl.generated.resources.crew_member_me_leader
import proov.presentation.crew.impl.generated.resources.crew_member_participants
import proov.presentation.crew.impl.generated.resources.crew_member_section

private val HorizontalPadding = 20.dp
private val ItemPadding = PaddingValues(horizontal = 12.dp, vertical = 9.5.dp)

@Composable
internal fun CrewMemberRoute(
    crewId: String,
    navigateUp: () -> Unit,
    viewModel: CrewMemberViewModel = assistedMetroViewModel<CrewMemberViewModel, CrewMemberViewModel.Factory> {
        create(crewId)
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val globalUiEventTrigger = LocalGlobalUiEventTrigger.current

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.loadMembers()
    }

    viewModel.sideEffect.collectSideEffect { sideEffect ->
        when (sideEffect) {
            CrewMemberSideEffect.ShowKickCompletedSnackbar ->
                globalUiEventTrigger.showSnackbar(
                    SnackbarState.Success(getString(Res.string.crew_member_kick_done)),
                )
            is CrewMemberSideEffect.ShowToast -> globalUiEventTrigger.showToast(getString(sideEffect.message))
            CrewMemberSideEffect.CloseAsNotMember -> {
                globalUiEventTrigger.showSnackbar(SnackbarState.Info(getString(Res.string.crew_detail_not_member)))
                navigateUp()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CrewMemberScreen(
            uiState = uiState,
            onAction = { action ->
                when (action) {
                    CrewMemberAction.BackClick -> navigateUp()
                    is CrewMemberAction.KickClick -> viewModel.openKickDialog(action.memberId)
                    CrewMemberAction.KickDismiss -> viewModel.dismissKickDialog()
                    CrewMemberAction.KickConfirm -> viewModel.kickMember()
                    CrewMemberAction.InviteClick -> viewModel.openInviteSheet()
                    CrewMemberAction.InviteSheetDismiss -> viewModel.dismissInviteSheet()
                    CrewMemberAction.InviteCodeReissue -> viewModel.reissueInviteCode()
                }
            },
        )

        ProovLoadingOverlay(visible = uiState.isKicking)
    }
}

@Composable
private fun CrewMemberScreen(
    uiState: CrewMemberUiState,
    onAction: (CrewMemberAction) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        CrewMemberTopbar(
            onClickBack = { onAction(CrewMemberAction.BackClick) },
            onClickInvite = { onAction(CrewMemberAction.InviteClick) },
        )

        CrewMemberContent(
            uiState = uiState,
            onAction = onAction,
            onInviteClick = { onAction(CrewMemberAction.InviteClick) },
        )
    }

    uiState.inviteCode?.let { inviteCode ->
        CrewInviteCodeBottomSheet(
            crewName = uiState.crewName,
            inviteCode = inviteCode,
            onDismiss = { onAction(CrewMemberAction.InviteSheetDismiss) },
            onReissue = { onAction(CrewMemberAction.InviteCodeReissue) }.takeIf { uiState.isViewerLeader },
            message = uiState.inviteSheetMessage,
        )
    }

    uiState.kickTarget?.let { target ->
        CrewKickDialog(
            nickname = target.nickname,
            onConfirm = { onAction(CrewMemberAction.KickConfirm) },
            onDismiss = { onAction(CrewMemberAction.KickDismiss) },
        )
    }
}

@Composable
private fun CrewMemberContent(
    uiState: CrewMemberUiState,
    onAction: (CrewMemberAction) -> Unit,
    onInviteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = HorizontalPadding,
            top = 10.dp,
            end = HorizontalPadding,
            bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
        ),
    ) {
        item {
            CrewInfoItem(
                imageUrl = uiState.imageUrl,
                name = uiState.crewName,
                description = stringResource(Res.string.crew_member_participants, uiState.participantCount),
                descriptionStyle = Proov.typography.body.b14,
                descriptionColor = Proov.colors.neutral.n700,
                modifier = Modifier
                    .background(Proov.colors.neutral.n0, RoundedCornerShape(12.dp))
                    .padding(horizontal = 18.dp, vertical = 13.dp),
            )

            Spacer(modifier = Modifier.height(24.dp))

            uiState.leader?.let { leader ->
                CrewMemberSectionTitle(title = stringResource(Res.string.crew_member_leader_section))

                Spacer(modifier = Modifier.height(4.dp))

                CrewMemberItem(member = leader)

                Spacer(modifier = Modifier.height(8.dp))
            }

            CrewMemberSectionTitle(
                title = stringResource(Res.string.crew_member_section),
                count = uiState.members.size,
            )

            Spacer(modifier = Modifier.height(4.dp))
        }

        if (uiState.members.isEmpty()) {
            item {
                Spacer(modifier = Modifier.height(51.dp))

                CrewMemberEmpty(onClickInvite = onInviteClick)
            }
        } else {
            items(items = uiState.members, key = { it.memberId }) { member ->
                CrewMemberItem(
                    member = member,
                    onClickKick = if (uiState.isViewerLeader) {
                        { onAction(CrewMemberAction.KickClick(member.memberId)) }
                    } else {
                        null
                    },
                    modifier = Modifier
                        .bottomBorder(
                            color = Proov.colors.neutral.n200
                        )
                )
            }
        }
    }
}

/** [onClickKick]이 있을 때만 오른쪽에 내보내기 버튼을 보여 준다. 모임장 화면에서만 넘긴다. */
@Composable
private fun CrewMemberItem(
    member: CrewMemberUiModel,
    modifier: Modifier = Modifier,
    onClickKick: (() -> Unit)? = null,
) {
    CrewInfoItem(
        imageUrl = member.imageUrl,
        name = member.nickname,
        description = when {
            member.isMe && member.isLeader -> stringResource(Res.string.crew_member_me_leader)
            member.isMe -> stringResource(Res.string.crew_member_me)
            else -> null
        },
        modifier = modifier.padding(ItemPadding),
        trailing = onClickKick?.let { onClick ->
            {
                ProovButton(
                    text = stringResource(Res.string.crew_member_kick),
                    onClick = onClick,
                    appearance = ProovButtonAppearance.Outlined,
                    tone = ProovButtonTone.Danger,
                )
            }
        },
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun CrewMemberScreenPreview() {
    ProovTheme {
        CrewMemberScreen(
            uiState = CrewMemberUiState(
                crewName = "백엔드 취준방",
                leader = CrewMemberUiModel.fakeLeader(),
                members = CrewMemberUiModel.fakeMembers(),
            ),
            onAction = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun CrewMemberScreenEmptyPreview() {
    ProovTheme {
        CrewMemberScreen(
            uiState = CrewMemberUiState(
                crewName = "백엔드 취준방",
                leader = CrewMemberUiModel.fakeLeader(),
                members = persistentListOf(),
            ),
            onAction = {},
        )
    }
}

package com.proov.proov.presentation.crew.impl.detail.member

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.crew.model.CrewException
import com.proov.proov.domain.crew.repository.CrewRepository
import com.proov.proov.presentation.crew.impl.detail.member.model.toUiModel
import com.proov.proov.presentation.crew.impl.model.CrewInviteSheetMessage
import com.proov.proov.presentation.crew.impl.model.toCrewErrorMessage
import com.proov.proov.presentation.crew.impl.util.CloseOnce
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_error_network
import proov.presentation.crew.impl.generated.resources.crew_invite_code_error_ended
import proov.presentation.crew.impl.generated.resources.crew_invite_reissue_failed
import proov.presentation.crew.impl.generated.resources.crew_invite_reissued
import proov.presentation.crew.impl.generated.resources.crew_member_kick_error_ended
import proov.presentation.crew.impl.generated.resources.crew_member_kick_error_not_found
import proov.presentation.crew.impl.generated.resources.crew_member_kick_failed

/** [crewId]에 해당하는 모임의 멤버 관리 상태를 만드는 ViewModel. [Factory]로 모임 id를 넘겨 생성한다. */
@AssistedInject
class CrewMemberViewModel(@Assisted private val crewId: String, private val crewRepository: CrewRepository) :
    ViewModel() {
    private val uiStateFlow = MutableStateFlow(CrewMemberUiState())
    internal val uiState: StateFlow<CrewMemberUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<CrewMemberSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<CrewMemberSideEffect> = sideEffectChannel.receiveAsFlow()

    private var loadJob: Job? = null
    private var inviteJob: Job? = null
    private var reissueJob: Job? = null
    private val kickingMemberIds = mutableSetOf<String>()
    private val closeOnce = CloseOnce(sideEffectChannel)

    /** 모임 상세의 구성원을 다시 불러온다. 실패하면 이전 목록을 두고, 참여자가 아니면 화면을 닫는다. */
    internal fun loadMembers() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            crewRepository.getCrewDetail(crewId)
                .onSuccess { crew ->
                    val members = crew.members.map { it.toUiModel(crew.myMemberId) }
                    uiStateFlow.update { state ->
                        state.copy(
                            crewName = crew.name,
                            leader = members.firstOrNull { it.isLeader },
                            members = members.filterNot { it.isLeader }.toImmutableList(),
                        )
                    }
                }
                .onFailure { handleFailure(it) }
        }
    }

    /** 모임장만 내보내기를 열 수 있다. 없는 멤버이거나 모임장이 아니면 무시한다. */
    internal fun openKickDialog(
        memberId: String,
    ) {
        val state = uiState.value
        if (!state.isViewerLeader) return
        val target = state.members.firstOrNull { it.memberId == memberId } ?: return
        uiStateFlow.update { it.copy(kickTarget = target) }
    }

    internal fun dismissKickDialog() {
        uiStateFlow.update { it.copy(kickTarget = null) }
    }

    /**
     * 다이얼로그에서 고른 멤버를 내보낸다. 다이얼로그는 바로 닫고, 성공하면 목록에서 빼고 스낵바를 띄운다.
     * 이미 나간 멤버면 목록에서 빼고 안내한다. 다른 멤버는 앞선 요청이 끝나기 전에도 내보낼 수 있고,
     * 같은 멤버를 내보내는 중이면 다이얼로그만 닫는다. 고른 멤버가 없으면 무시한다.
     */
    internal fun kickMember() {
        val target = uiState.value.kickTarget ?: return
        dismissKickDialog()
        if (!kickingMemberIds.add(target.memberId)) return
        uiStateFlow.update { it.copy(isKicking = true) }
        viewModelScope.launch {
            val result = crewRepository.kickMember(crewId, target.memberId)
            kickingMemberIds.remove(target.memberId)
            uiStateFlow.update { it.copy(isKicking = kickingMemberIds.isNotEmpty()) }
            result
                .onSuccess {
                    removeMember(target.memberId)
                    sideEffectChannel.send(CrewMemberSideEffect.ShowKickCompletedSnackbar)
                }
                .onFailure { error ->
                    when (error) {
                        is CrewException.MemberNotFound -> {
                            removeMember(target.memberId)
                            sideEffectChannel.send(
                                CrewMemberSideEffect.ShowToast(Res.string.crew_member_kick_error_not_found),
                            )
                        }
                        is CrewException.NotFound -> closeOnce.send(CrewMemberSideEffect.CloseAsNotMember)
                        is CrewException.Ended ->
                            sideEffectChannel.send(
                                CrewMemberSideEffect.ShowToast(Res.string.crew_member_kick_error_ended)
                            )
                        is ProovException.NetworkUnavailable ->
                            sideEffectChannel.send(CrewMemberSideEffect.ShowToast(Res.string.crew_error_network))
                        else -> sideEffectChannel.send(
                            CrewMemberSideEffect.ShowToast(Res.string.crew_member_kick_failed)
                        )
                    }
                }
        }
    }

    private fun removeMember(
        memberId: String,
    ) {
        uiStateFlow.update { state ->
            state.copy(members = state.members.filterNot { it.memberId == memberId }.toImmutableList())
        }
    }

    /** 초대 코드는 재발급으로 바뀔 수 있어 시트를 열 때마다 새로 받아 온 뒤 연다. */
    internal fun openInviteSheet() {
        if (inviteJob?.isActive == true) return
        inviteJob = viewModelScope.launch {
            crewRepository.getInviteCode(crewId)
                .onSuccess { inviteCode -> uiStateFlow.update { it.copy(inviteCode = inviteCode) } }
                .onFailure { handleFailure(it) }
        }
    }

    internal fun dismissInviteSheet() {
        uiStateFlow.update { it.copy(inviteCode = null, inviteSheetMessage = null) }
    }

    /**
     * 모임장이 초대 코드를 재발급해 열린 시트의 코드를 바꾸고 시트 안에 결과를 띄운다. 이전 코드는 서버에서 바로 무효가 된다.
     * 참여자가 아니면 화면을 닫는다. 모임장이 아니거나 시트가 닫혔거나 요청 중이면 무시하고, 응답 전에 시트를 닫았으면 결과를 버린다.
     */
    internal fun reissueInviteCode() {
        val state = uiStateFlow.value
        if (!state.isViewerLeader || state.inviteCode == null || reissueJob?.isActive == true) return
        reissueJob = viewModelScope.launch {
            crewRepository.reissueInviteCode(crewId)
                .onSuccess { inviteCode ->
                    showInviteSheetMessage(Res.string.crew_invite_reissued) { it.copy(inviteCode = inviteCode) }
                }
                .onFailure { error ->
                    when (error) {
                        is CrewException.NotFound -> closeOnce.send(CrewMemberSideEffect.CloseAsNotMember)
                        is CrewException.Ended -> showInviteSheetMessage(Res.string.crew_invite_code_error_ended)
                        is ProovException.NetworkUnavailable -> showInviteSheetMessage(Res.string.crew_error_network)
                        else -> showInviteSheetMessage(Res.string.crew_invite_reissue_failed)
                    }
                }
        }
    }

    private fun showInviteSheetMessage(
        message: StringResource,
        transform: (CrewMemberUiState) -> CrewMemberUiState = { it },
    ) {
        uiStateFlow.update { state ->
            if (state.inviteCode ==
                null
            ) {
                state
            } else {
                transform(state).copy(inviteSheetMessage = CrewInviteSheetMessage(message))
            }
        }
    }

    /** 참여자가 아니면 화면을 한 번만 닫고, 그 외에는 안내한다. 로드와 시트 요청이 함께 404를 받아도 두 번 닫지 않는다. */
    private suspend fun handleFailure(
        error: Throwable,
    ) {
        when (error) {
            is CrewException.NotFound -> closeOnce.send(CrewMemberSideEffect.CloseAsNotMember)
            is CrewException.Ended ->
                sideEffectChannel.send(CrewMemberSideEffect.ShowToast(Res.string.crew_invite_code_error_ended))
            else -> sideEffectChannel.send(CrewMemberSideEffect.ShowToast(error.toCrewErrorMessage()))
        }
    }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(AppScope::class)
    fun interface Factory : ManualViewModelAssistedFactory {
        fun create(
            @Assisted crewId: String,
        ): CrewMemberViewModel
    }
}

package com.proov.proov.presentation.crew.impl.detail.member

import androidx.lifecycle.ViewModel
import com.proov.proov.presentation.crew.impl.detail.member.model.CrewMemberUiModel
import com.proov.proov.presentation.crew.impl.model.CrewUiModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

/** [crewId]에 해당하는 모임의 멤버 관리 상태를 만드는 ViewModel. [Factory]로 모임 id를 넘겨 생성한다. */
@AssistedInject
class CrewMemberViewModel(@Assisted private val crewId: String) : ViewModel() {
    // TODO: 서버 연동 시 crewId로 모임 상세를 조회하고 제거
    private val crew = CrewUiModel.fakes().firstOrNull { it.crewId == crewId }

    private val uiStateFlow = MutableStateFlow(
        CrewMemberUiState(
            crewName = crew?.name.orEmpty(),
            leader = CrewMemberUiModel.fakeLeader(),
            members = CrewMemberUiModel.fakeMembers(),
            inviteCode = crew?.inviteCode.orEmpty(),
        ),
    )
    internal val uiState: StateFlow<CrewMemberUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<CrewMemberSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<CrewMemberSideEffect> = sideEffectChannel.receiveAsFlow()

    internal fun openInviteSheet() {
        uiStateFlow.update { it.copy(isInviteSheetVisible = true) }
    }

    internal fun dismissInviteSheet() {
        uiStateFlow.update { it.copy(isInviteSheetVisible = false) }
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

    /** 다이얼로그에서 고른 멤버를 목록에서 제거하고 스낵바를 띄운다. 고른 멤버가 없으면 무시한다. */
    internal fun kickMember() {
        val target = uiState.value.kickTarget ?: return

        // TODO: 서버 연동 시 멤버 내보내기 API(모임 id, 멤버 id)를 호출하고 실패를 처리
        uiStateFlow.update { state ->
            state.copy(
                members = state.members.filterNot { it.memberId == target.memberId }.toImmutableList(),
                kickTarget = null,
            )
        }
        sideEffectChannel.trySend(CrewMemberSideEffect.ShowKickCompletedSnackbar)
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

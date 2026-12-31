package com.proov.proov.presentation.crew.impl.create

import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.domain.crew.model.CrewException
import com.proov.proov.domain.crew.repository.CrewRepository
import com.proov.proov.presentation.crew.impl.create.model.CrewCreatedUiModel
import com.proov.proov.presentation.crew.impl.create.model.CrewInviteStatus
import com.proov.proov.presentation.crew.impl.create.model.toUiModel
import com.proov.proov.presentation.crew.impl.model.toCrewErrorMessage
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class CrewCreateViewModel(private val crewRepository: CrewRepository) : ViewModel() {
    private val uiStateFlow = MutableStateFlow(CrewCreateUiState())
    internal val uiState: StateFlow<CrewCreateUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<CrewCreateSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<CrewCreateSideEffect> = sideEffectChannel.receiveAsFlow()

    private var inviteLookupJob: Job? = null

    /** 이름이 규칙에 맞을 때만 모임을 만들고, 성공하면 생성 완료 상태로 바꾼다. 사진은 아직 서버에 보내지 않는다. */
    internal fun createCrew() {
        val state = uiStateFlow.value
        if (!state.isCreateEnabled) return
        uiStateFlow.update { it.copy(isCreatingCrew = true) }

        viewModelScope.launch {
            // TODO: 사진 업로드 API 배포 후 대표 사진(coverPhotoId) 전송
            crewRepository.createCrew(name = state.normalizedCrewName, capacity = state.crewMemberCount)
                .onSuccess { created ->
                    val createdCrew = CrewCreatedUiModel(
                        crewId = created.id,
                        name = created.name,
                        imageUri = state.crewImageUri,
                        inviteCode = created.inviteCode,
                    )
                    uiStateFlow.update { it.copy(createdCrew = createdCrew) }
                }
                .onFailure { sideEffectChannel.send(CrewCreateSideEffect.ShowToast(it.toCrewErrorMessage())) }
            uiStateFlow.update { it.copy(isCreatingCrew = false) }
        }
    }

    /**
     * 초대 코드로 모임을 조회해 성공하면 다이얼로그를 닫고 미리보기를 연다.
     * 일치하는 모임이 없으면 다이얼로그에 오류를 보여 주고, 열려 있던 미리보기는 그대로 둔다.
     * 다이얼로그를 닫으면 조회를 취소하고, 조회 중에 코드를 고쳤으면 그 결과는 버린다.
     */
    internal fun openInvitePreview() {
        val state = uiStateFlow.value
        if (!state.isInviteCodeConfirmEnabled) return
        val inviteCode = state.normalizedInviteCode
        uiStateFlow.update { it.copy(isCheckingInviteCode = true) }

        inviteLookupJob = viewModelScope.launch {
            val result = crewRepository.getInvitation(inviteCode)
            uiStateFlow.update { it.copy(isCheckingInviteCode = false) }
            // 조회 중에 코드를 고쳤으면 고친 입력을 지우지 않도록 이전 코드의 결과는 버린다
            if (uiStateFlow.value.normalizedInviteCode != inviteCode) return@launch
            result
                .onSuccess { invitation ->
                    state.inviteCode.clearText()
                    uiStateFlow.update {
                        it.copy(
                            isInviteCodeDialogVisible = false,
                            invitePreview = invitation.toUiModel(inviteCode),
                            notFoundInviteCode = null,
                        )
                    }
                }
                .onFailure { error ->
                    when (error) {
                        is CrewException.InviteCodeNotFound, is CrewException.NotFound ->
                            uiStateFlow.update { it.copy(notFoundInviteCode = inviteCode) }
                        else -> sideEffectChannel.send(CrewCreateSideEffect.ShowToast(error.toCrewErrorMessage()))
                    }
                }
        }
    }

    internal fun closeInvitePreview() {
        uiStateFlow.update { it.copy(invitePreview = null) }
    }

    /**
     * 미리보기의 모임에 입장하고, 성공하면 모임 상세로 보낸다. 이미 참여 중이어도 서버의 최종 검사를 따른다.
     * 거절되면 미리보기에 머물러 사유를 보여 주고 입장하기를 막는다.
     * 서버가 이미 입장을 처리했을 수 있어 요청 중에는 취소할 수 없다.
     */
    internal fun joinInvitedCrew() {
        val state = uiStateFlow.value
        val preview = state.invitePreview ?: return
        if (state.isJoiningCrew || !preview.status.isEnterEnabled) return
        uiStateFlow.update { it.copy(isJoiningCrew = true) }

        viewModelScope.launch {
            crewRepository.joinCrew(crewId = preview.crewId, inviteCode = preview.inviteCode)
                .onSuccess { crewId -> sideEffectChannel.send(CrewCreateSideEffect.NavigateToCrewDetail(crewId)) }
                .onFailure { error ->
                    val rejectedStatus = error.toRejectedStatus()
                    if (rejectedStatus == null) {
                        sideEffectChannel.send(CrewCreateSideEffect.ShowToast(error.toCrewErrorMessage()))
                    } else {
                        uiStateFlow.update { it.copy(invitePreview = it.invitePreview?.copy(status = rejectedStatus)) }
                    }
                }
            uiStateFlow.update { it.copy(isJoiningCrew = false) }
        }
    }

    /** 초대 코드 다이얼로그를 연다. 미리보기에서 다시 열면 지금 코드를 미리 채운다. */
    internal fun showInviteCodeDialog() {
        uiStateFlow.value.invitePreview?.let { uiStateFlow.value.inviteCode.setTextAndPlaceCursorAtEnd(it.inviteCode) }
        uiStateFlow.update { it.copy(isInviteCodeDialogVisible = true) }
    }

    /** 다이얼로그를 닫고 진행 중인 조회를 취소한다. */
    internal fun dismissInviteCodeDialog() {
        inviteLookupJob?.cancel()
        uiStateFlow.value.inviteCode.clearText()
        uiStateFlow.update {
            it.copy(isInviteCodeDialogVisible = false, notFoundInviteCode = null, isCheckingInviteCode = false)
        }
    }

    internal fun changeCrewImage(
        imageUri: String,
    ) {
        uiStateFlow.update { it.copy(crewImageUri = imageUri) }
    }

    internal fun changeMemberCount(
        delta: Int,
    ) {
        uiStateFlow.update {
            it.copy(
                crewMemberCount = (it.crewMemberCount + delta).coerceIn(CREW_MEMBER_MIN_COUNT, CREW_MEMBER_MAX_COUNT)
            )
        }
    }
}

private fun Throwable.toRejectedStatus(): CrewInviteStatus? = when (this) {
    is CrewException.CapacityReached -> CrewInviteStatus.Full
    is CrewException.InviteCodeChanged -> CrewInviteStatus.CodeChanged
    is CrewException.Ended, is CrewException.NotFound -> CrewInviteStatus.Deleted
    else -> null
}

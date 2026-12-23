package com.proov.proov.presentation.crew.impl.create

import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.ViewModel
import com.proov.proov.presentation.crew.impl.create.model.CrewCreatedUiModel
import com.proov.proov.presentation.crew.impl.create.model.CrewInvitePreviewUiModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class CrewCreateViewModel : ViewModel() {
    private val uiStateFlow = MutableStateFlow(CrewCreateUiState())
    internal val uiState: StateFlow<CrewCreateUiState> = uiStateFlow.asStateFlow()

    /** 이름이 규칙에 맞을 때만 생성 완료 상태로 바꾼다. */
    internal fun createCrew() {
        uiStateFlow.update {
            if (!it.isCreateEnabled) return@update it
            // TODO: 서버 연동 시 모임 생성 API를 호출하고 응답으로 createdCrew를 채운다
            it.copy(createdCrew = CrewCreatedUiModel.fake(name = it.normalizedCrewName, imageUri = it.crewImageUri))
        }
    }

    /** 유효한 초대 코드일 때만 다이얼로그를 닫고 미리보기 상태로 바꾼다. */
    internal fun openInvitePreview() {
        val state = uiStateFlow.value
        if (!state.isInviteCodeValid) return
        // TODO: 서버 연동 시 초대 코드로 모임을 조회하고 응답으로 미리보기를 채운다
        val preview = CrewInvitePreviewUiModel.fake(state.normalizedInviteCode)
        state.inviteCode.clearText()
        uiStateFlow.update { it.copy(isInviteCodeDialogVisible = false, invitePreview = preview) }
    }

    internal fun closeInvitePreview() {
        uiStateFlow.update { it.copy(invitePreview = null) }
    }

    /** 미리보기의 모임에 입장한다. 요청 중에는 로딩 다이얼로그를 띄운다. */
    internal fun joinInvitedCrew() {
        if (uiStateFlow.value.isJoiningCrew) return
        // TODO: 서버 연동 시 모임 입장 API(POST /groups/{groupId}/members)를 호출하고, 끝나면 해제한 뒤 모임 화면으로 이동
        uiStateFlow.update { it.copy(isJoiningCrew = true) }
    }

    /** 뒤로 가기로 입장 대기를 그만둔다. */
    internal fun cancelJoinCrew() {
        uiStateFlow.update { it.copy(isJoiningCrew = false) }
    }

    internal fun showInviteCodeDialog() {
        uiStateFlow.update { it.copy(isInviteCodeDialogVisible = true) }
    }

    internal fun dismissInviteCodeDialog() {
        uiStateFlow.value.inviteCode.clearText()
        uiStateFlow.update { it.copy(isInviteCodeDialogVisible = false) }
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

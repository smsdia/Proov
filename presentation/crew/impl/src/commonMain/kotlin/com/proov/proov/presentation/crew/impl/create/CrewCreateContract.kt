package com.proov.proov.presentation.crew.impl.create

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import com.proov.proov.core.common.util.NameLengthError
import com.proov.proov.core.common.util.normalizeName
import com.proov.proov.core.common.util.validateNameLength
import com.proov.proov.presentation.crew.impl.create.invite.extractInviteCode
import com.proov.proov.presentation.crew.impl.create.invite.isValidInviteCode
import com.proov.proov.presentation.crew.impl.create.model.CrewCreatedUiModel
import com.proov.proov.presentation.crew.impl.create.model.CrewInvitePreviewUiModel

internal const val CREW_MEMBER_MIN_COUNT = 1
internal const val CREW_MEMBER_MAX_COUNT = 10

/**
 * @property crewMemberCount 모임 최대 멤버 수. ViewModel이 [CREW_MEMBER_MIN_COUNT]부터 [CREW_MEMBER_MAX_COUNT]까지로 제한한다.
 * @property inviteCode 초대 코드 입력 다이얼로그의 입력값. 대문자 변환과 링크에서 코드 추출은 입력 필터가 처리한다.
 * @property createdCrew 모임 생성에 성공한 결과. 값이 있으면 생성 폼 대신 생성 완료 화면을 그린다.
 * @property invitePreview 입력한 초대 코드로 조회한 모임. 값이 있으면 생성 폼 대신 모임 미리보기 화면을 그린다.
 * @property isJoiningCrew 미리보기에서 입장하기를 눌러 입장 요청 중이면 `true`. 로딩 다이얼로그를 띄운다.
 */
@Stable
internal data class CrewCreateUiState(
    val crewName: TextFieldState = TextFieldState(),
    val crewImageUri: String = "",
    val crewMemberCount: Int = CREW_MEMBER_MIN_COUNT,
    val isInviteCodeDialogVisible: Boolean = false,
    val inviteCode: TextFieldState = TextFieldState(),
    val createdCrew: CrewCreatedUiModel? = null,
    val invitePreview: CrewInvitePreviewUiModel? = null,
    val isJoiningCrew: Boolean = false,
) {
    val normalizedCrewName: String
        get() = normalizeName(crewName.text)

    val crewNameError: NameLengthError?
        get() = validateNameLength(normalizedCrewName)

    val isCreateEnabled: Boolean
        get() = crewNameError == null

    val normalizedInviteCode: String
        get() = extractInviteCode(inviteCode.text)

    val isInviteCodeValid: Boolean
        get() = isValidInviteCode(normalizedInviteCode)

    /** 입력이 있는데 형식이 올바르지 않을 때만 오류로 본다. 비어 있는 상태는 오류가 아니다. */
    val isInviteCodeError: Boolean
        get() = normalizedInviteCode.isNotEmpty() && !isInviteCodeValid
}

/** 모임 생성 화면에서 ViewModel이나 내비게이션으로 보내는 사용자 입력. */
internal sealed interface CrewCreateAction {
    data object ImageClick : CrewCreateAction

    data object MemberMinusClick : CrewCreateAction

    data object MemberPlusClick : CrewCreateAction

    data object CreateClick : CrewCreateAction

    data object InviteCodeLinkClick : CrewCreateAction

    data object InviteCodeConfirmClick : CrewCreateAction

    data object InviteCodeDialogDismiss : CrewCreateAction
}

package com.proov.proov.presentation.crew.impl.create

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import com.proov.proov.core.common.util.NameLengthRule
import com.proov.proov.core.common.util.TextLengthError
import com.proov.proov.core.common.util.normalizeName
import com.proov.proov.presentation.crew.impl.create.invite.extractInviteCode
import com.proov.proov.presentation.crew.impl.create.invite.isValidInviteCode
import com.proov.proov.presentation.crew.impl.create.model.CrewCreatedUiModel
import com.proov.proov.presentation.crew.impl.create.model.CrewInvitePreviewUiModel
import org.jetbrains.compose.resources.StringResource

internal const val CREW_MEMBER_MIN_COUNT = 1
internal const val CREW_MEMBER_MAX_COUNT = 10

/**
 * @property crewMemberCount 모임 최대 멤버 수. ViewModel이 [CREW_MEMBER_MIN_COUNT]부터 [CREW_MEMBER_MAX_COUNT]까지로 제한한다.
 * @property inviteCode 초대 코드 입력 다이얼로그의 입력값. 대문자 변환과 링크에서 코드 추출은 입력 필터가 처리한다.
 * @property createdCrew 모임 생성에 성공한 결과. 값이 있으면 생성 폼 대신 생성 완료 화면을 그린다.
 * @property invitePreview 입력한 초대 코드로 조회한 모임. 값이 있으면 생성 폼 대신 모임 미리보기 화면을 그린다.
 * @property isJoiningCrew 미리보기에서 입장하기를 눌러 입장 요청 중이면 `true`. 로딩 다이얼로그를 띄운다.
 * @property isCreatingCrew 모임 생성 요청 중이면 `true`. 이때 만들기 버튼을 다시 누를 수 없다.
 * @property isCheckingInviteCode 초대 코드로 모임을 조회하는 중이면 `true`. 입력 완료 버튼을 누를 수 없다.
 * @property notFoundInviteCode 조회했지만 일치하는 모임이 없던 코드. 입력값이 이 코드와 같은 동안 오류를 보여 준다.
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
    val isCreatingCrew: Boolean = false,
    val isCheckingInviteCode: Boolean = false,
    val notFoundInviteCode: String? = null,
) {
    val normalizedCrewName: String
        get() = normalizeName(crewName.text)

    /** 입력이 있을 때만 오류로 본다. 처음부터 빈 칸에 오류를 보이지 않기 위해서다. */
    val crewNameError: TextLengthError?
        get() = if (crewName.text.isEmpty()) null else NameLengthRule.validate(normalizedCrewName)

    /** 빈 칸은 오류를 보이지 않을 뿐 규칙에 맞지 않으므로 만들기를 막는다. */
    val isCreateEnabled: Boolean
        get() = NameLengthRule.validate(normalizedCrewName) == null && !isCreatingCrew

    val normalizedInviteCode: String
        get() = extractInviteCode(inviteCode.text)

    val isInviteCodeValid: Boolean
        get() = isValidInviteCode(normalizedInviteCode)

    /** 입력이 있는데 형식이 올바르지 않거나 조회 결과 없는 코드일 때만 오류로 본다. 비어 있는 상태는 오류가 아니다. */
    val isInviteCodeError: Boolean
        get() = normalizedInviteCode.isNotEmpty() &&
            (!isInviteCodeValid || normalizedInviteCode == notFoundInviteCode)

    val isInviteCodeConfirmEnabled: Boolean
        get() = isInviteCodeValid && !isInviteCodeError && !isCheckingInviteCode
}

internal sealed interface CrewCreateSideEffect {
    data class ShowToast(val message: StringResource) : CrewCreateSideEffect

    data class NavigateToCrewDetail(val crewId: String) : CrewCreateSideEffect
}

/** 모임 생성 화면에서 ViewModel이나 내비게이션으로 보내는 사용자 입력. */
internal sealed interface CrewCreateAction {
    data object ImageClick : CrewCreateAction

    data object MemberMinusClick : CrewCreateAction

    data object MemberPlusClick : CrewCreateAction

    data object CreateClick : CrewCreateAction

    data object InviteCodeLinkClick : CrewCreateAction
}

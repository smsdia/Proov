package com.proov.proov.presentation.crew.impl.create.model

import org.jetbrains.compose.resources.StringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_create_invite_preview_guide_create
import proov.presentation.crew.impl.generated.resources.crew_create_invite_preview_guide_new_code
import proov.presentation.crew.impl.generated.resources.crew_create_invite_preview_status_code_changed
import proov.presentation.crew.impl.generated.resources.crew_create_invite_preview_status_deleted
import proov.presentation.crew.impl.generated.resources.crew_create_invite_preview_status_full
import proov.presentation.crew.impl.generated.resources.crew_create_invite_preview_status_joinable
import proov.presentation.crew.impl.generated.resources.crew_create_invite_preview_status_joined

/**
 * 초대 코드로 조회한 모임에 입장할 수 있는 상태인지 구분한다. 입장이 거절되면 응답 코드에 맞는 상태로 바뀐다.
 *
 * @property reason 입장할 수 없거나 주의할 이유. 빨간 글씨로 보여 준다
 * @property guide 이어서 할 일 안내. 회색 글씨로 보여 준다
 * @property isEnterEnabled 입장하기 버튼을 누를 수 있는지 여부
 * @property showsCreateAction 모임 만들기 버튼을 보여 줄지 여부
 */
internal enum class CrewInviteStatus(
    val reason: StringResource?,
    val guide: StringResource?,
    val isEnterEnabled: Boolean,
    val showsCreateAction: Boolean,
) {
    Joinable(
        reason = null,
        guide = Res.string.crew_create_invite_preview_status_joinable,
        isEnterEnabled = true,
        showsCreateAction = false,
    ),
    AlreadyJoined(
        reason = Res.string.crew_create_invite_preview_status_joined,
        guide = null,
        isEnterEnabled = true,
        showsCreateAction = false,
    ),
    Full(
        reason = Res.string.crew_create_invite_preview_status_full,
        guide = Res.string.crew_create_invite_preview_guide_create,
        isEnterEnabled = false,
        showsCreateAction = true,
    ),
    CodeChanged(
        reason = Res.string.crew_create_invite_preview_status_code_changed,
        guide = Res.string.crew_create_invite_preview_guide_new_code,
        isEnterEnabled = false,
        showsCreateAction = false,
    ),
    Deleted(
        reason = Res.string.crew_create_invite_preview_status_deleted,
        guide = Res.string.crew_create_invite_preview_guide_create,
        isEnterEnabled = false,
        showsCreateAction = true,
    ),
}

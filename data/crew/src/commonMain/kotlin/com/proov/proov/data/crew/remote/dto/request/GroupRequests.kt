package com.proov.proov.data.crew.remote.dto.request

import kotlinx.serialization.Serializable

@Serializable
internal data class CreateGroupRequest(val name: String, val capacity: Int)

/** 초대 코드 조회와 모임 입장이 함께 쓰는 요청. */
@Serializable
internal data class InviteCodeRequest(val inviteCode: String)

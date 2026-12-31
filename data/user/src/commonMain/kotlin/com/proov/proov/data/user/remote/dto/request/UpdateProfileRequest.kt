package com.proov.proov.data.user.remote.dto.request

import kotlinx.serialization.Serializable

/** 프로필 수정 요청. dev 서버는 닉네임만 받는다. */
@Serializable
internal data class UpdateProfileRequest(val nickname: String)

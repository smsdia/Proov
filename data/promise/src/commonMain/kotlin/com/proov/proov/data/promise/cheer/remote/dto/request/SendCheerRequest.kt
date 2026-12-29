package com.proov.proov.data.promise.cheer.remote.dto.request

import kotlinx.serialization.Serializable

/** 공약 응원과 인증 응원이 함께 쓰는 요청 본문. [cheerType]은 `CheerType`의 이름이다. */
@Serializable
internal data class SendCheerRequest(val cheerType: String)

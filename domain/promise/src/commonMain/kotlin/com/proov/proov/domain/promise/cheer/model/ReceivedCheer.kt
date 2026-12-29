package com.proov.proov.domain.promise.cheer.model

/** 공약과 그 인증에 받은 응원을 [type]별로 합친 횟수. */
data class ReceivedCheer(val type: CheerType, val count: Int)

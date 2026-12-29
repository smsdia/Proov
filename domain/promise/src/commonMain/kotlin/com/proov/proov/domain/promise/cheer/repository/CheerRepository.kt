package com.proov.proov.domain.promise.cheer.repository

import com.proov.proov.domain.promise.cheer.model.CheerType
import com.proov.proov.domain.promise.cheer.model.ReceivedCheer

/**
 * 응원 계약. 캐시 없이 매번 서버에 요청한다. 실패는 [CheerException][com.proov.proov.domain.promise.cheer.model.CheerException]과
 * `ProovException`으로 전달한다. 공약과 인증은 id로만 가리킨다.
 */
interface CheerRepository {
    /**
     * 같은 모임 친구의 공약에 응원을 보낸다. 보낸 사람의 날짜로 하루 한 번이다.
     * 거절되면 `CheerException.AlreadySent`, `SelfCheer`, `TargetNotFound`, `NotMember`, `CrewEnded` 중 하나로 실패한다.
     */
    suspend fun sendPromiseCheer(
        promiseId: String,
        type: CheerType,
    ): Result<Unit>

    /**
     * 같은 모임 친구의 인증 한 건에 응원을 보낸다. 인증마다 한 번이며 공약 응원과 따로 센다.
     * 거절되면 [sendPromiseCheer]와 같은 실패로 끝난다.
     */
    suspend fun sendVerificationCheer(
        verificationId: String,
        type: CheerType,
    ): Result<Unit>

    /** 공약과 그 인증에 받은 응원의 종류별 합계. 최근에 받은 종류가 앞이며 받은 적 없는 종류는 빠진다. */
    suspend fun getReceivedCheers(
        promiseId: String,
    ): Result<List<ReceivedCheer>>
}

package com.proov.proov.domain.promise.repository

import com.proov.proov.core.model.paging.CursorPage
import com.proov.proov.domain.promise.model.PromiseVerificationGroup
import com.proov.proov.domain.promise.model.PromiseVerificationPage
import com.proov.proov.domain.promise.model.RegisteredVerification
import com.proov.proov.domain.promise.model.VerificationDetail

/**
 * 인증 계약. 캐시 없이 매번 서버에 요청한다. 실패는 [PromiseException][com.proov.proov.domain.promise.model.PromiseException]과
 * `ProovException`으로 전달한다. 목록은 최신순이고 [cursor]가 `null`이면 첫 페이지를 읽는다.
 */
interface VerificationRepository {
    /**
     * 내 공약에 인증을 등록한다. 시각과 날짜는 서버가 요청을 받은 때로 기록한다.
     * 거절되면 `PromiseException.OutsidePeriod`, `MethodMismatch`, `CrewEnded`, `NotMember`, `PromiseNotFound` 중 하나로 실패한다.
     *
     * @param content 글 인증. 앞뒤 공백을 뺀 뒤 15~300자이며, 글을 쓰지 않았으면 `null`
     */
    suspend fun registerVerification(
        promiseId: String,
        content: String?,
    ): Result<RegisteredVerification>

    /** 같은 모임 참여자가 보는 공약의 인증 기록과 작성자 정보. 나의 인증 기록의 공약별 커서로도 이어 읽는다. */
    suspend fun getPromiseVerifications(
        promiseId: String,
        cursor: String?,
        size: Int,
    ): Result<PromiseVerificationPage>

    /** 인증 한 건의 상세와 응원 여부. */
    suspend fun getVerificationDetail(
        verificationId: String,
    ): Result<VerificationDetail>

    /** 인증이 있는 내 공약을 최근 인증순으로 묶은 기록. 공약마다 최신 인증 [recordSize]건까지 담는다. */
    suspend fun getMyVerifications(
        cursor: String?,
        size: Int,
        recordSize: Int,
    ): Result<CursorPage<PromiseVerificationGroup>>
}

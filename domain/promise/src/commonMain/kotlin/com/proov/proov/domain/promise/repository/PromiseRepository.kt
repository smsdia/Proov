package com.proov.proov.domain.promise.repository

import com.proov.proov.domain.promise.model.PromiseDeletionPreview
import com.proov.proov.domain.promise.model.PromiseDetail
import com.proov.proov.domain.promise.model.PromiseSettings
import com.proov.proov.domain.promise.model.PromiseSummary
import com.proov.proov.domain.promise.model.SavedPromise

/**
 * 공약 계약. 캐시 없이 매번 서버에 요청한다. 실패는 [PromiseException][com.proov.proov.domain.promise.model.PromiseException]과
 * `ProovException`으로 전달한다.
 */
interface PromiseRepository {
    /**
     * [crewId] 모임에 [settings]로 공약을 만든다. 주간 공약은 서버가 첫 주를 보정할 수 있어 저장된 날짜를 응답에서 읽는다.
     * 시작일이 지났으면 `PromiseException.StartDateInvalid`.
     */
    suspend fun createPromise(
        crewId: String,
        settings: PromiseSettings,
    ): Result<SavedPromise>

    /**
     * 내 공약을 [settings]로 고친다. 시작일은 처음 저장된 값을 그대로 보내야 한다.
     * 거절되면 `PromiseException.RevisionLimit`, `EndDatePassed`, `StartDateImmutable` 중 하나로 실패한다.
     */
    suspend fun updatePromise(
        promiseId: String,
        settings: PromiseSettings,
    ): Result<SavedPromise>

    /** 내 공약의 설정과 이번 주 진행 상황. 작성자가 아니면 `PromiseException.NotMember`. */
    suspend fun getPromiseDetail(
        promiseId: String,
    ): Result<PromiseDetail>

    /** 공약 상세 상단 카드의 요약. */
    suspend fun getPromiseSummary(
        promiseId: String,
    ): Result<PromiseSummary>

    /** 내 공약을 지우기 전에 함께 사라질 기록 수. */
    suspend fun getDeletionPreview(
        promiseId: String,
    ): Result<PromiseDeletionPreview>

    /** 내 공약과 그 인증, 응원을 지운다. */
    suspend fun deletePromise(
        promiseId: String,
    ): Result<Unit>
}

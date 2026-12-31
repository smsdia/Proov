package com.proov.proov.data.promise.repository

import com.proov.proov.data.promise.remote.dto.request.toCreateDto
import com.proov.proov.data.promise.remote.dto.request.toUpdateDto
import com.proov.proov.data.promise.remote.service.PromiseService
import com.proov.proov.domain.promise.model.PromiseDeletionPreview
import com.proov.proov.domain.promise.model.PromiseDetail
import com.proov.proov.domain.promise.model.PromiseSettings
import com.proov.proov.domain.promise.model.PromiseSummary
import com.proov.proov.domain.promise.model.SavedPromise
import com.proov.proov.domain.promise.repository.PromiseRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

/** 상태를 갖지 않고 매번 서버에 요청한다. */
@Inject
@ContributesBinding(AppScope::class)
class PromiseRepositoryImpl internal constructor(private val service: PromiseService) : PromiseRepository {
    override suspend fun createPromise(
        crewId: String,
        settings: PromiseSettings,
    ): Result<SavedPromise> = request { service.createPromise(settings.toCreateDto(crewId)).toDomain() }

    override suspend fun updatePromise(
        promiseId: String,
        settings: PromiseSettings,
    ): Result<SavedPromise> = request { service.updatePromise(promiseId, settings.toUpdateDto()).toDomain() }

    override suspend fun getPromiseDetail(
        promiseId: String,
    ): Result<PromiseDetail> = request { service.getPromiseDetail(promiseId).toDomain() }

    override suspend fun getPromiseSummary(
        promiseId: String,
    ): Result<PromiseSummary> = request { service.getPromiseSummary(promiseId).toDomain() }

    override suspend fun getDeletionPreview(
        promiseId: String,
    ): Result<PromiseDeletionPreview> = request { service.getDeletionPreview(promiseId).toDomain() }

    override suspend fun deletePromise(
        promiseId: String,
    ): Result<Unit> = request { service.deletePromise(promiseId) }
}

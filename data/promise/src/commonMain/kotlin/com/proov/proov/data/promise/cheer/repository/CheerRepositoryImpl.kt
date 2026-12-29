package com.proov.proov.data.promise.cheer.repository

import com.proov.proov.data.promise.cheer.remote.dto.request.SendCheerRequest
import com.proov.proov.data.promise.cheer.remote.dto.response.toDomain
import com.proov.proov.data.promise.cheer.remote.service.CheerService
import com.proov.proov.domain.promise.cheer.model.CheerType
import com.proov.proov.domain.promise.cheer.model.ReceivedCheer
import com.proov.proov.domain.promise.cheer.repository.CheerRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

/** 상태를 갖지 않고 매번 서버에 요청한다. */
@Inject
@ContributesBinding(AppScope::class)
class CheerRepositoryImpl internal constructor(private val service: CheerService) : CheerRepository {
    override suspend fun sendPromiseCheer(
        promiseId: String,
        type: CheerType,
    ): Result<Unit> = cheerRequest { service.sendPromiseCheer(promiseId, SendCheerRequest(type.name)) }

    override suspend fun sendVerificationCheer(
        verificationId: String,
        type: CheerType,
    ): Result<Unit> = cheerRequest { service.sendVerificationCheer(verificationId, SendCheerRequest(type.name)) }

    override suspend fun getReceivedCheers(
        promiseId: String,
    ): Result<List<ReceivedCheer>> = cheerRequest { service.getReceivedCheers(promiseId).toDomain() }
}

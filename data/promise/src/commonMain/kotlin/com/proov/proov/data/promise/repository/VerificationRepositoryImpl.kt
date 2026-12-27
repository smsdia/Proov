package com.proov.proov.data.promise.repository

import com.proov.proov.data.promise.remote.dto.request.RegisterVerificationRequest
import com.proov.proov.data.promise.remote.service.PromiseService
import com.proov.proov.domain.promise.model.CursorPage
import com.proov.proov.domain.promise.model.PromiseVerificationGroup
import com.proov.proov.domain.promise.model.RegisteredVerification
import com.proov.proov.domain.promise.model.VerificationDetail
import com.proov.proov.domain.promise.model.VerificationRecord
import com.proov.proov.domain.promise.repository.VerificationRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

/** 상태를 갖지 않고 매번 서버에 요청한다. */
@Inject
@ContributesBinding(AppScope::class)
class VerificationRepositoryImpl internal constructor(private val service: PromiseService) : VerificationRepository {
    // TODO: 사진 업로드 API 배포 후 photoId를 함께 보낸다
    override suspend fun registerVerification(
        promiseId: String,
        content: String?,
    ): Result<RegisteredVerification> = request {
        service.registerVerification(promiseId, RegisterVerificationRequest(content = content)).toDomain()
    }

    override suspend fun getPromiseVerifications(
        promiseId: String,
        cursor: String?,
        size: Int,
    ): Result<CursorPage<VerificationRecord>> = request {
        service.getPromiseVerifications(promiseId, cursor, size).toDomain()
    }

    override suspend fun getVerificationDetail(
        verificationId: String,
    ): Result<VerificationDetail> = request { service.getVerificationDetail(verificationId).toDomain() }

    override suspend fun getMyVerifications(
        cursor: String?,
        size: Int,
        recordSize: Int,
    ): Result<CursorPage<PromiseVerificationGroup>> = request {
        service.getMyVerifications(cursor, size, recordSize).toDomain()
    }
}

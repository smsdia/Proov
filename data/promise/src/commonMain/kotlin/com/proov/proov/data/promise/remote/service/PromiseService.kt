package com.proov.proov.data.promise.remote.service

import com.proov.proov.core.network.di.AuthHttpClient
import com.proov.proov.core.network.model.BaseResponse
import com.proov.proov.data.promise.remote.dto.request.CreatePromiseRequest
import com.proov.proov.data.promise.remote.dto.request.RegisterVerificationRequest
import com.proov.proov.data.promise.remote.dto.request.UpdatePromiseRequest
import com.proov.proov.data.promise.remote.dto.response.DeletionPreviewResponse
import com.proov.proov.data.promise.remote.dto.response.MyVerificationsResponse
import com.proov.proov.data.promise.remote.dto.response.PromiseDetailResponse
import com.proov.proov.data.promise.remote.dto.response.PromiseResponse
import com.proov.proov.data.promise.remote.dto.response.PromiseSummaryResponse
import com.proov.proov.data.promise.remote.dto.response.RegisteredVerificationResponse
import com.proov.proov.data.promise.remote.dto.response.VerificationDetailResponse
import com.proov.proov.data.promise.remote.dto.response.VerificationRecordsResponse
import dev.zacsweers.metro.Inject
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody

/** 공약과 인증 엔드포인트. 모두 로그인 후 호출하므로 `@AuthHttpClient`를 쓴다. 계약은 `docs/server/promise.md`. */
@Inject
internal class PromiseService(@AuthHttpClient private val client: HttpClient) {
    suspend fun createPromise(
        request: CreatePromiseRequest,
    ): PromiseResponse = client.post("api/v1/promises") { setBody(request) }
        .body<BaseResponse<PromiseResponse>>()
        .requireData()

    suspend fun updatePromise(
        promiseId: String,
        request: UpdatePromiseRequest,
    ): PromiseResponse = client.put("api/v1/promises/$promiseId") { setBody(request) }
        .body<BaseResponse<PromiseResponse>>()
        .requireData()

    suspend fun getPromiseDetail(
        promiseId: String,
    ): PromiseDetailResponse = client.get("api/v1/promises/$promiseId")
        .body<BaseResponse<PromiseDetailResponse>>()
        .requireData()

    suspend fun getPromiseSummary(
        promiseId: String,
    ): PromiseSummaryResponse = client.get("api/v1/promises/$promiseId/summary")
        .body<BaseResponse<PromiseSummaryResponse>>()
        .requireData()

    suspend fun getDeletionPreview(
        promiseId: String,
    ): DeletionPreviewResponse = client.get("api/v1/promises/$promiseId/deletion-preview")
        .body<BaseResponse<DeletionPreviewResponse>>()
        .requireData()

    suspend fun deletePromise(
        promiseId: String,
    ) {
        client.delete("api/v1/promises/$promiseId")
    }

    suspend fun registerVerification(
        promiseId: String,
        request: RegisterVerificationRequest,
    ): RegisteredVerificationResponse = client.post("api/v1/promises/$promiseId/verifications") { setBody(request) }
        .body<BaseResponse<RegisteredVerificationResponse>>()
        .requireData()

    suspend fun getPromiseVerifications(
        promiseId: String,
        cursor: String?,
        size: Int,
    ): VerificationRecordsResponse = client.get("api/v1/promises/$promiseId/verifications") {
        parameter("cursor", cursor)
        parameter("size", size)
    }
        .body<BaseResponse<VerificationRecordsResponse>>()
        .requireData()

    suspend fun getVerificationDetail(
        verificationId: String,
    ): VerificationDetailResponse = client.get("api/v1/verifications/$verificationId")
        .body<BaseResponse<VerificationDetailResponse>>()
        .requireData()

    suspend fun getMyVerifications(
        cursor: String?,
        size: Int,
        recordSize: Int,
    ): MyVerificationsResponse = client.get("api/v1/users/me/verifications") {
        parameter("cursor", cursor)
        parameter("size", size)
        parameter("recordSize", recordSize)
    }
        .body<BaseResponse<MyVerificationsResponse>>()
        .requireData()
}

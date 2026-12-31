package com.proov.proov.data.promise.cheer.remote.service

import com.proov.proov.core.network.di.AuthHttpClient
import com.proov.proov.core.network.model.BaseResponse
import com.proov.proov.data.promise.cheer.remote.dto.request.SendCheerRequest
import com.proov.proov.data.promise.cheer.remote.dto.response.ReceivedCheerListResponse
import dev.zacsweers.metro.Inject
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody

/**
 * 응원 엔드포인트. 모두 로그인 후 호출하므로 `@AuthHttpClient`를 쓴다. 계약은 `docs/server/cheer.md`.
 * 보내기 응답은 화면이 쓰지 않으므로 읽지 않는다.
 */
@Inject
internal class CheerService(@AuthHttpClient private val client: HttpClient) {
    suspend fun sendPromiseCheer(
        promiseId: String,
        request: SendCheerRequest,
    ) {
        client.post("api/v1/promises/$promiseId/cheers") { setBody(request) }
    }

    suspend fun sendVerificationCheer(
        verificationId: String,
        request: SendCheerRequest,
    ) {
        client.post("api/v1/verifications/$verificationId/cheers") { setBody(request) }
    }

    suspend fun getReceivedCheers(
        promiseId: String,
    ): ReceivedCheerListResponse = client.get("api/v1/promises/$promiseId/cheers")
        .body<BaseResponse<ReceivedCheerListResponse>>()
        .requireData()
}

package com.proov.proov.data.home

import com.proov.proov.core.network.di.createHttpClient
import com.proov.proov.data.home.remote.service.HomeService
import com.proov.proov.data.home.repository.HomeRepositoryImpl
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf

/** 실제 앱과 같은 실패 매핑을 거치는 Repository. [handler]는 요청 경로로 응답을 고른다. */
internal fun homeRepository(
    handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
): HomeRepositoryImpl = HomeRepositoryImpl(
    HomeService(
        createHttpClient(
            baseUrl = "https://test.proov/",
            engine = MockEngine(handler),
            retryBaseDelayMillis = 1,
        ),
    ),
)

internal fun MockRequestHandleScope.ok(
    data: String,
): HttpResponseData = respondJson("""{"status":200,"code":"OK","data":$data}""", HttpStatusCode.OK)

internal fun MockRequestHandleScope.fail(
    status: HttpStatusCode,
    code: String,
): HttpResponseData = respondJson("""{"status":${status.value},"code":"$code","message":"$code"}""", status)

private fun MockRequestHandleScope.respondJson(
    content: String,
    status: HttpStatusCode,
): HttpResponseData = respond(
    content = content,
    status = status,
    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
)

internal val HttpRequestData.path: String get() = url.encodedPath

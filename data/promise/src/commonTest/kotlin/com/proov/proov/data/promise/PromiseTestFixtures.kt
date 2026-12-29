package com.proov.proov.data.promise

import com.proov.proov.core.network.di.createHttpClient
import com.proov.proov.data.promise.cheer.remote.service.CheerService
import com.proov.proov.data.promise.cheer.repository.CheerRepositoryImpl
import com.proov.proov.data.promise.remote.service.PromiseService
import com.proov.proov.data.promise.repository.PromiseRepositoryImpl
import com.proov.proov.data.promise.repository.VerificationRepositoryImpl
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf

private fun client(
    handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
) = createHttpClient(
    baseUrl = "https://test.proov/",
    engine = MockEngine(handler),
    retryBaseDelayMillis = 1,
)

private fun service(
    handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
): PromiseService = PromiseService(client(handler))

/** 실제 앱과 같은 실패 매핑을 거치는 공약 Repository. [handler]는 요청 경로로 응답을 고른다. */
internal fun promiseRepository(
    handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
): PromiseRepositoryImpl = PromiseRepositoryImpl(service(handler))

/** 실제 앱과 같은 실패 매핑을 거치는 인증 Repository. [handler]는 요청 경로로 응답을 고른다. */
internal fun verificationRepository(
    handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
): VerificationRepositoryImpl = VerificationRepositoryImpl(service(handler))

/** 실제 앱과 같은 실패 매핑을 거치는 응원 Repository. [handler]는 요청 경로로 응답을 고른다. */
internal fun cheerRepository(
    handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
): CheerRepositoryImpl = CheerRepositoryImpl(CheerService(client(handler)))

internal fun MockRequestHandleScope.ok(
    data: String,
    status: HttpStatusCode = HttpStatusCode.OK,
): HttpResponseData = respondJson("""{"status":${status.value},"code":"OK","data":$data}""", status)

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

internal val HttpRequestData.bodyText: String get() = (body as TextContent).text

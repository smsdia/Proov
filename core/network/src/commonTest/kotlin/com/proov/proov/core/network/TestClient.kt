package com.proov.proov.core.network

import com.proov.proov.core.crypto.token.TokenManager
import com.proov.proov.core.network.di.createHttpClient
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlin.time.Instant

internal fun testClient(
    engine: MockEngine,
    onUnauthorized: suspend () -> Unit = {},
    configure: HttpClientConfig<*>.() -> Unit = {},
): HttpClient = createHttpClient(
    baseUrl = "https://test.proov/",
    engine = engine,
    retryBaseDelayMillis = 1,
    onUnauthorized = onUnauthorized,
    configure = configure,
)

internal fun MockRequestHandleScope.respondJson(
    content: String,
    status: HttpStatusCode = HttpStatusCode.OK,
): HttpResponseData = respond(
    content = content,
    status = status,
    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
)

internal class FakeTokenManager(var access: String? = null, var refresh: String? = null) : TokenManager {
    var expireCount = 0
        private set

    private val events = Channel<Unit>(Channel.UNLIMITED)
    override val sessionExpired: Flow<Unit> = events.receiveAsFlow()

    override suspend fun accessToken(): String? = access

    override suspend fun refreshToken(): String? = refresh

    override suspend fun refreshTokenExpiresAt(): Instant? = null

    override suspend fun save(
        accessToken: String,
        refreshToken: String,
        refreshTokenExpiresAt: Instant,
    ) {
        access = accessToken
        refresh = refreshToken
    }

    override suspend fun clear() {
        access = null
        refresh = null
    }

    override suspend fun expireSession() {
        expireCount++
        clear()
    }
}

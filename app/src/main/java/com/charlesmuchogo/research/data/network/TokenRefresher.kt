package com.charlesmuchogo.research.data.network

import com.charlesmuchogo.research.data.local.multiplatformSettings.MultiplatformSettingsRepository
import com.charlesmuchogo.research.domain.dto.authentication.RefreshTokenRequest
import com.charlesmuchogo.research.domain.dto.authentication.RefreshTokenResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

object TokenRefresher {
    const val REFRESH_PATH = "/api/refresh_token"

    private val mutex = Mutex()

    private val client by lazy {
        HttpClient(OkHttp.create {}) {
            install(HttpTimeout) {
                requestTimeoutMillis = 30_000L
                socketTimeoutMillis = 30_000L
                connectTimeoutMillis = 30_000L
            }

            install(ContentNegotiation) {
                json(
                    Json {
                        isLenient = true
                        ignoreUnknownKeys = true
                    },
                )
            }

            defaultRequest {
                url(httpUrlBuilder())
            }
        }
    }

    suspend fun refresh(
        settingsRepository: MultiplatformSettingsRepository,
        failedToken: String?,
    ): String? = mutex.withLock {
        val currentToken = settingsRepository.getAccessToken().firstOrNull()
        if (!currentToken.isNullOrBlank() && currentToken != failedToken) {
            return@withLock currentToken
        }

        val refreshToken = settingsRepository.getRefreshToken().firstOrNull()
        if (refreshToken.isNullOrBlank()) return@withLock null

        try {
            val response = client.post(REFRESH_PATH) {
                contentType(ContentType.Application.Json)
                setBody(RefreshTokenRequest(refreshToken = refreshToken))
            }
            if (response.status != HttpStatusCode.OK) return@withLock null

            val tokens = response.body<RefreshTokenResponse>()
            settingsRepository.saveAuthTokens(
                accessToken = tokens.token,
                refreshToken = tokens.refreshToken,
            )
            tokens.token
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

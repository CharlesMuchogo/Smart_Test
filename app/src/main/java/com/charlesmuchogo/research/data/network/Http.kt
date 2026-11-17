package com.charlesmuchogo.research.data.network

import com.charlesmuchogo.research.data.local.multiplatformSettings.MultiplatformSettingsRepository
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.plugin
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json

class Http(
    private val settingsRepository: MultiplatformSettingsRepository
) {

    val client by lazy {
        HttpClient(OkHttp.create {}) {
            install(Logging) {
                logger =
                    object : Logger {
                        override fun log(message: String) {
                            println(message)
                        }
                    }
                level = LogLevel.ALL
            }

            install(HttpTimeout) {
                requestTimeoutMillis = 30_000L
                socketTimeoutMillis = 30_000L
                connectTimeoutMillis = 30_000L
            }

            install(ContentNegotiation) {
                json(
                    Json {
                        prettyPrint = true
                        isLenient = true
                        ignoreUnknownKeys = true
                    },
                )
            }


            defaultRequest {
                url(httpUrlBuilder())
                val currentToken = runBlocking {
                    settingsRepository.getAccessToken().firstOrNull()
                }
                currentToken?.let { header(HttpHeaders.Authorization, it) }
            }
        }.apply {
            plugin(HttpSend).intercept { request ->
                val call = execute(request)
                if (call.response.status != HttpStatusCode.Unauthorized ||
                    !call.request.url.encodedPath.startsWith(PROTECTED_PATH)
                ) {
                    return@intercept call
                }

                val newToken = TokenRefresher.refresh(
                    settingsRepository = settingsRepository,
                    failedToken = request.headers[HttpHeaders.Authorization],
                ) ?: return@intercept call

                request.headers[HttpHeaders.Authorization] = newToken
                execute(request)
            }
        }
    }
    val articlesClient by lazy {
        HttpClient(OkHttp.create {}) {
            install(Logging) {
                logger =
                    object : Logger {
                        override fun log(message: String) {
                            println(message)
                        }
                    }
                level = LogLevel.ALL
            }

            install(HttpTimeout) {
                requestTimeoutMillis = 30_000L
                socketTimeoutMillis = 30_000L
                connectTimeoutMillis = 30_000L
            }

            install(ContentNegotiation) {
                json(
                    Json {
                        prettyPrint = true
                        isLenient = true
                        ignoreUnknownKeys = true
                    },
                )
            }


            defaultRequest {
                url(articlesHttpUrlBuilder())
            }
        }
    }

    val wsClient by lazy {

        HttpClient(OkHttp.create {}) {
            install(Logging) {
                logger =
                    object : Logger {
                        override fun log(message: String) {
                            println(message)
                        }
                    }
                level = LogLevel.NONE
            }

            install(ContentNegotiation) {
                json(
                    Json {
                        prettyPrint = true
                        isLenient = true
                        ignoreUnknownKeys = true
                    },
                )
            }

            defaultRequest {
                url(wsUrlBuilder())
            }

            WebSockets {

            }
        }
    }

}

private const val PROTECTED_PATH = "/api/mobile"

/*fun httpUrlBuilder(): String =  "http://192.168.100.59:9000"*/
fun httpUrlBuilder(): String =  "https://smarttest.muchogoc.com"
fun wsUrlBuilder(): String =  "wss://smarttest.muchogoc.com"
fun articlesHttpUrlBuilder(): String =  "https://nutrinotes.muchogoc.com"

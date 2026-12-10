package com.example.dnd_sheet.Ktor

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.android.Android
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton
import io.ktor.client.statement.bodyAsText

@Singleton
class KtorClient @Inject constructor(
    private val testModeManager: TestModeManager
) {
    companion object {
        const val BASE_URL = "https://kroshot86.github.io/dnd-spells-api/"
    }

    private var cachedClient: HttpClient? = null
    private var cachedMode: Boolean? = null
    private var cachedScenario: String? = null

    private val realClientForMock: HttpClient by lazy { createRealClient() }

    suspend fun getClient(): HttpClient {
        val currentMode = testModeManager.isTestMode.first()
        val currentScenario = testModeManager.scenario.first()

        if (cachedClient == null || cachedMode != currentMode || cachedScenario != currentScenario) {
            cachedClient?.close()

            cachedClient = if (!currentMode) {
                createRealClient()
            } else {
                when (currentScenario) {
                    "SLOW" -> {
                        HttpClient(getMockEngineForSlow()) {
                            install(ContentNegotiation) {
                                json(Json { ignoreUnknownKeys = true; isLenient = true; coerceInputValues = true })
                            }
                        }
                    }
                    "SERVER_ERROR" -> {
                        HttpClient(MockEngine { respondError(HttpStatusCode.InternalServerError) }) {
                            install(ContentNegotiation) { json() }
                        }
                    }
                    "NO_NETWORK" -> {
                        HttpClient(MockEngine { throw java.io.IOException("No network connection (Mock)") }) {
                            install(ContentNegotiation) { json() }
                        }
                    }
                    else -> createRealClient()
                }
            }
            cachedMode = currentMode
            cachedScenario = currentScenario
        }
        return cachedClient!!
    }

    private fun createRealClient(): HttpClient {
        return HttpClient(Android.create()) {
            install(HttpTimeout) {
                requestTimeoutMillis = 15000
                connectTimeoutMillis = 10000
            }
            install(HttpRequestRetry) {
                maxRetries = 3
                retryOnServerErrors(maxRetries = 3)
                exponentialDelay()
            }
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true; isLenient = true; coerceInputValues = true })
            }
        }
    }

    private fun getMockEngineForSlow(): HttpClientEngine {
        return MockEngine { request ->
            delay(3000L)
            val response = realClientForMock.get(request.url)
            respond(
                content = response.bodyAsText(),
                status = response.status,
                headers = response.headers
            )
        }
    }
}
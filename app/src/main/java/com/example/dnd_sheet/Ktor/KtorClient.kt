package com.example.dnd_sheet.Ktor

import com.example.dnd_sheet.BuildConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.android.Android
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json

object KtorClient {
    const val BASE_URL = "https://kroshot86.github.io/dnd-spells-api/"

    val client: HttpClient by lazy {
        HttpClient(getEngine()) {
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
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    coerceInputValues = true
                })
            }
        }
    }

    private fun getEngine(): HttpClientEngine {
        if (!BuildConfig.IS_TEST_MODE) {
            return Android.create()
        }

        return MockEngine { request ->
            when (BuildConfig.MOCK_SCENARIO) {
                "SLOW" -> {
                    delay(3000L)
                    respond(
                        content = "{}",
                        status = HttpStatusCode.OK,
                        headers = headersOf("Content-Type", "application/json")
                    )
                }
                "SERVER_ERROR" -> {
                    respondError(HttpStatusCode.InternalServerError)
                }
                "NO_NETWORK" -> {
                    throw java.io.IOException("No network connection (Mock)")
                }
                else -> {
                    respond(
                        content = "{}",
                        status = HttpStatusCode.OK,
                        headers = headersOf("Content-Type", "application/json")
                    )
                }
            }
        }
    }
}
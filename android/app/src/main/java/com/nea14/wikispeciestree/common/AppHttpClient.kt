package com.nea14.wikispeciestree.common

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

const val TIMEOUT_MS: Long = 10_000

object AppHttpClient {

    val instance: HttpClient by lazy {
        HttpClient(Android) {
            defaultRequest {
                url("http://127.0.0.1:8000/")
                header(
                    "Accept-Language",
                    RootData.selectedLanguageKey1.value
                )  // читается на каждый запрос
            }
            install(ContentNegotiation) {
                json(
                    json = Json {
                        ignoreUnknownKeys = true
                        isLenient = true
                    }
                )
            }
            install(HttpTimeout) {
                requestTimeoutMillis = TIMEOUT_MS
            }
            install(Logging) {  // TODO disable for prod
                logger = object : Logger {
                    override fun log(message: String) {
                        Log.d("Ktor", message)
                    }
                }
                level = LogLevel.ALL
            }
        }
    }
}

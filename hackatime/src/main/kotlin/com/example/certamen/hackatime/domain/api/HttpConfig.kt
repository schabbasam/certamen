
package com.example.certamen.hackatime.domain.api

import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json

fun HttpClientConfig<*>.configureHackatime() {
    install(ContentNegotiation) { json(HackatimeJson) }
    install(HttpTimeout) {
        // every timeout is set to 20s
        requestTimeoutMillis = 20_000
        connectTimeoutMillis = 20_000
        socketTimeoutMillis = 20_000
    }
}

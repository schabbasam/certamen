package com.example.certamen.data

import io.ktor.client.HttpClient

class CertamenRepository(private val http: HttpClient, private val apiKeyStore: ApiKeyStore) {
    private fun buildClient() {
        // builds HackatimeClient
    }
}

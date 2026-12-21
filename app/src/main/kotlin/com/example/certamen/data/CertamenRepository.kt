package com.example.certamen.data

import com.example.certamen.hackatime.domain.api.HackatimeClient
import com.example.certamen.hackatime.domain.api.HackatimeError
import com.example.certamen.hackatime.domain.api.HackatimeResult
import com.example.certamen.hackatime.domain.api.toDomain
import com.example.certamen.hackatime.domain.model.UserInfo
import io.ktor.client.*

class CertamenRepository(
    private val http: HttpClient,
    private val apiKeyStore: ApiKeyStore,
) {
    suspend fun currentUser(keyOverride: String? = null): HackatimeResult<UserInfo> {
        val key =
            keyOverride
                ?: apiKeyStore.read()
                ?: return HackatimeResult.Failure(HackatimeError.Unauthorized)

        val client = HackatimeClient(key, http)

        // client.currentUser is not the same function as this one
        // it is a seperate thing defined in HackatimeClient.kt
        return when (val result = client.currentUser()) {
            is HackatimeResult.Success -> HackatimeResult.Success(result.value.data.toDomain())
            is HackatimeResult.Failure -> result
        }
    }

    suspend fun todayTotal(): HackatimeResult<Long> {
        val key = apiKeyStore.read() ?: return HackatimeResult.Failure(HackatimeError.Unauthorized)
        val client = HackatimeClient(key, http)

        return when (val result = client.today()) {
            is HackatimeResult.Success ->
                HackatimeResult.Success(result.value.data.toDomain().totalSeconds)
            is HackatimeResult.Failure -> result
        }
    }
}

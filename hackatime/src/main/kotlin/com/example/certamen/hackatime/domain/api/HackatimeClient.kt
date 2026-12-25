package com.example.certamen.hackatime.domain.api

import com.example.certamen.hackatime.domain.api.dto.LeaderboardDto
import com.example.certamen.hackatime.domain.api.dto.SummaryEnvelope
import com.example.certamen.hackatime.domain.api.dto.TodayEnvelope
import com.example.certamen.hackatime.domain.api.dto.TotalSecondsDto
import com.example.certamen.hackatime.domain.api.dto.UserEnvelope
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException

class HackatimeClient(
    private val apiKey: String? = null,
    private val http: HttpClient,
    private val baseUrl: String = "https://hackatime.hackclub.com",
) {

    // catch exceptions and make HackatimeErrors out of them
    private suspend inline fun <reified T> fetch(
        path: String,
        params: Map<String, String> = emptyMap(),
        needsKey: Boolean = false,
    ): HackatimeResult<T> =
        try {

            // try to connect and get the response
            val response =
                http.get("$baseUrl$path") {
                    params.forEach { (k, v) -> parameter(k, v) }
                    if (needsKey && apiKey != null) {
                        header(HttpHeaders.Authorization, "Bearer ${apiKey}")
                    }
                }

            // return the response result
            if (response.status.isSuccess()) {
                HackatimeResult.Success(response.body<T>())
            } else if (response.status.value == 401) {
                HackatimeResult.Failure(HackatimeError.Unauthorized)
            } else {
                HackatimeResult.Failure(
                    HackatimeError.Http(response.status.value, response.bodyAsText().take(200))
                )
            }

            // depending on what the problem was, behave differently
        } catch (e: CancellationException) {
            throw e // just quit if canceled
        } catch (e: SerializationException) {
            HackatimeResult.Failure(HackatimeError.Parse(e))
        } catch (e: IOException) {
            HackatimeResult.Failure(HackatimeError.Network(e))
        } catch (e: Exception) {
            HackatimeResult.Failure(HackatimeError.Network(e))
        }

    // suspend functions can be paused and resumed without blocking a thread
    // they use kotlin's coroutines

    suspend fun currentUser(): HackatimeResult<UserEnvelope> =
        fetch("/api/hackatime/v1/users/current", needsKey = true)

    suspend fun today(): HackatimeResult<TodayEnvelope> =
        fetch("/api/hackatime/v1/users/current/statusbar/today", needsKey = true)

    suspend fun summaries(from: LocalDate, to: LocalDate): HackatimeResult<SummaryEnvelope> =
        fetch(
            "/api/hackatime/v1/users/current/summaries",
            params = mapOf("start" to from.toString(), "end" to to.toString()),
            needsKey = true,
        )

    suspend fun dailyLeaderboard(): HackatimeResult<LeaderboardDto> =
        withContext(Dispatchers.IO) {
            fetch("/api/v1/leaderboard/daily", needsKey = false)
        }

    suspend fun totalSeconds(
        user: String,
        from: Instant,
        to: Instant,
        needsKey: Boolean,
    ): HackatimeResult<Long> {
        val result =
            fetch<TotalSecondsDto>(
                "/api/v1/users/${user}/stats",
                params =
                    mapOf(
                        "total_seconds" to "true",
                        "start_date" to from.toString(),
                        "end_date" to to.toString(),
                    ),
                needsKey = needsKey,
            )
        return when (result) {
            is HackatimeResult.Success -> HackatimeResult.Success(result.value.totalSeconds)
            is HackatimeResult.Failure -> result
        }
    }

    suspend fun weeklyLeaderboard(): HackatimeResult<LeaderboardDto> =
        withContext(Dispatchers.IO) {
            fetch("/api/v1/leaderboard/weekly")
        }
}

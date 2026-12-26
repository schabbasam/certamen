package com.example.certamen.data

import com.example.certamen.hackatime.domain.api.HackatimeClient
import com.example.certamen.hackatime.domain.api.HackatimeError
import com.example.certamen.hackatime.domain.api.HackatimeResult
import com.example.certamen.hackatime.domain.api.toDays
import com.example.certamen.hackatime.domain.api.toDomain
import com.example.certamen.hackatime.domain.model.DaySummary
import com.example.certamen.hackatime.domain.model.LeaderboardBoard
import com.example.certamen.hackatime.domain.model.LeaderboardPeriod
import com.example.certamen.hackatime.domain.model.PersonStats
import com.example.certamen.hackatime.domain.model.UserInfo
import io.ktor.client.*
import java.time.Duration
import java.time.Instant
import java.time.LocalDate

// the repository is the app's data handler
// view models ask for data and the repository builds, reads and maps what's needed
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

    private val lbCache = mutableMapOf<LeaderboardPeriod, LeaderboardBoard>()
    private val lbCacheLock = Any()

    // every time a Map is read in a suspend function, it needs to be
    // in a synchronized block because if multiple threads access it at once,
    // there might be a problem. it is important to use the same lock every time

    suspend fun leaderboard(
        period: LeaderboardPeriod,
        force: Boolean = false,
    ): HackatimeResult<LeaderboardBoard> {

        // skip reading the cached data if forced
        if (!force) {
            val cached = synchronized(lbCacheLock) { lbCache[period] }
            if (cached != null) {
                return HackatimeResult.Success(cached)
            }
        }

        val client = HackatimeClient(null, http)
        val result =
            when (period) {
                LeaderboardPeriod.Daily -> client.dailyLeaderboard()
                LeaderboardPeriod.Weekly -> client.weeklyLeaderboard()
            }

        return when (result) {
            is HackatimeResult.Success -> {
                val b = result.value.toDomain(period)
                synchronized(lbCacheLock) { lbCache[period] = b }
                HackatimeResult.Success(b)
            }
            is HackatimeResult.Failure -> result
        }
    }

    suspend fun summaries(from: LocalDate, to: LocalDate): HackatimeResult<List<DaySummary>> {
        val key = apiKeyStore.read() ?: return HackatimeResult.Failure(HackatimeError.Unauthorized)
        val client = HackatimeClient(key, http)

        return when (val result = client.summaries(from, to)) {
            is HackatimeResult.Success -> HackatimeResult.Success(result.value.toDays())
            is HackatimeResult.Failure -> result
        }
    }

    suspend fun personStats(
        userId: Long,
        now: Instant = Instant.now(),
    ): HackatimeResult<PersonStats> {
        // api key isn't needed for this operation
        val client = HackatimeClient(null, http)

        val dayResult =
            client.totalSeconds(
                userId.toString(),
                now.minus(Duration.ofHours(24)),
                now,
                needsKey = false,
            )

        val weekResult =
            client.totalSeconds(
                userId.toString(),
                now.minus(Duration.ofDays(7)),
                now,
                needsKey = false,
            )

        val day =
            when (dayResult) {
                is HackatimeResult.Success -> dayResult
                is HackatimeResult.Failure -> return dayResult
            }

        val week =
            when (weekResult) {
                is HackatimeResult.Success -> weekResult
                is HackatimeResult.Failure -> return weekResult
            }

        return HackatimeResult.Success(PersonStats(day.value, week.value))
    }
}

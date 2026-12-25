package com.example.certamen.data

import com.example.certamen.hackatime.domain.model.LeaderboardBoard
import com.example.certamen.hackatime.domain.model.LeaderboardEntry
import com.example.certamen.hackatime.domain.model.LeaderboardPeriod
import com.example.certamen.hackatime.domain.model.LeaderboardUser
import com.example.certamen.hackatime.domain.model.UserInfo
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.serialization.Serializable

@Serializable
data class CachedProfile(
    val id: String,
    val username: String,
    val displayName: String,
    val timezone: String,
    val avatarUrl: String? = null,
)

fun UserInfo.toCachedProfile(): CachedProfile =
    CachedProfile(
        id = id,
        username = username,
        displayName = displayName,
        timezone = zone.id,
        avatarUrl = avatarUrl,
    )

fun CachedProfile.toUserInfo(): UserInfo =
    UserInfo(
        id = id,
        username = username,
        displayName = displayName,
        zone = runCatching { ZoneId.of(timezone) }.getOrDefault(ZoneId.systemDefault()),
        avatarUrl = avatarUrl,
    )

@Serializable
data class CachedEntry(
    val rank: Int,
    val userId: Long,
    val displayName: String,
    val totalSeconds: Long,
    val avatarUrl: String? = null,
)

@Serializable
data class CachedBoard(
    val period: String,
    val startDate: String,
    val dateRange: String,
    val generatedAtEpochMillis: Long?,
    val fetchedAtEpochMillis: Long,
    val entries: List<CachedEntry>,
)

fun LeaderboardBoard.toCachedBoard(fetchedAtEpochMillis: Long): CachedBoard =
    CachedBoard(
        period = period.apiPath,
        startDate = startDate.toString(),
        dateRange = dateRange,
        generatedAtEpochMillis = generatedAt?.toEpochMilli(),
        fetchedAtEpochMillis = fetchedAtEpochMillis,
        entries =
            entries.map { e ->
                CachedEntry(
                    rank = e.rank,
                    userId = e.user.id,
                    displayName = e.user.username,
                    totalSeconds = e.totalSeconds,
                    avatarUrl = e.user.avatarUrl,
                )
            },
    )

fun CachedBoard.toBoard(): LeaderboardBoard =
    LeaderboardBoard(
        period =
            LeaderboardPeriod.entries.firstOrNull { it.apiPath == period }
                ?: LeaderboardPeriod.Daily,
        startDate = runCatching { LocalDate.parse(startDate) }.getOrDefault(LocalDate.now()),
        dateRange = dateRange,
        generatedAt = generatedAtEpochMillis?.let { Instant.ofEpochMilli(it) },
        entries =
            entries.map { e ->
                LeaderboardEntry(
                    rank = e.rank,
                    user = LeaderboardUser(e.userId, e.displayName, e.avatarUrl),
                    totalSeconds = e.totalSeconds,
                )
            },
    )

@Serializable
data class Friend(
    val id: Long,
    val displayName: String,
    val avatarUrl: String? = null,
)

fun addFriend(current: List<Friend>, friend: Friend): List<Friend> {
    if (current.any { it.id == friend.id }) {
        return current
    }
    return current + friend
}

fun removeFriend(current: List<Friend>, id: Long): List<Friend> = current.filterNot { it.id == id }

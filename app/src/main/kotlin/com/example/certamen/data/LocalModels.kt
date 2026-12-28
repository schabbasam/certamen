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

// ---- friend ----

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

// update saved friends with fresh leaderboard names and avatars
fun syncFriends(current: List<Friend>, entries: List<LeaderboardEntry>): List<Friend> {
    if (current.isEmpty()) {
        return current
    }
    val byId = entries.associateBy { it.user.id }
    return current.map { friend ->
        val entry = byId[friend.id]
        if (entry == null) {
            friend
        } else {
            friend.copy(
                displayName = entry.user.username.ifBlank { friend.displayName },
                avatarUrl = entry.user.avatarUrl ?: friend.avatarUrl,
            )
        }
    }
}

// ---- widgets ----

@Serializable
data class WidgetDay(
    val date: String,
    val totalSeconds: Long,
)

@Serializable
data class WidgetProject(
    val name: String,
    val seconds: Long,
)

@Serializable
data class WidgetSnapshot(
    val updatedAtEpochMillis: Long,
    val endDate: String,
    val days: List<WidgetDay>,
    val rank: Int? = null,
    val boardDate: String? = null,
    val todayTotalSeconds: Long = 0L,
    val todayProjects: List<WidgetProject> = emptyList(),
    val knownProjects: List<String> = emptyList(),
    val weekProjects: List<WidgetProject> = emptyList(),
)

// this is the return type, just like HackatimeResult
sealed interface WidgetRefreshOutcome {

    // returned on success
    data class Refreshed(
        val dayCount: Int,
        val rank: Int?,
    ) : WidgetRefreshOutcome

    data object NoKey : WidgetRefreshOutcome

    data class Failure(
        val message: String,
    ) : WidgetRefreshOutcome
}

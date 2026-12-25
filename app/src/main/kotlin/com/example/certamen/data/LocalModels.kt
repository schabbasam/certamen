package com.example.certamen.data

import com.example.certamen.hackatime.domain.model.UserInfo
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

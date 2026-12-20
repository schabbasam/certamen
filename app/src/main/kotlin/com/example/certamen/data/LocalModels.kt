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

package com.example.certamen.data

import kotlinx.serialization.Serializable

@Serializable
data class CachedProfile(
    val id: String,
    val username: String,
    val displayName: String,
    val timezone: String,
    val avatarUrl: String? = null,
) {}

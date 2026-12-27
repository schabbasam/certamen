package com.example.certamen.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// to distinguish between types of Navkey
@Serializable data object HomeKey : NavKey

@Serializable
data class PersonKey(
    val userId: Long,
    val displayName: String,
    val avatarUrl: String? = null,
    val sourceRank: Int? = null,
    val sourcePeriodLabel: String? = null,
) : NavKey

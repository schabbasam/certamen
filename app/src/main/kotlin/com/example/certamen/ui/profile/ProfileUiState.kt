package com.example.certamen.ui.profile

import com.example.certamen.data.WidgetStyle
import com.example.certamen.hackatime.domain.model.UserInfo
import java.time.Instant

data class ProfileUiState(
    val profile: UserInfo,
    val todaySeconds: Long? = null,
    val isTodayLoading: Boolean = true,
    val todayError: String? = null,
    val widgets: WidgetsUiState = WidgetsUiState(),
)

data class WidgetsUiState(
    val updatedAt: Instant? = null,
    val dayCount: Int = 0,
    val rank: Int? = null,
    val knownProjects: List<String> = emptyList(),
    val selectedProjects: List<String> = emptyList(),
    val style: WidgetStyle = WidgetStyle.Expressive,
    val isRefreshing: Boolean = false,
    val message: String? = null,
)

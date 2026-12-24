package com.example.certamen.ui.profile

import com.example.certamen.hackatime.domain.model.UserInfo

data class ProfileUiState(
    val profile: UserInfo,
    val todaySeconds: Long? = null,
    val isTodayLoading: Boolean = true,
    val todayError: String? = null,
)

package com.example.certamen.ui.person

import com.example.certamen.hackatime.domain.model.PersonStats
import com.example.certamen.navigation.PersonKey

data class PersonUiState(
    val person: PersonKey,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val stats: PersonStats? = null,
    val errorMessage: String? = null,
    val isYou: Boolean = false,
    val isFriend: Boolean = false,
)

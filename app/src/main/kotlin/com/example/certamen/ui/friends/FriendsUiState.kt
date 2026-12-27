package com.example.certamen.ui.friends

import com.example.certamen.data.Friend

data class FriendsUiState(
    val isLoading: Boolean = true,
    val friends: List<Friend> = emptyList(),
    val pendingRemoval: Friend? = null,
)

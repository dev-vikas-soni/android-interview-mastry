package com.example.offlinefeed.ui

import com.example.offlinefeed.data.FeedPost

data class FeedUiState(
    val query: String = "",
    val posts: List<FeedPost> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isAppending: Boolean = false,
    val endReached: Boolean = false,
    val message: String? = null,
)

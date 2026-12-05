package com.example.offlinefeed.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.offlinefeed.data.FeedRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FeedViewModel(
    private val repository: FeedRepository,
    private val debounceMillis: Long = 350,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val _state = MutableStateFlow(FeedUiState())
    val state = _state.asStateFlow()

    private val pageMutex = Mutex()
    private var generation = 0L
    private var currentPage = 1
    private var canLoadMore = true

    init {
        viewModelScope.launch {
            query.debounce(debounceMillis).distinctUntilChanged().collectLatest { value ->
                val token = ++generation
                currentPage = 1
                canLoadMore = true
                _state.update {
                    it.copy(
                        query = value,
                        posts = emptyList(),
                        isLoading = true,
                        isRefreshing = true,
                        isAppending = false,
                        endReached = false,
                        message = null,
                    )
                }

                coroutineScope {
                    launch {
                        repository.observe(value).collect { posts ->
                            if (token == generation) {
                                _state.update { it.copy(posts = posts, isLoading = false) }
                            }
                        }
                    }
                    try {
                        val moreAvailable = repository.refresh(value)
                        if (token == generation) {
                            canLoadMore = moreAvailable
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    isRefreshing = false,
                                    endReached = !canLoadMore,
                                    message = null,
                                )
                            }
                        }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (failure: Exception) {
                        if (token == generation) {
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    isRefreshing = false,
                                    message = "Showing saved results. Refresh failed: ${failure.message ?: "network unavailable"}",
                                )
                            }
                        }
                    }
                    awaitCancellation()
                }
            }
        }
    }

    fun onQueryChanged(value: String) {
        if (query.value == value) return
        query.value = value
        generation++
        canLoadMore = false
        _state.update {
            it.copy(
                query = value,
                posts = emptyList(),
                isLoading = true,
                isRefreshing = false,
                isAppending = false,
                endReached = false,
                message = null,
            )
        }
    }

    fun refresh() {
        viewModelScope.launch {
            pageMutex.withLock {
                val value = state.value.query.trim()
                val token = generation
                _state.update { it.copy(isRefreshing = true, message = null) }
                try {
                    val moreAvailable = repository.refresh(value)
                    if (token == generation) {
                        canLoadMore = moreAvailable
                        currentPage = 1
                        _state.update {
                            it.copy(isRefreshing = false, endReached = !canLoadMore, message = null)
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    if (token == generation) {
                        _state.update {
                            it.copy(
                                isRefreshing = false,
                                message = "Refresh failed; saved results are unchanged.",
                            )
                        }
                    }
                }
            }
        }
    }

    fun loadNextPage() {
        viewModelScope.launch {
            pageMutex.withLock {
                val snapshot = state.value
                if (snapshot.isLoading || snapshot.isRefreshing || snapshot.isAppending ||
                    snapshot.posts.isEmpty() || !canLoadMore
                ) return@withLock

                val token = generation
                val nextPage = currentPage + 1
                _state.update { it.copy(isAppending = true, message = null) }
                try {
                    val moreAvailable = repository.loadPage(snapshot.query.trim(), nextPage)
                    if (token == generation) {
                        currentPage = nextPage
                        canLoadMore = moreAvailable
                        _state.update {
                            it.copy(isAppending = false, endReached = !moreAvailable)
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    if (token == generation) {
                        _state.update {
                            it.copy(isAppending = false, message = "Could not load more posts. Try again.")
                        }
                    }
                }
            }
        }
    }
}

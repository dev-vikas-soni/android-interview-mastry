package com.example.offlinefeed.ui

import com.example.offlinefeed.data.FeedPost
import com.example.offlinefeed.data.FeedRepository
import androidx.lifecycle.ViewModelStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun searchIsDebouncedAndRefreshesMatchingQuery() = runTest(dispatcher) {
        val repository = FakeFeedRepository()
        val store = ViewModelStore()
        val viewModel = FeedViewModel(repository, debounceMillis = 300)
        store.put("feed", viewModel)
        runCurrent()

        viewModel.onQueryChanged("cat")
        advanceTimeBy(299)
        runCurrent()
        assertTrue(repository.refreshedQueries.isEmpty())

        advanceTimeBy(1)
        runCurrent()
        assertEquals(listOf("cat"), repository.refreshedQueries)
        store.clear()
    }

    @Test
    fun loadMoreIsSerializedAndAdvancesPage() = runTest(dispatcher) {
        val repository = FakeFeedRepository().apply {
            rows.value = listOf(FeedPost(1, "one", "body"))
        }
        val store = ViewModelStore()
        val viewModel = FeedViewModel(repository, debounceMillis = 0)
        store.put("feed", viewModel)
        runCurrent()
        viewModel.loadNextPage()
        viewModel.loadNextPage()
        advanceUntilIdle()

        assertEquals(listOf(2), repository.loadedPages)
        assertFalse(viewModel.state.value.isAppending)
        store.clear()
    }

    private class FakeFeedRepository : FeedRepository {
        val rows = MutableStateFlow<List<FeedPost>>(emptyList())
        val refreshedQueries = mutableListOf<String>()
        val loadedPages = mutableListOf<Int>()

        override fun observe(query: String): Flow<List<FeedPost>> = rows
        override suspend fun refresh(query: String): Boolean {
            refreshedQueries += query
            return true
        }
        override suspend fun loadPage(query: String, page: Int): Boolean {
            loadedPages += page
            return false
        }
    }
}

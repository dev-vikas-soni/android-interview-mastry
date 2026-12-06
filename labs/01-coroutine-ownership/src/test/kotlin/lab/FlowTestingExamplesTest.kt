package lab

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.backgroundScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class FlowTestingExamplesTest {
    @Test
    fun debounceEmitsOnlyAfterQuietWindow() = runTest {
        val query = MutableStateFlow("")
        val emitted = mutableListOf<String>()

        val collector = backgroundScope.launch {
            query.debounce(300)
                .filter { it.isNotBlank() }
                .toList(emitted)
        }
        runCurrent()

        query.value = "k"
        advanceTimeBy(299)
        runCurrent()
        assertTrue(emitted.isEmpty())

        advanceTimeBy(1)
        runCurrent()
        assertEquals(listOf("k"), emitted)

        collector.cancel()
    }

    @Test
    fun cancellationRunsCleanup() = runTest {
        var cleanedUp = false
        val job = backgroundScope.launch {
            try {
                awaitCancellation()
            } finally {
                cleanedUp = true
            }
        }

        runCurrent()
        job.cancel()
        runCurrent()
        assertTrue(cleanedUp)
    }
}

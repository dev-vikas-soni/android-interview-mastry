package lab

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.advanceUntilIdle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.test.assertFails

class ProfileLoaderTest {
    @Test
    fun emptyInputDoesNotCallFetcher() = runTest {
        var calls = 0
        val loader = ProfileLoader({ calls++; Profile(it) })
        assertEquals(emptyList(), loader.loadAll(emptyList()))
        assertEquals(0, calls)
    }

    @Test
    fun preservesInputOrderWhenCompletionOrderDiffers() = runTest {
        val gates = mapOf("a" to CompletableDeferred<Unit>(), "b" to CompletableDeferred<Unit>())
        val loader = ProfileLoader({ id ->
            gates[id]?.await()
            Profile(id)
        }, parallelism = 2)

        val result = async { loader.loadAll(listOf("a", "b")) }
        runCurrent()
        gates.getValue("b").complete(Unit)
        runCurrent()
        gates.getValue("a").complete(Unit)
        assertEquals(listOf(Profile("a"), Profile("b")), result.await())
    }

    @Test
    fun neverExceedsConfiguredParallelism() = runTest {
        var active = 0
        var peak = 0
        val loader = ProfileLoader({ id ->
            active++
            peak = maxOf(peak, active)
            try {
                kotlinx.coroutines.yield()
                Profile(id)
            } finally {
                active--
            }
        }, parallelism = 2)

        loader.loadAll((1..12).map(Int::toString))
        assertEquals(0, active)
        assertTrue(peak <= 2)
        assertEquals(2, peak)
    }

    @Test
    fun callerCancellationCancelsInFlightFetches() = runTest {
        var fetchCancelled = false
        val loader = ProfileLoader({
            try {
                awaitCancellation()
            } catch (cancelled: CancellationException) {
                fetchCancelled = true
                throw cancelled
            }
        })
        val job = async { loader.loadAll(listOf("a", "b")) }
        runCurrent()
        job.cancel()
        job.join()
        assertTrue(fetchCancelled)
    }

    @Test
    fun rejectsNonPositiveParallelism() {
        assertFailsWith<IllegalArgumentException> {
            ProfileLoader({ Profile(it) }, parallelism = 0)
        }
    }

    @Test
    fun childFailureFailsOperation() = runTest {
        val loader = ProfileLoader({ id ->
            if (id == "bad") error("fetch failed")
            kotlinx.coroutines.awaitCancellation()
        }, parallelism = 2)

        var failure: Throwable? = null
        try {
            loader.loadAll(listOf("blocked", "bad"))
        } catch (caught: Throwable) {
            failure = caught
        }
        assertTrue(failure is IllegalStateException)
    }
}

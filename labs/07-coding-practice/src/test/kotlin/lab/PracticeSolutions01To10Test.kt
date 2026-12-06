package lab

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.runCurrent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class PracticeSolutions01To10Test {
    @Test fun longestSubstringUsesCodePointsAndSlidingWindow() {
        assertEquals(0, longestUniqueCodePointSubstringLength(""))
        assertEquals(3, longestUniqueCodePointSubstringLength("a😀b😀"))
        assertEquals(3, longestUniqueCodePointSubstringLength("abcabcbb"))
    }

    @Test fun intervalsMergeClosedTouchingRangesAndRejectMalformedInput() {
        assertEquals(
            listOf(Interval(1, 8), Interval(10, 12)),
            mergeIntervals(listOf(Interval(5, 8), Interval(1, 3), Interval(3, 6), Interval(10, 12))),
        )
        assertFailsWith<IllegalArgumentException> { Interval(4, 3) }
    }

    @Test fun topKHasDeterministicTieBreakAndHandlesInvalidK() {
        assertEquals(listOf(1, 2), topKFrequent(intArrayOf(2, 1, 2, 1, 3), 2))
        assertEquals(emptyList(), topKFrequent(intArrayOf(1), 0))
    }

    @Test fun lruPromotesHitsAndEvictsLeastRecentlyUsed() {
        val cache = LruCache<Int, String>(2)
        cache.put(1, "one"); cache.put(2, "two")
        assertEquals("one", cache[1])
        cache.put(3, "three")
        assertNull(cache[2])
        assertEquals("one", cache[1])
        assertEquals(2, cache.size)
        assertEquals(0, LruCache<Int, String>(0).also { it.put(1, "x") }.size)
    }

    @Test fun searchDebouncesCancelsPreviousAndClearsBlankQuery() = runTest {
        val calls = mutableListOf<String>()
        val coordinator = SearchCoordinator(this, 300L) { query -> calls += query; query.uppercase() }
        coordinator.submit(" first ")
        advanceTimeBy(200)
        coordinator.submit("second")
        advanceTimeBy(299)
        assertTrue(calls.isEmpty())
        advanceTimeBy(1)
        runCurrent()
        assertEquals(listOf("second"), calls)
        assertEquals("SECOND", coordinator.results.value)
        coordinator.submit("  ")
        assertNull(coordinator.results.value)
    }

    @Test fun searchDoesNotPublishLateResultFromCancellationIgnoringDependency() = runTest {
        val coordinator = SearchCoordinator(this, 0L) { query ->
            if (query == "old") {
                kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
                    kotlinx.coroutines.delay(100)
                }
            } else {
                kotlinx.coroutines.delay(1)
            }
            query
        }
        coordinator.submit("old")
        runCurrent()
        coordinator.submit("new")
        advanceUntilIdle()
        assertEquals("new", coordinator.results.value)
    }

    @Test fun retryStopsOnPermanentFailureWithoutExtraDelay() = runTest {
        var calls = 0
        assertFailsWith<IllegalArgumentException> {
            retry(5, { false }, { error("must not delay") }) {
                calls++
                throw IllegalArgumentException("invalid input")
            }
        }
        assertEquals(1, calls)
    }

    @Test fun boundedMapperLimitsConcurrencyAndPreservesInputOrder() = runTest {
        var active = 0
        var peak = 0
        val result = mapBounded((1..8).toList(), 2) { value ->
            active++
            peak = maxOf(peak, active)
            kotlinx.coroutines.delay((9 - value).toLong())
            active--
            value * 2
        }
        assertEquals((1..8).map { it * 2 }, result)
        assertEquals(2, peak)
    }

    @Test fun ttlExpiresAtBoundaryAndRejectsNegativeClock() {
        var now = 10L
        val cache = TtlCache<String, String>(5) { now }
        cache.put("k", "v")
        now = 14
        assertEquals("v", cache.get("k"))
        now = 15
        assertNull(cache.get("k"))
        var invalidClock = -1L
        val invalid = TtlCache<String, String>(5) { invalidClock }
        assertFailsWith<IllegalArgumentException> { invalid.put("x", "y") }
    }

    @Test fun anagramsPreserveFirstSeenGroupAndMemberOrder() {
        assertEquals(listOf(listOf("eat", "ate", "tea"), listOf("tan", "nat"), listOf("bat")),
            groupAnagrams(listOf("eat", "tan", "ate", "nat", "bat", "tea")))
    }

    @Test fun firstUniqueCharacterReturnsFirstOrNull() {
        assertEquals('w', firstUniqueChar("swiss"))
        assertNull(firstUniqueChar("aabb"))
    }

    @Test fun retryHonorsAttemptCountAndDoesNotRetryCancellation() = runTest {
        var calls = 0
        val value = retry(3, { true }, { attempt -> assertEquals(calls, attempt) }) {
            calls++
            if (calls < 3) error("transient")
            "ok"
        }
        assertEquals("ok", value)
        assertEquals(3, calls)

        var cancelledCalls = 0
        assertFailsWith<CancellationException> {
            retry(4, { true }, { error("must not delay") }) {
                cancelledCalls++
                throw CancellationException("cancel")
            }
        }
        assertEquals(1, cancelledCalls)
    }
}

package lab

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.assertFailsWith

class PracticeSolutionsTest {
    @Test fun flattenPreservesPreorderAndBreaksCyclesById() {
        val repeated = CommentNode("a", "duplicate", emptyList())
        val child = CommentNode("b", "child", listOf(repeated))
        val root = CommentNode("a", "root", listOf(child))
        assertEquals(listOf("a", "b"), flattenComments(listOf(root)).map { it.id })
    }

    @Test fun limiterExpiresBoundaryAndIsolatesKeys() {
        var now = 100L
        val limiter = SlidingWindowRateLimiter(2, 10) { now }
        assertTrue(limiter.allow("a"))
        assertTrue(limiter.allow("a"))
        assertFalse(limiter.allow("a"))
        assertTrue(limiter.allow("b"))
        now = 110L // event at cutoff is expired by contract
        assertTrue(limiter.allow("a"))
    }

    @Test fun limiterRejectsClockRegression() {
        var now = 50L
        val limiter = SlidingWindowRateLimiter(2, 10) { now }
        assertTrue(limiter.allow("a"))
        now = 49L
        assertFailsWith<IllegalArgumentException> { limiter.allow("a") }
    }

    @Test fun pageAccumulatorDeduplicatesAndRejectsRepeatedCursor() {
        val pages = PageAccumulator<String, String> { it }
        pages.reset(CursorPage(listOf("a", "b"), "c1"))
        pages.append(CursorPage(listOf("b", "c"), "c2"), "c1")
        assertEquals(listOf("a", "b", "c"), pages.snapshot())
        assertFailsWith<IllegalArgumentException> {
            pages.append(CursorPage(emptyList(), "c3"), "c1")
        }
    }

    @Test fun topologicalOrderPlacesDependenciesFirst() {
        val result = topologicalOrder(listOf("app", "lib", "base"), mapOf("app" to listOf("lib"), "lib" to listOf("base")))
        assertTrue(result.indexOf("base") < result.indexOf("lib"))
        assertTrue(result.indexOf("lib") < result.indexOf("app"))
    }

    @Test fun topologicalOrderReportsCycleAndUnknownNodes() {
        assertFailsWith<IllegalArgumentException> {
            topologicalOrder(listOf("a", "b"), mapOf("a" to listOf("b"), "b" to listOf("a")))
        }
        assertFailsWith<IllegalArgumentException> {
            topologicalOrder(listOf("a"), mapOf("a" to listOf("missing")))
        }
    }

    @Test fun productLinkValidationUsesExactHostAndRejectsTraversal() {
        val hosts = setOf("shop.example.com")
        assertEquals("https://shop.example.com/products/42", normalizeProductLink("https://shop.example.com/products/42?utm=x", hosts).toString())
        assertNull(normalizeProductLink("https://shop.example.com.evil.test/products/42", hosts))
        assertNull(normalizeProductLink("https://shop.example.com/products/%2e%2e/admin", hosts))
        assertNull(normalizeProductLink("http://shop.example.com/products/42", hosts))
        assertNull(normalizeProductLink("https://user@shop.example.com/products/42", hosts))
    }
}

package com.example.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class GreetingServiceTest {
    @Test
    fun trimsNameAndUsesPlatformAdapter() {
        assertEquals("Hello, Ada from ${platformName()}", GreetingService().greet(" Ada "))
    }

    @Test
    fun rejectsBlankName() {
        assertFailsWith<IllegalArgumentException> {
            GreetingService().greet("   ")
        }
    }
}

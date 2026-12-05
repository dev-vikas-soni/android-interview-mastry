package com.example.shared

import kotlin.test.Test
import kotlin.test.assertEquals

class JvmPlatformTest {
    @Test
    fun platformAdapterIsJvm() {
        assertEquals("JVM", platformName())
    }
}

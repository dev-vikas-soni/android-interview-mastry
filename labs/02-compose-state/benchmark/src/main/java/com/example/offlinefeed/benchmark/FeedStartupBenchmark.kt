package com.example.offlinefeed.benchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FeedStartupBenchmark {
    @get:Rule val benchmarkRule = MacrobenchmarkRule()

    @Test fun coldStartup() = measureStartup(StartupMode.COLD)

    @Test fun warmStartup() = measureStartup(StartupMode.WARM)

    @Test fun hotStartup() = measureStartup(StartupMode.HOT)

    private fun measureStartup(mode: StartupMode) = benchmarkRule.measureRepeated(
        packageName = "com.example.offlinefeed",
        metrics = listOf(StartupTimingMetric()),
        compilationMode = CompilationMode.Partial(),
        startupMode = mode,
        iterations = 10,
        setupBlock = { pressHome() },
    ) {
        startActivityAndWait()
    }
}

package `in`.kynetra.app.benchmark

import androidx.baselineprofile.BaselineProfileRule
import androidx.baselineprofile.CriticalProfileRule
import androidx.baselineprofile.Filter
import androidx.benchmark.junit4.BaselineProfileMode
import androidx.benchmark.junit4.BaselineProfileRule
import androidx.benchmark.junit4.BenchmarkRule
import androidx.benchmark.junit4.repeatedMeasurements
import androidx.benchmark.macro.junit4.CompilationMode
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.benchmark.macro.junit4.minSdkVersion
import androidx.benchmark.macro.junit4.repeatedMeasurements
import androidx.benchmark.macro.junit4.startActivityAndWait
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StartupBenchmark {

    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun coldStartup() = benchmarkRule.measureRepeated(
        packageName = "in.kynetra.app",
        metrics = listOf(
            androidx.benchmark.macro.junit4.StartupTimingMetric()
        ),
        repetitions = 5,
        startupMode = CompilationMode.None()
    ) {
        pressHome()
        startActivityAndWait()
    }

    @Test
    fun warmStartup() = benchmarkRule.measureRepeated(
        packageName = "in.kynetra.app",
        metrics = listOf(
            androidx.benchmark.macro.junit4.StartupTimingMetric()
        ),
        repetitions = 5,
        startupMode = CompilationMode.Partial()
    ) {
        startActivityAndWait()
    }
}

@RunWith(AndroidJUnit4::class)
class ListScrollBenchmark {

    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun scrollHomeScreen() = benchmarkRule.measureRepeated(
        packageName = "in.kynetra.app",
        metrics = listOf(
            androidx.benchmark.macro.junit4.FrameTimingMetric()
        ),
        repetitions = 5,
        startupMode = CompilationMode.None()
    ) {
        pressHome()
        startActivityAndWait()
        // Scroll down the list
        repeat(10) {
            swipe(androidx.benchmark.macro.junit4.Direction.DOWN, 0.5f, 0.8f, 0.5f, 0.2f)
            sleep(500L)
        }
    }
}

package `in`.kynetra.app

import androidx.baselineprofile.BaselineProfileRule
import androidx.baselineprofile.CriticalProfileRule
import androidx.baselineprofile.Filter
import androidx.baselineprofile.Src
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {

    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    @Test
    fun collectBaselineProfile() {
        baselineProfileRule.collect(
            packageName = "in.kynetra.app",
            profileId = "startup"
        ) {
            // Press home to ensure cold start
            pressHome()
            // Start the main activity
            startActivityAndWait()
            // Wait for initial render
            sleep(2000L)
        }
    }
}

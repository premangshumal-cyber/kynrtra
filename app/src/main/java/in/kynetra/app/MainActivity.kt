package `in`.kynetra.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatDelegate
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModelProvider
import dagger.hilt.android.AndroidEntryPoint
import `in`.kynetra.app.di.KynetraApplication
import `in`.kynetra.app.ui.navigation.AppNavGraph
import `in`.kynetra.app.ui.theme.KynetraTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var viewModelFactory: ViewModelProvider.Factory

    private val onUpdateAvailable = {
        // Handle update available - could navigate to UpdateScreen
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply theme before inflating content
        val app = application as KynetraApplication
        val dark = app.securePrefs.getBoolean("dark", false)
        AppCompatDelegate.setDefaultNightMode(
            if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
        super.onCreate(savedInstanceState)

        setContent {
            KynetraTheme {
                AppNavGraph(
                    onUpdateAvailable = onUpdateAvailable,
                    onNavigateHome = {
                        // Navigate to home - handled by nav graph
                    }
                )
            }
        }
    }
}

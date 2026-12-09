package `in`.kynetra.app.ui.navigation

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import `in`.kynetra.app.ui.screen.BookmarksScreen
import `in`.kynetra.app.ui.screen.HomeScreen
import `in`.kynetra.app.ui.screen.NoticeDetailScreen
import `in`.kynetra.app.ui.screen.SearchScreen
import `in`.kynetra.app.ui.screen.SettingsScreen
import `in`.kynetra.app.ui.screen.SplashScreen
import `in`.kynetra.app.ui.screen.UpdateScreen
import `in`.kynetra.app.ui.viewmodel.BookmarkViewModel
import `in`.kynetra.app.ui.viewmodel.NoticeViewModel

sealed class Screen {
    object Home : Screen()
    object NoticeDetail : Screen() {
        data class Params(val noticeId: String)
    }
    object Bookmarks : Screen()
    object Search : Screen()
    object Settings : Screen()
    object Splash : Screen()
    object Update : Screen()
}

@Composable
fun AppNavGraph(
    onUpdateAvailable: () -> Unit,
    onNavigateHome: () -> Unit
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Splash.toString()) {
        composable<Screen.Splash> {
            SplashScreen(onNavigateHome = onNavigateHome)
        }
        composable<Screen.Home> {
            val viewModel: NoticeViewModel = hiltViewModel()
            HomeScreen(viewModel = viewModel, onUpdateAvailable = onUpdateAvailable)
        }
        composable<Screen.NoticeDetail> {
            val args = Screen.NoticeDetail.Params.fromNavArgs(it.currentBackStackEntryAsState().value.arguments)
            NoticeDetailScreen(noticeId = args.noticeId, onUpdateAvailable = onUpdateAvailable)
        }
        composable<Screen.Bookmarks> {
            val viewModel: BookmarkViewModel = hiltViewModel()
            BookmarksScreen(viewModel = viewModel, onUpdateAvailable = onUpdateAvailable)
        }
        composable<Screen.Search> {
            SearchScreen(onUpdateAvailable = onUpdateAvailable)
        }
        composable<Screen.Settings> {
            SettingsScreen(onUpdateAvailable = onUpdateAvailable)
        }
        composable<Screen.Update> {
            UpdateScreen(onUpdateAvailable = onUpdateAvailable)
        }
    }

    fun NavGraphScreen.toString(): String = when (this) {
        is Screen.Home -> "home"
        is Screen.NoticeDetail -> "notice_detail/{noticeId}"
        is Screen.Bookmarks -> "bookmarks"
        is Screen.Search -> "search"
        is Screen.Settings -> "settings"
        is Screen.Splash -> "splash"
        is Screen.Update -> "update"
    }
}

private fun Screen.NoticeDetail.Params.fromNavArgs(args: android.os.Bundle?): Screen.NoticeDetail.Params {
    return Params(noticeId = args?.getString("noticeId") ?: "")
}

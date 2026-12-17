package com.signspeak.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.signspeak.app.ui.screens.PlaceholderScreen
import com.signspeak.app.ui.screens.TranslateScreen

// Each owner replaces ONLY their own placeholder line(s):
//  Rabia   -> SPLASH, ONBOARDING, HOME, LEARN_SIGNS, SIGN_DETAIL
//  Tayyaba -> TRANSLATE
//  Eman    -> HISTORY, SETTINGS, HELP, ABOUT
@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME, // Rabia: change to Routes.SPLASH once splash is built
        modifier = modifier
    ) {
        composable(Routes.SPLASH) { PlaceholderScreen("Splash") }
        composable(Routes.ONBOARDING) { PlaceholderScreen("Onboarding") }
        composable(Routes.HOME) { PlaceholderScreen("Home") }
        composable(Routes.TRANSLATE) { TranslateScreen() }
        composable(Routes.LEARN_SIGNS) { PlaceholderScreen("Learn Signs") }
        composable(
            route = Routes.SIGN_DETAIL,
            arguments = listOf(navArgument("signId") { type = NavType.StringType })
        ) { backStackEntry ->
            val signId = backStackEntry.arguments?.getString("signId").orEmpty()
            PlaceholderScreen("Sign Detail: $signId")
        }
        composable(Routes.HISTORY) { PlaceholderScreen("History") }
        composable(Routes.SETTINGS) { PlaceholderScreen("Settings") }
        composable(Routes.HELP) { PlaceholderScreen("Help & Tips") }
        composable(Routes.ABOUT) { PlaceholderScreen("About") }
    }
}

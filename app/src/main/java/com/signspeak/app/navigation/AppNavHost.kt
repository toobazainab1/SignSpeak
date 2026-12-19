package com.signspeak.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.signspeak.app.data.local.OnboardingPrefs
import com.signspeak.app.ui.screens.PlaceholderScreen
import com.signspeak.app.ui.screens.TranslateScreen
import com.signspeak.app.ui.screens.home.HomeScreen
import com.signspeak.app.ui.screens.learn.LearnSignsScreen
import com.signspeak.app.ui.screens.learn.SignDetailScreen
import com.signspeak.app.ui.screens.onboarding.OnboardingScreen
import com.signspeak.app.ui.screens.splash.SplashScreen

// Each owner replaces ONLY their own lines:
//  Eman -> HISTORY, SETTINGS, HELP, ABOUT
// (SPLASH, ONBOARDING, HOME, TRANSLATE, LEARN_SIGNS and SIGN_DETAIL are finished.)
@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val onboardingPrefs = remember { OnboardingPrefs(context) }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        modifier = modifier
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(onFinished = {
                val next = if (onboardingPrefs.completed) Routes.HOME else Routes.ONBOARDING
                navController.navigate(next) { popUpTo(Routes.SPLASH) { inclusive = true } }
            })
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen(onDone = {
                onboardingPrefs.completed = true
                navController.navigate(Routes.HOME) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
            })
        }
        composable(Routes.HOME) {
            HomeScreen(
                onTranslate = { navController.navigate(Routes.TRANSLATE) },
                onLearn = { navController.navigate(Routes.LEARN_SIGNS) },
                onHistory = { navController.navigate(Routes.HISTORY) },
                onSettings = { navController.navigate(Routes.SETTINGS) },
                onHelp = { navController.navigate(Routes.HELP) }
            )
        }
        composable(Routes.TRANSLATE) { TranslateScreen() }
        composable(Routes.LEARN_SIGNS) {
            LearnSignsScreen(
                onBack = { navController.popBackStack() },
                onOpenSign = { navController.navigate(Routes.signDetail(it)) }
            )
        }
        composable(
            route = Routes.SIGN_DETAIL,
            arguments = listOf(navArgument("signId") { type = NavType.StringType })
        ) { backStackEntry ->
            val signId = backStackEntry.arguments?.getString("signId").orEmpty()
            SignDetailScreen(
                signId = signId,
                onBack = { navController.popBackStack() },
                onPractice = { navController.navigate(Routes.TRANSLATE) }
            )
        }
        composable(Routes.HISTORY) { PlaceholderScreen("History") }
        composable(Routes.SETTINGS) { PlaceholderScreen("Settings") }
        composable(Routes.HELP) { PlaceholderScreen("Help & Tips") }
        composable(Routes.ABOUT) { PlaceholderScreen("About") }
    }
}
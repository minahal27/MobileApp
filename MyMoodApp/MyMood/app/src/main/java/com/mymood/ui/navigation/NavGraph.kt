package com.mymood.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mymood.ui.screens.AddEditScreen
import com.mymood.ui.screens.HistoryScreen
import com.mymood.ui.screens.HomeScreen
import com.mymood.ui.screens.LoginScreen
import com.mymood.ui.screens.SettingsScreen
import com.mymood.ui.screens.SplashScreen
import com.mymood.viewmodel.AuthState
import com.mymood.viewmodel.AuthViewModel
import com.mymood.viewmodel.MoodViewModel
import com.mymood.viewmodel.SettingsViewModel

object Routes {
    const val Splash = "splash"
    const val Login = "login"
    const val Home = "home"
    const val History = "history"
    const val Settings = "settings"
    const val Add = "add"
    const val Edit = "edit/{id}"
}

@Composable
fun NavGraph(
    authVmFactory: ViewModelProvider.Factory,
    moodVmFactory: ViewModelProvider.Factory,
    settingsVmFactory: ViewModelProvider.Factory,
) {
    val navController = rememberNavController()

    val authVm: AuthViewModel = viewModel(factory = authVmFactory)
    val moodVm: MoodViewModel = viewModel(factory = moodVmFactory)
    val settingsVm: SettingsViewModel = viewModel(factory = settingsVmFactory)

    NavHost(navController = navController, startDestination = Routes.Splash) {
        composable(Routes.Splash) {
            val hasPassword by authVm.hasPassword.collectAsState()
            SplashScreen(
                hasPassword = hasPassword,
                onDone = { _ ->
                    navController.navigate(Routes.Login) {
                        popUpTo(Routes.Splash) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.Login) {
            val hasPassword by authVm.hasPassword.collectAsState()
            val authState by authVm.authState.collectAsState()

            LoginScreen(
                isFirstTime = !hasPassword,
                authState = authState,
                onSubmit = { pwd ->
                    if (!hasPassword) authVm.setPassword(pwd) else authVm.login(pwd)
                },
                onDismissError = { authVm.resetAuthState() }
            )

            LaunchedEffect(authState) {
                if (authState is AuthState.Success) {
                    authVm.resetAuthState()
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Login) { inclusive = true }
                    }
                }
            }
        }

        composable(Routes.Home) {
            HomeScreen(
                moodVm = moodVm,
                onAdd = { navController.navigate(Routes.Add) },
                onHistory = { navController.navigate(Routes.History) },
                onSettings = { navController.navigate(Routes.Settings) },
                onEdit = { id -> navController.navigate("edit/$id") }
            )
        }

        composable(Routes.History) {
            HistoryScreen(
                moodVm = moodVm,
                onBack = { navController.popBackStack() },
                onAdd = { navController.navigate(Routes.Add) },
                onEdit = { id -> navController.navigate("edit/$id") }
            )
        }

        composable(Routes.Settings) {
            SettingsScreen(
                settingsVm = settingsVm,
                authVm = authVm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.Add) {
            AddEditScreen(
                moodVm = moodVm,
                entryId = null,
                onDone = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.Edit,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id")
            AddEditScreen(
                moodVm = moodVm,
                entryId = id,
                onDone = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }
    }
}

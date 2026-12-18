package com.pocketcode.native.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.hilt.navigation.compose.hiltViewModel
import com.pocketcode.native.ui.screen.EditorScreen
import com.pocketcode.native.ui.screen.LanguagePacksScreen
import com.pocketcode.native.ui.screen.LinuxSetupScreen
import com.pocketcode.native.ui.screen.SettingsScreen
import com.pocketcode.native.ui.screen.TerminalScreen
import com.pocketcode.native.linux.LinuxEnvironmentManager
import com.pocketcode.native.linux.ProotSessionManager
import com.pocketcode.native.project.ProjectManager
import com.pocketcode.native.ui.viewmodel.EditorViewModel
import com.pocketcode.native.ui.viewmodel.TerminalViewModelWrapper
import com.pocketcode.native.ui.viewmodel.LinuxViewModel
import com.pocketcode.native.ui.viewmodel.SettingsViewModel

fun rememberPocketCodeNavigator() = rememberNavController()

@Composable
fun PocketCodeNavigator(
    navController: NavHostController,
    projectManager: ProjectManager,
    linuxManager: LinuxEnvironmentManager,
    sessionManager: ProotSessionManager
) {
    val editorViewModel: EditorViewModel = hiltViewModel()
    val terminalViewModel: TerminalViewModelWrapper = hiltViewModel()
    val linuxViewModel: LinuxViewModel = hiltViewModel()
    val settingsViewModel: SettingsViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Setup.route
    ) {
        composable(route = Screen.Setup.route) {
            LinuxSetupScreen(
                navController = navController,
                linuxViewModel = linuxViewModel
            )
        }
        composable(
            route = Screen.Editor.route,
            arguments = listOf(
                androidx.navigation.NavArgument(Screen.Editor.projectPathArg) {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val projectPath = backStackEntry.arguments?.getString(Screen.Editor.projectPathArg) ?: ""
            EditorScreen(
                navController = navController,
                projectManager = projectManager,
                linuxManager = linuxManager,
                sessionManager = sessionManager
            )
        }
        composable(
            route = Screen.Terminal.route,
            arguments = listOf(
                androidx.navigation.NavArgument(Screen.Terminal.projectPathArg) {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val projectPath = backStackEntry.arguments?.getString(Screen.Terminal.projectPathArg) ?: ""
            TerminalScreen(
                navController = navController,
                projectManager = projectManager,
                linuxManager = linuxManager,
                sessionManager = sessionManager
            )
        }
        composable(route = Screen.Settings.route) {
            SettingsScreen(
                navController = navController,
                settingsViewModel = settingsViewModel
            )
        }
        composable(route = Screen.LanguagePacks.route) {
            LanguagePacksScreen(
                navController = navController,
                linuxViewModel = linuxViewModel
            )
        }
    }
}

object Screen {
    object Setup {
        const val route = "setup"
    }
    object Editor {
        const val route = "editor"
        const val projectPathArg = "projectPath"
    }
    object Terminal {
        const val route = "terminal"
        const val projectPathArg = "projectPath"
    }
    object Settings {
        const val route = "settings"
    }
    object LanguagePacks {
        const val route = "language_packs"
    }
}

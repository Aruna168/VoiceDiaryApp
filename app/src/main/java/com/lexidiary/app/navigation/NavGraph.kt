package com.lexidiary.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.lexidiary.app.ui.screens.EntryScreen
import com.lexidiary.app.ui.screens.HomeScreen
import com.lexidiary.app.ui.screens.CalendarScreen
import com.lexidiary.app.ui.screens.InsightsScreen
import com.lexidiary.app.ui.screens.ExportScreen
import com.lexidiary.app.ui.screens.ProfileScreen
import com.lexidiary.app.data.repo.DiaryRepository
import com.lexidiary.app.ui.diaries.DiariesScreen
import com.lexidiary.app.auth.AuthManager

/**
 * Navigation routes for the LexiDiary app
 */
object NavRoutes {
    const val DIARIES = "diaries"
    const val DIARY_PAGER = "diary/{diaryId}"
    const val HOME = "home"
    const val ENTRY = "entry/{entryId}"
    const val DEVICES = "devices"
    const val CALENDAR = "calendar"
    const val INSIGHTS = "insights"
    const val EXPORT = "export"
    const val PROFILE = "profile"
}

/**
 * Navigation graph for the LexiDiary app.
 * 
 * Defines the navigation structure.
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    homeViewModel: com.lexidiary.app.ui.HomeViewModel?,
    entryViewModelFactory: (Long) -> com.lexidiary.app.ui.EntryViewModel?,
    repository: DiaryRepository,
    authManager: AuthManager
) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.DIARIES
    ) {
        composable(NavRoutes.CALENDAR) { CalendarScreen() }
        composable(NavRoutes.INSIGHTS) { InsightsScreen() }
        composable(NavRoutes.EXPORT) { ExportScreen(repository) }
        composable(NavRoutes.PROFILE) { 
            ProfileScreen(
                authManager = authManager,
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    authManager.logout()
                    // Navigation will be handled by MainActivity's LaunchedEffect
                }
            )
        }

        composable(NavRoutes.DIARIES) {
            DiariesScreen(
                onOpenDiary = { diaryId ->
                    // Navigate to home screen for the selected diary
                    navController.navigate("home?diaryId=$diaryId")
                }
            )
        }

        composable(
            route = NavRoutes.DIARY_PAGER,
            arguments = listOf(
                navArgument("diaryId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val diaryId = backStackEntry.arguments?.getLong("diaryId") ?: 0L
            // You can implement a diary pager or list of entries here
            // For now, just show a placeholder
            androidx.compose.material3.Text("Diary $diaryId - Coming Soon!")
        }

        // Home screen for a diary, with entry list
        composable(
            route = NavRoutes.HOME + "?diaryId={diaryId}",
            arguments = listOf(
                navArgument("diaryId") {
                    type = NavType.LongType
                    defaultValue = 1L
                }
            )
        ) { backStackEntry ->
            val diaryId = backStackEntry.arguments?.getLong("diaryId") ?: 1L
            
            // Create a local ViewModel if one wasn't provided
            val viewModel = homeViewModel ?: androidx.lifecycle.viewmodel.compose.viewModel {
                com.lexidiary.app.ui.HomeViewModel(repository, diaryId)
            }
            
            HomeScreen(
                viewModel = viewModel,
                onEntryClick = { entryId ->
                    navController.navigate("entry/$entryId")
                },
                onOpenCalendar = { navController.navigate(NavRoutes.CALENDAR) },
                onOpenInsights = { navController.navigate(NavRoutes.INSIGHTS) },
                onOpenExport = { navController.navigate(NavRoutes.EXPORT) },
                onOpenProfile = { navController.navigate(NavRoutes.PROFILE) }
            )
        }

        composable(
            route = NavRoutes.ENTRY,
            arguments = listOf(
                navArgument("entryId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getLong("entryId") ?: 0L
            // Handle null EntryViewModel more gracefully
            val entryViewModel = entryViewModelFactory(entryId)
            if (entryViewModel != null) {
                EntryScreen(
                    viewModel = entryViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            } else {
                // Show a simple error message if EntryViewModel is null
                androidx.compose.material3.Text(
                    text = "Error: Could not load entry $entryId",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

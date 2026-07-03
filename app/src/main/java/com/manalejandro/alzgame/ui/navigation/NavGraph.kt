package com.manalejandro.alzgame.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.manalejandro.alzgame.data.GameRepository
import com.manalejandro.alzgame.data.models.GameType
import com.manalejandro.alzgame.data.models.MemoryType
import com.manalejandro.alzgame.ui.screens.GamePlayScreen
import com.manalejandro.alzgame.ui.screens.GameSelectionScreen
import com.manalejandro.alzgame.ui.screens.HomeScreen
import com.manalejandro.alzgame.ui.screens.RecommendationsScreen
import com.manalejandro.alzgame.ui.screens.ReportsScreen
import com.manalejandro.alzgame.viewmodel.GameViewModel
import com.manalejandro.alzgame.viewmodel.ReportViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    gameRepository: GameRepository,
    gameViewModel: GameViewModel,
    reportViewModel: ReportViewModel
) {
    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(
                onStartShortTerm = { navController.navigate(Screen.GameSelection.route) },
                onStartLongTerm = {
                    navController.navigate(
                        Screen.GamePlay.createRoute(GameType.COLOR, 1, MemoryType.LONG_TERM)
                    )
                },
                onViewReports = { navController.navigate(Screen.Reports.route) },
                onViewRecommendations = { navController.navigate(Screen.Recommendations.route) }
            )
        }

        composable(Screen.GameSelection.route) {
            GameSelectionScreen(
                onGameSelected = { gameType, level ->
                    navController.navigate(
                        Screen.GamePlay.createRoute(gameType, level, MemoryType.SHORT_TERM)
                    )
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.GamePlay.route,
            arguments = listOf(
                navArgument("gameType") { type = NavType.StringType },
                navArgument("level") { type = NavType.IntType },
                navArgument("memoryType") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val gameType = GameType.valueOf(backStackEntry.arguments?.getString("gameType") ?: "COLOR")
            val level = backStackEntry.arguments?.getInt("level") ?: 1
            val memoryType = MemoryType.valueOf(backStackEntry.arguments?.getString("memoryType") ?: "SHORT_TERM")

            GamePlayScreen(
                gameType = gameType,
                level = level,
                memoryType = memoryType,
                gameViewModel = gameViewModel,
                onBack = { navController.popBackStack() },
                onHome = {
                    navController.popBackStack(Screen.Home.route, false)
                }
            )
        }

        composable(Screen.Reports.route) {
            ReportsScreen(
                reportViewModel = reportViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Recommendations.route) {
            RecommendationsScreen(
                gameRepository = gameRepository,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

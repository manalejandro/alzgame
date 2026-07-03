package com.manalejandro.alzgame.ui.navigation

import com.manalejandro.alzgame.data.models.GameType
import com.manalejandro.alzgame.data.models.MemoryType

sealed class Screen(val route: String) {
    data object Home : Screen("home")

    data object GameSelection : Screen("game_selection")

    data object GamePlay : Screen("game_play/{gameType}/{level}/{memoryType}") {
        fun createRoute(gameType: GameType, level: Int, memoryType: MemoryType): String {
            return "game_play/$gameType/$level/$memoryType"
        }
    }

    data object Reports : Screen("reports")

    data object Recommendations : Screen("recommendations")
}

package com.manalejandro.alzgame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.manalejandro.alzgame.data.GameRepository
import com.manalejandro.alzgame.ui.navigation.NavGraph
import com.manalejandro.alzgame.ui.theme.AlzgameTheme
import com.manalejandro.alzgame.viewmodel.GameViewModel
import com.manalejandro.alzgame.viewmodel.ReportViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val gameRepository = GameRepository(applicationContext)

        setContent {
            AlzgameTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    val gameViewModel: GameViewModel = viewModel()
                    val reportViewModel: ReportViewModel = viewModel()

                    NavGraph(
                        navController = navController,
                        gameRepository = gameRepository,
                        gameViewModel = gameViewModel,
                        reportViewModel = reportViewModel
                    )
                }
            }
        }
    }
}

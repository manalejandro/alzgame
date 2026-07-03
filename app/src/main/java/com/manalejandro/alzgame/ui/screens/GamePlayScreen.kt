package com.manalejandro.alzgame.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manalejandro.alzgame.data.models.GameType
import com.manalejandro.alzgame.data.models.MemoryType
import com.manalejandro.alzgame.ui.components.ColorOptionButton
import com.manalejandro.alzgame.ui.components.CountdownTimer
import com.manalejandro.alzgame.ui.components.LetterOptionButton
import com.manalejandro.alzgame.ui.components.WordOptionButton
import com.manalejandro.alzgame.ui.components.StimulusDisplay
import com.manalejandro.alzgame.viewmodel.GameViewModel

@Composable
fun GamePlayScreen(
    gameType: GameType,
    level: Int,
    memoryType: MemoryType,
    gameViewModel: GameViewModel,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val state by gameViewModel.gameState.collectAsState()

    LaunchedEffect(gameType, level, memoryType) {
        gameViewModel.startGame(gameType, level, memoryType)
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onBack) {
                Text("< Back", style = MaterialTheme.typography.bodyLarge)
            }
            Text(
                text = "Level $level",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            TextButton(onClick = onHome) {
                Text("Home", style = MaterialTheme.typography.bodyLarge)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "${state.score} pts",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Question ${state.totalQuestions + 1}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        when (state.phase) {
            com.manalejandro.alzgame.data.models.GamePhase.SHOWING_STIMULUS -> {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Remember this!",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        if (gameType == GameType.COLOR) {
                            StimulusDisplay(
                                text = "●",
                                backgroundColor = state.stimulusColor,
                                textColor = state.stimulusTextColor
                            )
                        } else {
                            StimulusDisplay(
                                text = state.currentStimulus,
                                backgroundColor = state.stimulusColor
                            )
                        }
                    }
                }
            }

            com.manalejandro.alzgame.data.models.GamePhase.WAITING -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Wait...",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "Try to remember what you saw",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    CountdownTimer(
                        seconds = state.timeRemaining,
                        totalSeconds = state.delaySeconds
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Time remaining",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${state.timeRemaining} seconds",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            com.manalejandro.alzgame.data.models.GamePhase.RECALL -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "What did you see?",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = getPromptText(gameType),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    when (gameType) {
                        GameType.COLOR -> {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                state.options.chunked(2).forEach { row ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        row.forEach { option ->
                                            val colorPair = parseColorOption(option)
                                            ColorOptionButton(
                                                colorValue = colorPair.first,
                                                label = colorPair.second,
                                                onClick = {
                                                    gameViewModel.submitAnswer(option.split("|").last())
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        GameType.LETTER -> {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                state.options.forEach { letter ->
                                    LetterOptionButton(
                                        letter = letter,
                                        onClick = { gameViewModel.submitAnswer(letter) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        GameType.WORD -> {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                state.options.forEach { word ->
                                    WordOptionButton(
                                        word = word,
                                        onClick = { gameViewModel.submitAnswer(word) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            com.manalejandro.alzgame.data.models.GamePhase.RESULT -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val isCorrect = state.lastAnswerCorrect ?: false
                    val resultColor = if (isCorrect) Color(0xFF388E3C) else Color(0xFFD32F2F)
                    val resultText = if (isCorrect) "Correct!" else "Incorrect"
                    val resultTextEs = if (isCorrect) "Correcto!" else "Incorrecto"

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = resultColor.copy(alpha = 0.1f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isCorrect) "✓" else "✗",
                                fontSize = 72.sp,
                                fontWeight = FontWeight.Bold,
                                color = resultColor
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = resultText,
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = resultColor
                            )

                            Text(
                                text = resultTextEs,
                                style = MaterialTheme.typography.titleMedium,
                                color = resultColor.copy(alpha = 0.7f)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "The answer was: ${state.correctAnswer}",
                                style = MaterialTheme.typography.bodyLarge
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            if (state.totalQuestions >= 10) {
                                Button(
                                    onClick = onHome,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text(
                                        "Return Home",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Button(
                                    onClick = {
                                        gameViewModel.startGame(gameType, level, memoryType)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary
                                    )
                                ) {
                                    Text(
                                        "Play Again",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            } else {
                                Button(
                                    onClick = { gameViewModel.nextQuestion() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text(
                                        "Next Question",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun getPromptText(gameType: GameType): String {
    return when (gameType) {
        GameType.COLOR -> "Which color did you see?"
        GameType.LETTER -> "Which letter did you see?"
        GameType.WORD -> "Which word did you see?"
    }
}

private fun parseColorOption(option: String): Pair<Color, String> {
    val parts = option.split("|")
    val colorHex = parts.getOrElse(0) { "#FF0000" }
    val name = parts.getOrElse(1) { "Unknown" }
    return Color(android.graphics.Color.parseColor(colorHex)) to name
}

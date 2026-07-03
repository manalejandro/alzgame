package com.manalejandro.alzgame.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.manalejandro.alzgame.data.GameRepository
import com.manalejandro.alzgame.data.models.GamePhase
import com.manalejandro.alzgame.data.models.GameResult
import com.manalejandro.alzgame.data.models.GameState
import com.manalejandro.alzgame.data.models.GameType
import com.manalejandro.alzgame.data.models.MemoryType
import com.manalejandro.alzgame.util.Constants
import com.manalejandro.alzgame.util.SoundManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application.applicationContext)
    private val soundManager = SoundManager()

    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private var currentStimulusValue = ""
    private var currentCorrectAnswer = ""
    private var currentOptions = listOf<String>()
    private var timerJob: Job? = null

    fun startGame(gameType: GameType, level: Int, memoryType: MemoryType) {
        timerJob?.cancel()

        val delay = Constants.getLevelDelay(level)

        _gameState.value = GameState(
            gameType = gameType,
            level = level,
            delaySeconds = delay,
            timeRemaining = delay
        )

        soundManager.playGameStart()
        startNewRound()
    }

    fun nextQuestion() {
        startNewRound()
    }

    fun submitAnswer(answer: String) {
        timerJob?.cancel()

        val isCorrect = answer.equals(currentCorrectAnswer, ignoreCase = true)

        if (isCorrect) {
            soundManager.playCorrect()
        } else {
            soundManager.playIncorrect()
        }

        val result = GameResult(
            id = UUID.randomUUID().toString(),
            gameType = _gameState.value.gameType,
            memoryType = determineMemoryType(),
            level = _gameState.value.level,
            stimulusValue = currentStimulusValue,
            correctAnswer = currentCorrectAnswer,
            userAnswer = answer,
            isCorrect = isCorrect,
            delaySeconds = _gameState.value.delaySeconds
        )

        repository.saveGameResult(result)

        val currentState = _gameState.value
        val newCorrect = if (isCorrect) currentState.correctQuestions + 1 else currentState.correctQuestions
        val newTotal = currentState.totalQuestions + 1
        val newScore = if (isCorrect) currentState.score + 10 else currentState.score

        _gameState.value = currentState.copy(
            phase = GamePhase.RESULT,
            lastAnswerCorrect = isCorrect,
            score = newScore,
            totalQuestions = newTotal,
            correctQuestions = newCorrect,
            correctAnswer = currentCorrectAnswer
        )
    }

    private fun startNewRound() {
        val currentState = _gameState.value

        if (currentState.totalQuestions >= Constants.QUESTIONS_PER_SESSION) {
            _gameState.value = currentState.copy(isGameOver = true)
            return
        }

        val stimulus = generateStimulus(currentState.gameType)
        currentStimulusValue = stimulus.value
        currentCorrectAnswer = stimulus.answer
        currentOptions = stimulus.options
        val color = stimulus.color
        val textColor = stimulus.textColor

        _gameState.value = currentState.copy(
            phase = GamePhase.SHOWING_STIMULUS,
            currentStimulus = currentStimulusValue,
            options = currentOptions,
            correctAnswer = currentCorrectAnswer,
            stimulusColor = color,
            stimulusTextColor = textColor,
            timeRemaining = currentState.delaySeconds
        )

        soundManager.playStimulusShown()

        viewModelScope.launch {
            delay(Constants.STIMULUS_SHOW_TIME * 1000)

            _gameState.value = _gameState.value.copy(
                phase = GamePhase.WAITING,
                timeRemaining = _gameState.value.delaySeconds
            )

            startCountdown()
        }
    }

    private fun startCountdown() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            val delaySeconds = _gameState.value.delaySeconds
            for (i in delaySeconds downTo 1) {
                _gameState.value = _gameState.value.copy(timeRemaining = i)
                if (i <= 3) {
                    soundManager.playCountdownWarning()
                }
                delay(1000)
            }
            _gameState.value = _gameState.value.copy(
                phase = GamePhase.RECALL,
                timeRemaining = 0
            )
            soundManager.playRecallAttention()
        }
    }

    private fun generateStimulus(gameType: GameType): GameStimulus {
        return when (gameType) {
            GameType.COLOR -> generateColorStimulus()
            GameType.LETTER -> generateLetterStimulus()
            GameType.WORD -> generateWordStimulus()
        }
    }

    private fun generateColorStimulus(): GameStimulus {
        val allColors = Constants.COLORS
        val selected = allColors.random()
        val colorHex = selected.first
        val colorName = selected.second

        val otherColors = allColors.filter { it.second != colorName }.shuffled().take(3)
        val options = (otherColors + selected).shuffled()
        val optionsStr = options.map { "${it.first}|${it.second}" }

        return GameStimulus(
            value = "●",
            answer = colorName,
            options = optionsStr,
            color = android.graphics.Color.parseColor(colorHex).toLong() and 0xFFFFFFFFL or 0xFF000000L,
            textColor = if (colorName == "White") 0xFF000000L else 0xFFFFFFFFL
        )
    }

    private fun generateLetterStimulus(): GameStimulus {
        val allLetters = Constants.LETTERS
        val selected = allLetters.random()

        val otherLetters = allLetters.filter { it != selected }.shuffled().take(3)
        val options = (otherLetters + selected).shuffled()

        return GameStimulus(
            value = selected,
            answer = selected,
            options = options,
            color = 0xFF1565C0
        )
    }

    private fun generateWordStimulus(): GameStimulus {
        val allWords = Constants.WORDS
        val selected = allWords.random()

        val otherWords = allWords.filter { it != selected }.shuffled().take(3)
        val options = (otherWords + selected).shuffled()

        return GameStimulus(
            value = selected,
            answer = selected,
            options = options,
            color = 0xFF2E7D32
        )
    }

    private fun determineMemoryType(): MemoryType {
        return MemoryType.SHORT_TERM
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        soundManager.release()
    }

    private data class GameStimulus(
        val value: String,
        val answer: String,
        val options: List<String>,
        val color: Long = 0xFF1565C0,
        val textColor: Long = 0xFFFFFFFF
    )
}

package com.manalejandro.alzgame.data.models

enum class GameType(val displayName: String) {
    COLOR("Color"),
    LETTER("Letter"),
    WORD("Word")
}

enum class MemoryType {
    SHORT_TERM,
    LONG_TERM
}

data class GameResult(
    val id: String = java.util.UUID.randomUUID().toString(),
    val gameType: GameType,
    val memoryType: MemoryType,
    val level: Int,
    val stimulusValue: String,
    val correctAnswer: String,
    val userAnswer: String,
    val isCorrect: Boolean,
    val delaySeconds: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val sessionDate: String = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
)

data class DailyReport(
    val date: String,
    val totalGames: Int,
    val correctGames: Int,
    val avgScore: Double,
    val byGameType: Map<GameType, GameTypeStats>,
    val recommendations: List<String> = emptyList()
)

data class GameTypeStats(
    val total: Int,
    val correct: Int
) {
    val score: Double get() = if (total == 0) 0.0 else correct.toDouble() / total * 100.0
}

data class Recommendation(
    val id: String = java.util.UUID.randomUUID().toString(),
    val message: String,
    val category: RecommendationCategory,
    val dateGenerated: String,
    val isRead: Boolean = false
)

enum class RecommendationCategory {
    SHORT_TERM_IMPROVEMENT,
    LONG_TERM_PRACTICE,
    CONSISTENCY,
    GENERAL
}

data class GameState(
    val phase: GamePhase = GamePhase.SHOWING_STIMULUS,
    val currentStimulus: String = "",
    val options: List<String> = emptyList(),
    val correctAnswer: String = "",
    val delaySeconds: Int = 5,
    val timeRemaining: Int = 5,
    val score: Int = 0,
    val totalQuestions: Int = 0,
    val correctQuestions: Int = 0,
    val lastAnswerCorrect: Boolean? = null,
    val gameType: GameType = GameType.COLOR,
    val level: Int = 1,
    val isGameOver: Boolean = false,
    val stimulusColor: Long = 0xFF2196F3,
    val stimulusTextColor: Long = 0xFFFFFFFF
)

enum class GamePhase {
    SHOWING_STIMULUS,
    WAITING,
    RECALL,
    RESULT
}

data class StimulusItem(
    val value: String,
    val color: Long = 0xFF2196F3,
    val textColor: Long = 0xFFFFFFFF
)

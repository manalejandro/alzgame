package com.manalejandro.alzgame.util

object Constants {
    const val LEVEL_1_DELAY = 5
    const val LEVEL_2_DELAY = 10
    const val LEVEL_3_DELAY = 15
    const val STIMULUS_SHOW_TIME = 3L
    const val QUESTIONS_PER_SESSION = 10
    const val TOTAL_OPTIONS = 4

    val COLORS = listOf(
        "#FF0000" to "Red",
        "#0000FF" to "Blue",
        "#00AA00" to "Green",
        "#FFFF00" to "Yellow",
        "#FF8800" to "Orange",
        "#AA00FF" to "Purple",
        "#FF1493" to "Pink",
        "#000000" to "Black",
        "#FFFFFF" to "White",
        "#808080" to "Gray",
        "#A52A2A" to "Brown",
        "#00CED1" to "Cyan"
    )

    val LETTERS = ('A'..'Z').map { it.toString() }

    val WORDS = listOf(
        "CASA", "SOL", "LUNA", "AGUA", "FUEGO",
        "ARBOL", "FLOR", "PAZ", "AMOR", "VIDA",
        "CIELO", "MAR", "TIERRA", "SOL", "LUZ",
        "HOME", "SUN", "MOON", "WATER", "FIRE",
        "TREE", "FLOWER", "PEACE", "LOVE", "LIFE",
        "SKY", "SEA", "EARTH", "LIGHT", "STAR"
    )

    fun getLevelDelay(level: Int): Int {
        return when (level) {
            1 -> LEVEL_1_DELAY
            2 -> LEVEL_2_DELAY
            3 -> LEVEL_3_DELAY
            else -> LEVEL_1_DELAY
        }
    }

    val GAME_COLORS = listOf(
        0xFFE53935.toLong(),
        0xFF1E88E5.toLong(),
        0xFF43A047.toLong(),
        0xFFFDD835.toLong(),
        0xFFFB8C00.toLong(),
        0xFF8E24AA.toLong(),
        0xFFEC407A.toLong(),
        0xFF212121.toLong(),
        0xFFFFFFFF.toLong(),
        0xFF757575.toLong(),
        0xFF6D4C41.toLong(),
        0xFF00ACC1.toLong()
    )
}

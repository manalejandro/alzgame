package com.manalejandro.alzgame.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.manalejandro.alzgame.R
import com.manalejandro.alzgame.data.models.*
import java.text.SimpleDateFormat
import java.util.*

class GameRepository(private val context: Context) {

    private val gson = Gson()
    private val prefs = context.getSharedPreferences("alzgame_prefs", Context.MODE_PRIVATE)
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun saveGameResult(result: GameResult) {
        val results = getGameResults().toMutableList()
        results.add(result)
        val json = gson.toJson(results)
        prefs.edit().putString(KEY_GAME_RESULTS, json).apply()
    }

    fun getGameResults(): List<GameResult> {
        val json = prefs.getString(KEY_GAME_RESULTS, null) ?: return emptyList()
        val type = object : TypeToken<List<GameResult>>() {}.type
        return try {
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getGameResultsByDate(date: String): List<GameResult> {
        return getGameResults().filter { it.sessionDate == date }
    }

    fun getGameResultsForDateRange(startDate: String, endDate: String): List<GameResult> {
        return getGameResults().filter { it.sessionDate in startDate..endDate }
    }

    fun getDailyReport(date: String): DailyReport {
        val results = getGameResultsByDate(date)
        return generateReport(results, date)
    }

    fun getWeeklyReport(): List<DailyReport> {
        val calendar = Calendar.getInstance()
        val endDate = dateFormat.format(calendar.time)
        calendar.add(Calendar.DAY_OF_YEAR, -6)
        val startDate = dateFormat.format(calendar.time)

        val reports = mutableListOf<DailyReport>()
        val tempCal = Calendar.getInstance()
        tempCal.time = dateFormat.parse(startDate)!!
        for (i in 0..6) {
            val date = dateFormat.format(tempCal.time)
            reports.add(getDailyReport(date))
            tempCal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return reports
    }

    fun getMonthlyReport(): List<DailyReport> {
        val calendar = Calendar.getInstance()
        val endDate = dateFormat.format(calendar.time)
        calendar.add(Calendar.DAY_OF_YEAR, -29)
        val startDate = dateFormat.format(calendar.time)

        val reports = mutableListOf<DailyReport>()
        val tempCal = Calendar.getInstance()
        tempCal.time = dateFormat.parse(startDate)!!
        for (i in 0..29) {
            val date = dateFormat.format(tempCal.time)
            reports.add(getDailyReport(date))
            tempCal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return reports
    }

    private fun generateReport(results: List<GameResult>, date: String): DailyReport {
        val totalGames = results.size
        val correctGames = results.count { it.isCorrect }
        val avgScore = if (totalGames == 0) 0.0 else correctGames.toDouble() / totalGames * 100.0

        val byGameType = mutableMapOf<GameType, GameTypeStats>()
        for (type in GameType.entries) {
            val typeResults = results.filter { it.gameType == type }
            if (typeResults.isNotEmpty()) {
                byGameType[type] = GameTypeStats(
                    total = typeResults.size,
                    correct = typeResults.count { it.isCorrect }
                )
            }
        }

        val recommendations = generateRecommendations(avgScore, byGameType)

        return DailyReport(
            date = date,
            totalGames = totalGames,
            correctGames = correctGames,
            avgScore = avgScore,
            byGameType = byGameType,
            recommendations = recommendations
        )
    }

    private fun generateRecommendations(avgScore: Double, byGameType: Map<GameType, GameTypeStats>): List<String> {
        val recommendations = mutableListOf<String>()

        recommendations.add(
            when {
                avgScore < 40.0 -> context.getString(R.string.rec_practice_more)
                avgScore < 70.0 -> context.getString(R.string.rec_good_progress)
                else -> context.getString(R.string.rec_excellent)
            }
        )

        for ((type, stats) in byGameType) {
            if (stats.score < 50.0) {
                val typeName = context.getString(
                    when (type) {
                        GameType.COLOR -> R.string.game_colors
                        GameType.LETTER -> R.string.game_letters
                        GameType.WORD -> R.string.game_words
                    }
                ).lowercase(Locale.getDefault())
                recommendations.add(
                    context.getString(R.string.rec_focus_type, typeName, String.format(Locale.US, "%.0f", stats.score))
                )
            }
        }

        if (byGameType.isEmpty()) {
            recommendations.add(context.getString(R.string.rec_play_types))
        }

        return recommendations
    }

    fun getRecommendations(): List<Recommendation> {
        val json = prefs.getString(KEY_RECOMMENDATIONS, null) ?: return emptyList()
        val type = object : TypeToken<List<Recommendation>>() {}.type
        return try {
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveRecommendations(recommendations: List<Recommendation>) {
        val json = gson.toJson(recommendations)
        prefs.edit().putString(KEY_RECOMMENDATIONS, json).apply()
    }

    fun markRecommendationRead(id: String) {
        val recs = getRecommendations().toMutableList()
        val index = recs.indexOfFirst { it.id == id }
        if (index >= 0) {
            recs[index] = recs[index].copy(isRead = true)
            saveRecommendations(recs)
        }
    }

    fun getOverallStats(): Triple<Int, Int, Double> {
        val results = getGameResults()
        val total = results.size
        val correct = results.count { it.isCorrect }
        val avg = if (total == 0) 0.0 else correct.toDouble() / total * 100.0
        return Triple(total, correct, avg)
    }

    companion object {
        private const val KEY_GAME_RESULTS = "game_results"
        private const val KEY_RECOMMENDATIONS = "recommendations"
    }
}

package com.manalejandro.alzgame.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.manalejandro.alzgame.data.models.GameType
import com.manalejandro.alzgame.viewmodel.ReportViewModel

@Composable
fun ReportsScreen(
    reportViewModel: ReportViewModel,
    onBack: () -> Unit
) {
    val dailyReport by reportViewModel.dailyReport.collectAsState()
    val weeklyReports by reportViewModel.weeklyReports.collectAsState()
    val monthlyReports by reportViewModel.monthlyReports.collectAsState()
    var selectedTab by remember { mutableStateOf("daily") }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(20.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("< Back", style = MaterialTheme.typography.bodyLarge)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Reports",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Reportes",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TabButton(
                text = "Daily",
                textEs = "Diario",
                isSelected = selectedTab == "daily",
                onClick = { selectedTab = "daily" },
                modifier = Modifier.weight(1f)
            )
            TabButton(
                text = "Weekly",
                textEs = "Semanal",
                isSelected = selectedTab == "weekly",
                onClick = { selectedTab = "weekly" },
                modifier = Modifier.weight(1f)
            )
            TabButton(
                text = "Monthly",
                textEs = "Mensual",
                isSelected = selectedTab == "monthly",
                onClick = { selectedTab = "monthly" },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        when (selectedTab) {
            "daily" -> DailyReportView(dailyReport)
            "weekly" -> ReportsListView(weeklyReports, "Week")
            "monthly" -> ReportsListView(monthlyReports, "Month")
        }
    }
}

@Composable
private fun TabButton(
    text: String,
    textEs: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
            Text(
                text = textEs,
                style = MaterialTheme.typography.labelMedium,
                fontSize = MaterialTheme.typography.labelMedium.fontSize
            )
        }
    }
}

@Composable
private fun DailyReportView(report: com.manalejandro.alzgame.data.models.DailyReport?) {
    if (report == null || report.totalGames == 0) {
        EmptyStateView("No games played today", "No hay juegos hoy")
        return
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "Today's Progress",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Progreso de Hoy",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(
                    value = "${report.totalGames}",
                    label = "Games",
                    labelEs = "Juegos",
                    color = MaterialTheme.colorScheme.primary
                )
                StatItem(
                    value = "${report.correctGames}",
                    label = "Correct",
                    labelEs = "Correctos",
                    color = MaterialTheme.colorScheme.secondary
                )
                StatItem(
                    value = "${String.format(java.util.Locale.US, "%.0f", report.avgScore)}%",
                    label = "Score",
                    labelEs = "Puntaje",
                    color = MaterialTheme.colorScheme.tertiary
                )
            }

            if (report.byGameType.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "By Game Type",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))

                report.byGameType.forEach { (type, stats) ->
                    GameTypeStatRow(type, stats.total, stats.correct, stats.score)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            if (report.recommendations.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Recommendations",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                report.recommendations.forEach { rec ->
                    Text(
                        text = "• $rec",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}

@Composable
private fun ReportsListView(reports: List<com.manalejandro.alzgame.data.models.DailyReport>, period: String) {
    if (reports.isEmpty() || reports.all { it.totalGames == 0 }) {
        EmptyStateView(
            "No data for this $period",
            "Sin datos para este $period"
        )
        return
    }

    val validReports = reports.filter { it.totalGames > 0 }
    val avgScore = if (validReports.isEmpty()) 0.0
    else validReports.map { it.avgScore }.average()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "Average Score: ${String.format(java.util.Locale.US, "%.0f", avgScore)}%",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Active days: ${validReports.size} / ${reports.size}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(20.dp))

            validReports.takeLast(7).reversed().forEach { report ->
                DayStatRow(report)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun StatItem(
    value: String,
    label: String,
    labelEs: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge
        )
        Text(
            text = labelEs,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )
    }
}

@Composable
private fun GameTypeStatRow(type: GameType, total: Int, correct: Int, score: Double) {
    val color = when (type) {
        GameType.COLOR -> Color(0xFFE53935)
        GameType.LETTER -> Color(0xFF1E88E5)
        GameType.WORD -> Color(0xFF43A047)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .background(
                    color = color.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(12.dp)
        ) {
            Text(
                text = type.displayName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = color
            )
        }

        Text(
            text = "$correct/$total",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Text(
            text = "${String.format(java.util.Locale.US, "%.0f", score)}%",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (score >= 70) Color(0xFF388E3C)
            else if (score >= 40) Color(0xFFFFA000)
            else Color(0xFFD32F2F)
        )
    }
}

@Composable
private fun DayStatRow(report: com.manalejandro.alzgame.data.models.DailyReport) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = report.date,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "${report.correctGames}/${report.totalGames} correct",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        Text(
            text = "${String.format(java.util.Locale.US, "%.0f", report.avgScore)}%",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = if (report.avgScore >= 70) Color(0xFF388E3C)
            else if (report.avgScore >= 40) Color(0xFFFFA000)
            else Color(0xFFD32F2F)
        )
    }
}

@Composable
private fun EmptyStateView(message: String, messageEs: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = messageEs,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
        }
    }
}

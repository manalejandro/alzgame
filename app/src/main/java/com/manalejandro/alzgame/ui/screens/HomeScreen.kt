package com.manalejandro.alzgame.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.manalejandro.alzgame.R

@Composable
fun HomeScreen(
    onStartShortTerm: () -> Unit,
    onStartLongTerm: () -> Unit,
    onViewReports: () -> Unit,
    onViewRecommendations: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.home_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(40.dp))

        MenuCard(
            title = stringResource(R.string.home_short_term),
            description = stringResource(R.string.home_short_term_desc),
            backgroundColor = Color(0xFF1565C0),
            onClick = onStartShortTerm
        )

        Spacer(modifier = Modifier.height(16.dp))

        MenuCard(
            title = stringResource(R.string.home_long_term),
            description = stringResource(R.string.home_long_term_desc),
            backgroundColor = Color(0xFF2E7D32),
            onClick = onStartLongTerm
        )

        Spacer(modifier = Modifier.height(16.dp))

        MenuCard(
            title = stringResource(R.string.home_reports),
            description = stringResource(R.string.home_reports_desc),
            backgroundColor = Color(0xFFE65100),
            onClick = onViewReports
        )

        Spacer(modifier = Modifier.height(16.dp))

        MenuCard(
            title = stringResource(R.string.home_recommendations),
            description = stringResource(R.string.home_recommendations_desc),
            backgroundColor = Color(0xFF6A1B9A),
            onClick = onViewRecommendations
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun MenuCard(
    title: String,
    description: String,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

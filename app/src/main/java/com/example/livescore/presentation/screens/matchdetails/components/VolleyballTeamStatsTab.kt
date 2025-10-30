package com.example.livescore.presentation.screens.matchdetails.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberImagePainter
import com.example.livescore.domain.models.VolleyballTeamStatsModel

/**
 * Вкладка Team Stats для отображения статистики команды
 *
 * Показывает детальную статистику команды в текущем сезоне лиги
 */
@Composable
fun VolleyballTeamStatsTab(
    teamStats: VolleyballTeamStatsModel?,
    isLoading: Boolean,
    error: String
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when {
            isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            error.isNotBlank() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Error loading team stats",
                        style = MaterialTheme.typography.h6,
                        color = MaterialTheme.colors.error
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = error,
                        style = MaterialTheme.typography.body2,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
            teamStats == null -> {
                Text(
                    text = "No team statistics available",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.body1,
                    color = Color.Gray
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Заголовок с информацией о команде
                    item {
                        TeamStatsHeader(teamStats)
                    }

                    // Секция "Games"
                    item {
                        StatsSectionTitle("Games")
                    }
                    item {
                        StatsCard {
                            StatsRow("Played", teamStats.gamesPlayed.total.toString())
                            Divider()
                            StatsRowDetailed(
                                "Wins",
                                teamStats.wins.total.toString(),
                                "Home: ${teamStats.wins.home} | Away: ${teamStats.wins.away}",
                                Color(0xFF4CAF50)
                    )
                            Divider()
                            StatsRowDetailed(
                                "Losses",
                                teamStats.losses.total.toString(),
                                "Home: ${teamStats.losses.home} | Away: ${teamStats.losses.away}",
                                Color(0xFFF44336)
                            )
                            Divider()
                            StatsRow(
                                "Win Rate",
                                String.format("%.1f%%", teamStats.winPercentage)
                            )
                        }
                    }

                    // Секция "Points"
                    item {
                        StatsSectionTitle("Points")
                    }
                    item {
                        StatsCard {
                            StatsRowDetailed(
                                "Scored",
                                teamStats.pointsFor.total.toString(),
                                "Home: ${teamStats.pointsFor.home} | Away: ${teamStats.pointsFor.away}",
                                Color(0xFF2196F3)
                            )
                            Divider()
                            StatsRowDetailed(
                                "Conceded",
                                teamStats.pointsAgainst.total.toString(),
                                "Home: ${teamStats.pointsAgainst.home} | Away: ${teamStats.pointsAgainst.away}",
                                Color(0xFFFF9800)
                            )
                            Divider()
                            StatsRow(
                                "Difference",
                                if (teamStats.pointsDifference > 0) "+${teamStats.pointsDifference}" else teamStats.pointsDifference.toString(),
                                if (teamStats.pointsDifference > 0) Color(0xFF4CAF50) else Color(0xFFF44336)
                            )
                        }
                    }

                    // Секция "Sets"
                    item {
                        StatsSectionTitle("Sets")
                    }
                    item {
                        StatsCard {
                            StatsRowDetailed(
                                "Won",
                                teamStats.setsFor.total.toString(),
                                "Home: ${teamStats.setsFor.home} | Away: ${teamStats.setsFor.away}",
                                Color(0xFF4CAF50)
                            )
                            Divider()
                            StatsRowDetailed(
                                "Lost",
                                teamStats.setsAgainst.total.toString(),
                                "Home: ${teamStats.setsAgainst.home} | Away: ${teamStats.setsAgainst.away}",
                                Color(0xFFF44336)
                            )
                            Divider()
                            StatsRow(
                                "Difference",
                                if (teamStats.setsDifference > 0) "+${teamStats.setsDifference}" else teamStats.setsDifference.toString(),
                                if (teamStats.setsDifference > 0) Color(0xFF4CAF50) else Color(0xFFF44336)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Заголовок с информацией о команде
 */
@Composable
fun TeamStatsHeader(teamStats: VolleyballTeamStatsModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = 4.dp,
        shape = RoundedCornerShape(12.dp),
        backgroundColor = Color(0xFF6200EE)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (teamStats.teamLogo != null) {
                val logo: Painter = rememberImagePainter(data = teamStats.teamLogo)
                Image(
                    painter = logo,
                    contentDescription = "Team logo",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(16.dp))
            }
            Column {
                Text(
                    text = teamStats.teamName,
                    style = MaterialTheme.typography.h5,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${teamStats.leagueName} - ${teamStats.season}",
                    style = MaterialTheme.typography.body2,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

/**
 * Заголовок секции статистики
 */
@Composable
fun StatsSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.h6,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF6200EE)
    )
}

/**
 * Карточка для группировки статистики
 */
@Composable
fun StatsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = 2.dp,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

/**
 * Простая строка статистики
 */
@Composable
fun StatsRow(
    label: String,
    value: String,
    valueColor: Color = Color.Black
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.body1,
            color = Color.Gray
        )
        Text(
            text = value,
            style = MaterialTheme.typography.body1,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}

/**
 * Детальная строка статистики с дополнительной информацией
 */
@Composable
fun StatsRowDetailed(
    label: String,
    value: String,
    details: String,
    valueColor: Color = Color.Black
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.body1,
                color = Color.Gray
            )
            Text(
                text = value,
                style = MaterialTheme.typography.body1,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = details,
            style = MaterialTheme.typography.caption,
            color = Color.Gray
        )
    }
}

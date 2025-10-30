package com.example.livescore.presentation.screens.matchdetails.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.livescore.domain.models.DataModel

/**
 * Вкладка H2H (Head-to-Head) для отображения истории встреч
 *
 * Показывает список предыдущих матчей между двумя командами
 */
@Composable
fun VolleyballH2HTab(
    matches: List<DataModel>?,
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
                        text = "Error loading H2H data",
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
            matches.isNullOrEmpty() -> {
                Text(
                    text = "No previous matches found",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.body1,
                    color = Color.Gray
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Previous Matches (${matches.size})",
                            style = MaterialTheme.typography.h6,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    items(matches) { match ->
                        H2HMatchItem(match = match)
                    }
                }
            }
        }
    }
}

/**
 * Компонент для отображения одного матча в списке H2H
 */
@Composable
fun H2HMatchItem(match: DataModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = 2.dp,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Дата матча
            Text(
                text = match.match_start ?: "Unknown date",
                style = MaterialTheme.typography.caption,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Домашняя команда
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val homeLogo: Painter = rememberImagePainter(data = match.home_team?.logo)
                    Image(
                        painter = homeLogo,
                        contentDescription = "Home team logo",
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = match.home_team?.name ?: "Unknown",
                        style = MaterialTheme.typography.body2,
                        maxLines = 2
                    )
                }

                // Счет
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    if (match.stats?.ft_score?.isNotBlank() == true) {
                        Text(
                            text = match.stats.ft_score,
                            style = MaterialTheme.typography.h6,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = match.status ?: "",
                            style = MaterialTheme.typography.caption,
                            color = Color.Gray
                        )
                    } else {
                        Text(
                            text = "vs",
                            style = MaterialTheme.typography.body2,
                            color = Color.Gray
                        )
                    }
                }

                // Гостевая команда
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = match.away_team?.name ?: "Unknown",
                        style = MaterialTheme.typography.body2,
                        maxLines = 2,
                        textAlign = TextAlign.End
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val awayLogo: Painter = rememberImagePainter(data = match.away_team?.logo)
                    Image(
                        painter = awayLogo,
                        contentDescription = "Away team logo",
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}

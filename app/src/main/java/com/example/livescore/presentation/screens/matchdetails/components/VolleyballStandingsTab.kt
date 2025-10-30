package com.example.livescore.presentation.screens.matchdetails.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.example.livescore.domain.models.VolleyballStandingModel
import com.example.livescore.domain.models.VolleyballStandingsGroup

/**
 * Вкладка Standings для отображения турнирной таблицы
 *
 * Показывает позиции команд в лиге с детальной статистикой
 */
@Composable
fun VolleyballStandingsTab(
    standingsGroups: List<VolleyballStandingsGroup>?,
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
                        text = "Error loading standings",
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
            standingsGroups.isNullOrEmpty() -> {
                Text(
                    text = "No standings data available",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.body1,
                    color = Color.Gray
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    standingsGroups.forEachIndexed { groupIndex, group ->
                        // Заголовок группы (если групп несколько)
                        if (standingsGroups.size > 1) {
                            item {
                                Text(
                                    text = "Group ${groupIndex + 1}",
                                    style = MaterialTheme.typography.h6,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }

                        // Заголовок таблицы
                        item {
                            StandingsTableHeader()
                        }

                        // Строки таблицы
                        itemsIndexed(group.standings) { index, standing ->
                            StandingsTableRow(
                                standing = standing,
                                isEven = index % 2 == 0
                            )
                        }

                        // Отступ между группами
                        if (groupIndex < standingsGroups.size - 1) {
                            item {
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Заголовок таблицы standings
 */
@Composable
fun StandingsTableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF6200EE))
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "#",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.width(30.dp),
            textAlign = TextAlign.Center
        )
        Text(
            text = "Team",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "P",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.width(35.dp),
            textAlign = TextAlign.Center
        )
        Text(
            text = "W",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.width(35.dp),
            textAlign = TextAlign.Center
        )
        Text(
            text = "L",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.width(35.dp),
            textAlign = TextAlign.Center
        )
        Text(
            text = "PTS",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.width(45.dp),
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Строка таблицы standings
 */
@Composable
fun StandingsTableRow(
    standing: VolleyballStandingModel,
    isEven: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isEven) Color(0xFFF5F5F5) else Color.White)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Позиция
        Text(
            text = standing.position.toString(),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(30.dp),
            textAlign = TextAlign.Center
        )

        // Логотип и название команды
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (standing.teamLogo != null) {
                val logo: Painter = rememberImagePainter(data = standing.teamLogo)
                Image(
                    painter = logo,
                    contentDescription = "Team logo",
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = standing.teamName,
                fontSize = 13.sp,
                maxLines = 1
            )
        }

        // Played
        Text(
            text = standing.gamesPlayed.toString(),
            fontSize = 13.sp,
            modifier = Modifier.width(35.dp),
            textAlign = TextAlign.Center
        )

        // Wins
        Text(
            text = standing.wins.toString(),
            fontSize = 13.sp,
            color = Color(0xFF4CAF50),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(35.dp),
            textAlign = TextAlign.Center
        )

        // Losses
        Text(
            text = standing.losses.toString(),
            fontSize = 13.sp,
            color = Color(0xFFF44336),
            modifier = Modifier.width(35.dp),
            textAlign = TextAlign.Center
        )

        // Points difference
        Text(
            text = if (standing.pointsDifference > 0) "+${standing.pointsDifference}" else standing.pointsDifference.toString(),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = when {
                standing.pointsDifference > 0 -> Color(0xFF4CAF50)
                standing.pointsDifference < 0 -> Color(0xFFF44336)
                else -> Color.Gray
            },
            modifier = Modifier.width(45.dp),
            textAlign = TextAlign.Center
        )
    }
}

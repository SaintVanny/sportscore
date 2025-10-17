package com.example.livescore.presentation.screens.favourites.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.livescore.R
import com.example.livescore.domain.models.DataModel

/**
 * Компонент для отображения матча в секции Events
 * Упрощенная карточка с командами, счетом и статусом
 *
 * @param match - данные матча
 */
@Composable
fun MatchEventItem(match: DataModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(8.dp),
        elevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Статус матча
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.status ?: "Unknown",
                    fontSize = 12.sp,
                    color = getStatusColor(match.status_code),
                    fontWeight = FontWeight.Bold
                )

                // Минута матча (для live матчей)
                if (match.status_code == 2 && match.minute != null) {
                    Text(
                        text = "${match.minute}'",
                        fontSize = 12.sp,
                        color = colorResource(id = R.color.purple),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Домашняя команда
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.home_team?.name ?: "Home Team",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = match.stats?.home_score?.toString() ?: "-",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Гостевая команда
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.away_team?.name ?: "Away Team",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = match.stats?.away_score?.toString() ?: "-",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Вспомогательная функция для определения цвета статуса
 */
@Composable
private fun getStatusColor(statusCode: Int?): Color {
    return when (statusCode) {
        1 -> Color.Gray // Not started
        2 -> colorResource(id = R.color.purple) // In play (live)
        3 -> Color.DarkGray // Finished
        else -> Color.Gray
    }
}

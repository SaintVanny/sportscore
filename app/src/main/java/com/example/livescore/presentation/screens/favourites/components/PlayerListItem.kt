package com.example.livescore.presentation.screens.favourites.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.livescore.data.local.entity.FavouritePlayersEntity

/**
 * Компонент для отображения избранного игрока в списке
 *
 * @param player - данные игрока из БД
 */
@Composable
fun PlayerListItem(player: FavouritePlayersEntity) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Имя игрока
                Text(
                    text = player.playerName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )

                // Название команды (если есть)
                if (!player.teamName.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = player.teamName,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }

            // Иконка избранного
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Favourite",
                tint = Color(0xFFFFD700), // Золотой цвет
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Divider(color = Color.LightGray, thickness = 1.dp)
    }
}

package com.example.livescore.presentation.screens.matchdetails.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.livescore.ui.theme.SpAtkColor

/**
 * Индикатор владения мячом для двух команд
 * Отображает процентное соотношение владения мячом в виде горизонтальной полосы
 *
 * @param homePossession Процент владения домашней команды (0-100)
 * @param awayPossession Процент владения гостевой команды (0-100)
 */
@Composable
fun BallPossessionBar(
    homePossession: Int,
    awayPossession: Int
) {
    val totalPossession = homePossession + awayPossession
    val homePercentage = if (totalPossession > 0) {
        (homePossession.toFloat() / totalPossession)
    } else {
        0.5f
    }

    var animationPlayed by remember { mutableStateOf(false) }
    val animatedHomePercentage by animateFloatAsState(
        targetValue = if (animationPlayed) homePercentage else 0.5f,
        animationSpec = tween(durationMillis = 1000)
    )

    LaunchedEffect(key1 = true) {
        animationPlayed = true
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = "Ball Possession",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 8.dp)
        )

        // Процентные значения над полосой
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$homePossession%",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SpAtkColor
            )
            Text(
                text = "$awayPossession%",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFF9800)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Полоса владения
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .background(Color.LightGray, RoundedCornerShape(12.dp))
        ) {
            // Домашняя команда (левая часть)
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedHomePercentage)
                    .background(
                        SpAtkColor,
                        RoundedCornerShape(
                            topStart = 12.dp,
                            bottomStart = 12.dp,
                            topEnd = if (animatedHomePercentage >= 1f) 12.dp else 0.dp,
                            bottomEnd = if (animatedHomePercentage >= 1f) 12.dp else 0.dp
                        )
                    )
            )

            // Гостевая команда (правая часть)
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth()
                    .background(
                        Color(0xFFFF9800),
                        RoundedCornerShape(
                            topStart = if (animatedHomePercentage <= 0f) 12.dp else 0.dp,
                            bottomStart = if (animatedHomePercentage <= 0f) 12.dp else 0.dp,
                            topEnd = 12.dp,
                            bottomEnd = 12.dp
                        )
                    )
            )
        }
    }
}

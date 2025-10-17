package com.example.livescore.presentation.screens.matchdetails.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.livescore.R

/**
 * Виджет таймера матча с отображением текущей минуты и статуса
 *
 * @param minute Текущая минута матча (null для незапланированных матчей)
 * @param status Статус матча из API
 * @param statusCode Код статуса (для определения live-матчей)
 */
@Composable
fun MatchTimerWidget(
    minute: Int?,
    status: String?,
    statusCode: Int?
) {
    val displayStatus = getDisplayStatus(status, statusCode)
    val isLive = isMatchLive(statusCode)

    Box(
        modifier = Modifier
            .border(
                width = 1.dp,
                color = if (isLive) Color.Red else colorResource(id = R.color.pink),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLive && minute != null) {
                // Пульсирующая точка для live-матчей
                LiveIndicator()
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${minute}'",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            } else {
                Text(
                    text = displayStatus,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Пульсирующий индикатор для live-матчей
 */
@Composable
private fun LiveIndicator() {
    val infiniteTransition = rememberInfiniteTransition()
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = Modifier
            .size(8.dp)
            .background(
                color = Color.Red.copy(alpha = alpha),
                shape = RoundedCornerShape(50)
            )
    )
}

/**
 * Преобразует статус API в читаемый формат
 */
private fun getDisplayStatus(status: String?, statusCode: Int?): String {
    return when {
        statusCode == 3 -> "FT" // Finished
        statusCode == 2 || statusCode == 1 -> "LIVE" // Inprogress or Not started but live
        status?.contains("Half", ignoreCase = true) == true -> "HT"
        status?.contains("Postponed", ignoreCase = true) == true -> "PP"
        status?.contains("Cancelled", ignoreCase = true) == true -> "CANC"
        status?.contains("Abandoned", ignoreCase = true) == true -> "ABD"
        else -> status?.uppercase() ?: "FT"
    }
}

/**
 * Определяет, идет ли матч в данный момент
 */
private fun isMatchLive(statusCode: Int?): Boolean {
    // status_code: 0 = not started, 1 = inprogress (first half), 2 = inprogress (second half), 3 = finished
    return statusCode == 1 || statusCode == 2
}

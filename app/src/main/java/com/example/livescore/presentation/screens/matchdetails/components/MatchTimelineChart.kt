package com.example.livescore.presentation.screens.matchdetails.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.livescore.data.remote.dto.matchdetails.MatchEvent

/**
 * График активности матча с временными метками событий
 * Отображает голы, карточки, замены на временной шкале (0-90+ минут)
 *
 * @param events Список событий матча
 * @param homeTeamId ID домашней команды (для различения событий)
 * @param awayTeamId ID гостевой команды
 */
@Composable
fun MatchTimelineChart(
    events: List<MatchEvent>,
    homeTeamId: Int,
    awayTeamId: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        shape = RoundedCornerShape(8.dp),
        elevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .background(Color.White)
                .padding(12.dp)
        ) {
            Text(
                text = "Match Timeline",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Временная шкала с прокруткой
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .horizontalScroll(rememberScrollState())
            ) {
                TimelineCanvas(
                    events = events,
                    homeTeamId = homeTeamId,
                    awayTeamId = awayTeamId
                )
            }

            // Легенда
            TimelineLegend()
        }
    }
}

/**
 * Canvas для отрисовки временной шкалы
 */
@Composable
private fun TimelineCanvas(
    events: List<MatchEvent>,
    homeTeamId: Int,
    awayTeamId: Int
) {
    val maxMinute = events.maxOfOrNull { it.minute + it.extra_minute } ?: 90
    val totalMinutes = maxOf(90, maxMinute)
    val widthPerMinute = 8.dp
    val totalWidth = totalMinutes * widthPerMinute.value

    Canvas(
        modifier = Modifier
            .width((totalWidth + 50).dp)
            .height(120.dp)
    ) {
        val centerY = size.height / 2
        val startX = 25f
        val endX = size.width - 25f
        val timelineLength = endX - startX

        // Рисуем основную линию времени
        drawTimeline(startX, endX, centerY)

        // Рисуем метки минут
        drawTimeMarkers(startX, endX, centerY, totalMinutes)

        // Рисуем события
        events.forEach { event ->
            val eventMinute = event.minute + event.extra_minute
            val x = startX + (eventMinute.toFloat() / totalMinutes) * timelineLength
            val isHomeTeam = event.team_id == homeTeamId

            drawEventMarker(event, x, centerY, isHomeTeam)
        }
    }
}

/**
 * Рисует основную линию времени
 */
private fun DrawScope.drawTimeline(startX: Float, endX: Float, y: Float) {
    drawLine(
        color = Color.LightGray,
        start = Offset(startX, y),
        end = Offset(endX, y),
        strokeWidth = 3f
    )
}

/**
 * Рисует временные метки (0', 45', 90')
 */
private fun DrawScope.drawTimeMarkers(
    startX: Float,
    endX: Float,
    centerY: Float,
    totalMinutes: Int
) {
    val markers = listOf(0, 45, 90).filter { it <= totalMinutes }
    val timelineLength = endX - startX

    markers.forEach { minute ->
        val x = startX + (minute.toFloat() / totalMinutes) * timelineLength
        drawLine(
            color = Color.Gray,
            start = Offset(x, centerY - 10),
            end = Offset(x, centerY + 10),
            strokeWidth = 2f
        )
    }
}

/**
 * Рисует маркер события на временной шкале
 */
private fun DrawScope.drawEventMarker(
    event: MatchEvent,
    x: Float,
    centerY: Float,
    isHomeTeam: Boolean
) {
    val y = if (isHomeTeam) centerY - 30 else centerY + 30
    val color = getEventColor(event)
    val radius = getEventRadius(event)

    // Основной маркер
    drawCircle(
        color = color,
        radius = radius,
        center = Offset(x, y)
    )

    // Линия к временной шкале
    drawLine(
        color = color.copy(alpha = 0.5f),
        start = Offset(x, y),
        end = Offset(x, centerY),
        strokeWidth = 1.5f
    )
}

/**
 * Определяет цвет события по типу
 */
private fun getEventColor(event: MatchEvent): Color {
    return when {
        event.type == "goal" && event.own_goal -> Color(0xFFFF6B6B) // Автогол - светло-красный
        event.type == "goal" || event.penalty -> Color(0xFF4CAF50) // Гол/пенальти - зеленый
        event.type == "yellowcard" -> Color(0xFFFFC107) // Желтая карточка
        event.type == "redcard" -> Color(0xFFD32F2F) // Красная карточка
        event.type == "substitution" -> Color(0xFF2196F3) // Замена - синий
        else -> Color.Gray
    }
}

/**
 * Определяет размер маркера по важности события
 */
private fun getEventRadius(event: MatchEvent): Float {
    return when {
        event.type == "goal" || event.penalty -> 10f // Голы крупнее
        event.type == "redcard" -> 9f
        event.type == "yellowcard" -> 7f
        event.type == "substitution" -> 6f
        else -> 5f
    }
}

/**
 * Легенда для графика
 */
@Composable
private fun TimelineLegend() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        LegendItem(color = Color(0xFF4CAF50), label = "Goal")
        LegendItem(color = Color(0xFFFFC107), label = "Yellow")
        LegendItem(color = Color(0xFFD32F2F), label = "Red")
        LegendItem(color = Color(0xFF2196F3), label = "Sub")
    }
}

/**
 * Элемент легенды
 */
@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, shape = RoundedCornerShape(50))
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color.Gray
        )
    }
}

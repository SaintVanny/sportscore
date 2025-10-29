package com.example.livescore.presentation.screens.matchdetails.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.livescore.data.remote.dto.apibaseball.BaseballScoresDto
import com.example.livescore.data.remote.dto.apibaseball.BaseballTeamsDto
import com.example.livescore.data.remote.dto.apibaseball.StatusDto
import com.example.livescore.data.remote.dto.apibaseball.mapToInningStats

/**
 * Таблица с детализированным счётом по иннингам для Baseball матча
 *
 * Отображает классическую baseball score table:
 * - Заголовок с номерами иннингов (1, 2, 3, ..., 9+)
 * - Строка для домашней команды (логотип, название, счёт по иннингам, итого)
 * - Строка для гостевой команды
 *
 * Поддерживает:
 * - Автоматическую прокрутку для extra innings (10+)
 * - Подсветку текущего иннинга для live-матчей
 * - Отображение пустых ячеек для несыгранных иннингов
 *
 * @param scores Счёт по иннингам для обеих команд (может быть null для upcoming матчей)
 * @param teams Информация о командах (названия, логотипы)
 * @param status Статус матча (для определения текущего иннинга и подсветки)
 */
@Composable
fun BaseballInningsTable(
    scores: BaseballScoresDto?,
    teams: BaseballTeamsDto,
    status: StatusDto,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(8.dp),
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Индикатор статуса игры
            BaseballStatusIndicator(
                status = status,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )

            // Таблица иннингов
            if (scores == null) {
                // Upcoming матч - показываем заглушку
                Text(
                    text = "Счёт появится после начала матча",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                )
            } else {
                // Определяем максимальное количество иннингов (9 или больше для extra innings)
                val homeInnings = mapToInningStats(scores.home?.innings)
                val awayInnings = mapToInningStats(scores.away?.innings)
                val maxInnings = maxOf(
                    homeInnings.maxOfOrNull { it.inning } ?: 9,
                    awayInnings.maxOfOrNull { it.inning } ?: 9,
                    9 // Минимум 9 иннингов
                )

                // Определяем текущий иннинг для подсветки (только для live)
                val currentInning = if (status.short.startsWith("IN", ignoreCase = true)) {
                    status.short.substring(2).toIntOrNull()
                } else null

                // Горизонтальный скролл для длинных игр (10+ иннингов)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    Column {
                        // Заголовок таблицы
                        InningsTableHeader(maxInnings = maxInnings)

                        Spacer(modifier = Modifier.height(4.dp))

                        // Строка домашней команды
                        InningsTableRow(
                            teamName = teams.home.name,
                            teamLogo = teams.home.logo,
                            innings = homeInnings,
                            totalScore = scores.home?.total ?: 0,
                            maxInnings = maxInnings,
                            currentInning = currentInning,
                            isHome = true
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Строка гостевой команды
                        InningsTableRow(
                            teamName = teams.away.name,
                            teamLogo = teams.away.logo,
                            innings = awayInnings,
                            totalScore = scores.away?.total ?: 0,
                            maxInnings = maxInnings,
                            currentInning = currentInning,
                            isHome = false
                        )
                    }
                }
            }
        }
    }
}

/**
 * Заголовок таблицы иннингов
 *
 * Отображает:
 * - "Team" (колонка для команд)
 * - Номера иннингов (1, 2, 3, ..., 9+)
 * - "R" (Runs - итоговый счёт)
 *
 * @param maxInnings Максимальное количество иннингов для отображения
 */
@Composable
private fun InningsTableHeader(maxInnings: Int) {
    Row(
        modifier = Modifier
            .height(32.dp)
            .background(Color(0xFF424242))
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Колонка "Team"
        Box(
            modifier = Modifier
                .width(120.dp)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "Team",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        // Колонки иннингов
        (1..maxInnings).forEach { inning ->
            BaseballInningCell(
                text = inning.toString(),
                isHeader = true,
                isCurrentInning = false,
                isEmpty = false
            )
        }

        // Колонка "R" (Runs - общий счёт)
        BaseballInningCell(
            text = "R",
            isHeader = true,
            isCurrentInning = false,
            isEmpty = false,
            modifier = Modifier.width(40.dp)
        )
    }
}

/**
 * Строка таблицы для одной команды
 *
 * Отображает:
 * - Логотип и название команды
 * - Счёт по каждому иннингу
 * - Итоговый счёт
 *
 * @param teamName Название команды
 * @param teamLogo URL логотипа команды
 * @param innings Список статистики по иннингам
 * @param totalScore Итоговый счёт команды
 * @param maxInnings Максимальное количество иннингов
 * @param currentInning Номер текущего иннинга (для подсветки, null если не live)
 * @param isHome Является ли команда домашней (для альтернативной раскраски)
 */
@Composable
private fun InningsTableRow(
    teamName: String,
    teamLogo: String?,
    innings: List<com.example.livescore.data.remote.dto.apibaseball.BaseballInningStatDto>,
    totalScore: Int,
    maxInnings: Int,
    currentInning: Int?,
    isHome: Boolean
) {
    val backgroundColor = if (isHome) Color(0xFFF5F5F5) else Color.White

    Row(
        modifier = Modifier
            .height(48.dp)
            .background(backgroundColor)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Колонка команды (логотип + название)
        Row(
            modifier = Modifier
                .width(120.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Логотип команды
            AsyncImage(
                model = teamLogo ?: "",
                contentDescription = teamName,
                modifier = Modifier
                    .size(24.dp)
                    .padding(end = 6.dp)
            )

            // Название команды (сокращённое)
            Text(
                text = teamName.take(10),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }

        // Колонки иннингов
        (1..maxInnings).forEach { inningNumber ->
            val inningData = innings.firstOrNull { it.inning == inningNumber }
            val score = inningData?.score

            BaseballInningCell(
                text = when (score) {
                    null -> "-"  // Иннинг не сыгран
                    else -> score.toString()
                },
                isHeader = false,
                isCurrentInning = currentInning == inningNumber,
                isEmpty = score == null
            )
        }

        // Колонка итогового счёта
        BaseballInningCell(
            text = totalScore.toString(),
            isHeader = false,
            isCurrentInning = false,
            isEmpty = false,
            modifier = Modifier.width(40.dp),
            isTotal = true
        )
    }
}

/**
 * Ячейка таблицы иннингов
 *
 * Универсальный компонент для отображения:
 * - Заголовков (номера иннингов, "R")
 * - Счёта команды в конкретном иннинге
 * - Итогового счёта
 *
 * Поддерживает различные визуальные состояния:
 * - Обычная ячейка (белый фон, чёрный текст)
 * - Текущий иннинг (зелёный фон) - только для live-матчей
 * - Пустая ячейка (серый текст "-") - иннинг не сыгран
 * - Итоговый счёт (жирный шрифт)
 *
 * @param text Текст для отображения (номер иннинга, счёт или "-")
 * @param isHeader Является ли ячейка заголовком
 * @param isCurrentInning Является ли этот иннинг текущим (для подсветки)
 * @param isEmpty Пустая ли ячейка (иннинг не сыгран)
 * @param isTotal Является ли ячейка итоговым счётом
 * @param modifier Дополнительные модификаторы
 */
@Composable
fun BaseballInningCell(
    text: String,
    isHeader: Boolean,
    isCurrentInning: Boolean,
    isEmpty: Boolean,
    modifier: Modifier = Modifier,
    isTotal: Boolean = false
) {
    val backgroundColor = when {
        isHeader -> Color.Transparent  // Для заголовка фон устанавливается в родителе
        isCurrentInning -> Color(0xFF4CAF50).copy(alpha = 0.3f)  // Зелёный для текущего иннинга
        else -> Color.Transparent
    }

    val textColor = when {
        isHeader -> Color.White
        isEmpty -> Color.Gray
        else -> Color.Black
    }

    val fontWeight = when {
        isHeader || isTotal -> FontWeight.Bold
        else -> FontWeight.Normal
    }

    Box(
        modifier = modifier
            .width(36.dp)
            .fillMaxHeight()
            .background(backgroundColor)
            .border(
                width = 0.5.dp,
                color = Color.LightGray,
                shape = RoundedCornerShape(2.dp)
            )
            .padding(horizontal = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = if (isHeader) 11.sp else 13.sp,
            fontWeight = fontWeight,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Индикатор статуса Baseball матча
 *
 * Отображает текущий статус игры в читаемом формате:
 * - "Pre-game" - матч ещё не начался
 * - "In Progress - Inning 5" - идёт 5-й иннинг
 * - "Finished" - матч завершён
 * - "Postponed" / "Cancelled" - отложен/отменён
 *
 * Использует цветовое кодирование:
 * - Серый - upcoming
 * - Зелёный - live
 * - Синий - finished
 * - Красный - отменён/отложен
 *
 * @param status Статус из API-Baseball
 * @param modifier Дополнительные модификаторы
 */
@Composable
fun BaseballStatusIndicator(
    status: StatusDto,
    modifier: Modifier = Modifier
) {
    val (statusText, statusColor) = when (status.short.uppercase()) {
        "NS" -> "Pre-game" to Color(0xFF9E9E9E)  // Серый
        "FT" -> "Finished" to Color(0xFF2196F3)  // Синий
        "POST" -> "Postponed" to Color(0xFFF44336)  // Красный
        "CANC" -> "Cancelled" to Color(0xFFF44336)  // Красный
        "INTR" -> "Interrupted" to Color(0xFFFF9800)  // Оранжевый
        "ABD" -> "Abandoned" to Color(0xFFF44336)  // Красный
        else -> {
            // Live статусы (IN1-IN9)
            if (status.short.startsWith("IN", ignoreCase = true)) {
                val inningNumber = status.short.substring(2).toIntOrNull() ?: 0
                "In Progress - Inning $inningNumber" to Color(0xFF4CAF50)  // Зелёный
            } else {
                status.long to Color(0xFF9E9E9E)  // Fallback
            }
        }
    }

    Row(
        modifier = modifier
            .background(
                color = statusColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(6.dp)
            )
            .border(
                width = 1.dp,
                color = statusColor,
                shape = RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Индикатор (точка)
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(
                    color = statusColor,
                    shape = RoundedCornerShape(4.dp)
                )
        )

        Spacer(modifier = Modifier.width(8.dp))

        // Текст статуса
        Text(
            text = statusText,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = statusColor
        )
    }
}

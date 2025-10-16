package com.example.livescore.presentation

import androidx.compose.ui.graphics.Color
import com.example.livescore.domain.models.SportType

/**
 * Data класс для представления фильтра вида спорта в UI
 *
 * @property logo - drawable ресурс логотипа спорта
 * @property contentColor - цвет контента (текст, иконка)
 * @property backgroundColor - цветовой ресурс фона чипа
 * @property filterText - отображаемый текст фильтра
 * @property sportType - тип спорта для идентификации и маршрутизации
 */
data class FilterContent(
    val logo: Int,
    val contentColor: Color,
    val backgroundColor: Int,
    val filterText: String,
    val sportType: SportType
)

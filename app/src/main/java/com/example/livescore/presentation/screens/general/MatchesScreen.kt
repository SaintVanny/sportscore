package com.example.livescore.presentation.screens.general

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import coil.compose.rememberImagePainter
import coil.request.ImageRequest
import coil.size.Size
import com.example.livescore.R
import com.example.livescore.domain.models.SportType
import com.example.livescore.presentation.FilterContent
import com.example.livescore.presentation.Screen
import com.example.livescore.presentation.screens.general.components.LiveMatchItem
import com.example.livescore.presentation.screens.general.components.MatchesViewModel
import com.example.livescore.presentation.screens.general.components.TopBar
import com.example.livescore.presentation.screens.general.components.UpcomingMatchesItem
import com.example.livescore.util.Constants.FILTER_CONTENT_LIST
import com.example.livescore.util.gifLoader

@Composable
fun MatchesScreen(
    navController: NavController,
    matchesViewModel: MatchesViewModel = hiltViewModel()
) {
    val matchesState = matchesViewModel.state.value
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = colorResource(id = R.color.whiter))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            TopBar()
            Spacer(Modifier.height(4.dp))

            // Передаем выбранный спорт и callback для обработки кликов
            FilterOptionsComponent(
                selectedSport = matchesState.selectedSport,
                onSportSelected = { sportType ->
                    matchesViewModel.onSportSelected(sportType)
                }
            )

            Spacer(Modifier.height(6.dp))

            // Фильтруем матчи на Live и Upcoming для раздельного отображения
            // Для моковых данных: точное совпадение "live" и "upcoming"
            // Для реальных данных (Soccer): если нет точных совпадений, показываем все матчи
            val allMatches = matchesState.matches
            val liveMatches = allMatches.filter {
                it.status?.lowercase() == "live"
            }
            val upcomingMatches = allMatches.filter {
                it.status?.lowercase() == "upcoming"
            }

            // Fallback: если после фильтрации обе секции пустые, но есть данные,
            // показываем все матчи в обоих секциях (для совместимости с реальным API)
            val displayLiveMatches = if (liveMatches.isEmpty() && upcomingMatches.isEmpty() && allMatches.isNotEmpty()) {
                allMatches.take((allMatches.size + 1) / 2) // первая половина
            } else {
                liveMatches
            }
            val displayUpcomingMatches = if (liveMatches.isEmpty() && upcomingMatches.isEmpty() && allMatches.isNotEmpty()) {
                allMatches.drop((allMatches.size + 1) / 2) // вторая половина
            } else {
                upcomingMatches
            }

            Text(
                text = "Live Matches",
                style = MaterialTheme.typography.body1,
                color = Color.Black,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 20.dp)
            )
            LazyRow(modifier = Modifier.fillMaxWidth()) {
                items(displayLiveMatches) { matches ->
                    LiveMatchItem(
                        match = matches,
                        sportName = matchesState.selectedSport.displayName,
                        onItemClicked = {
                            // Передаём ID матча и тип спорта для правильного API запроса
                            navController.navigate(
                                Screen.MatchDetailsScreen.createRoute(
                                    matchId = matches.match_id.toString(),
                                    sportType = matchesState.selectedSport.name
                                )
                            )
                        }
                    )
                }
            }
            Text(
                text = "Upcoming Matches",
                style = MaterialTheme.typography.body1,
                color = Color.Black,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 20.dp)
            )

            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(displayUpcomingMatches) { matches ->
                    UpcomingMatchesItem(match = matches, onItemClicked = {
                        // Передаём ID матча и тип спорта для правильного API запроса
                        navController.navigate(
                            Screen.MatchDetailsScreen.createRoute(
                                matchId = matches.match_id.toString(),
                                sportType = matchesState.selectedSport.name
                            )
                        )
                    })
                }
            }
        }
        if (matchesState.error.isNotBlank()) {
            Text(
                text = matchesState.error,
                color = MaterialTheme.colors.error,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .align(Alignment.Center)
            )
        }
        if (matchesState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = colorResource(
                    id = R.color.purple
                )
            )
        }
    }
}

/**
 * Компонент фильтров видов спорта
 *
 * Отображает горизонтальный список чипов для переключения между видами спорта
 *
 * @param selectedSport - текущий выбранный вид спорта (для визуального выделения)
 * @param onSportSelected - callback для обработки выбора вида спорта
 */
@Composable
fun FilterOptionsComponent(
    selectedSport: SportType,
    onSportSelected: (SportType) -> Unit
) {
    val filterOptions = FILTER_CONTENT_LIST
    LazyRow(
        Modifier.padding(top = 15.dp, start = 15.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(filterOptions.size) {
            ChipComponent(
                filter = filterOptions[it],
                isSelected = filterOptions[it].sportType == selectedSport,
                onSelected = { onSportSelected(filterOptions[it].sportType) }
            )
        }
    }
}

/**
 * Компонент чипа для выбора вида спорта
 *
 * Отображает кликабельный чип с логотипом и названием вида спорта
 * Визуально выделяет выбранный чип через border и изменение цвета фона
 *
 * @param filter - данные фильтра (logo, colors, text, sportType)
 * @param isSelected - флаг, выбран ли этот вид спорта
 * @param onSelected - callback для обработки клика по чипу
 */
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ChipComponent(
    filter: FilterContent,
    isSelected: Boolean,
    onSelected: () -> Unit
) {
    val filterText = filter.filterText
    val logo = filter.logo

    Chip(
        onClick = onSelected,
        colors = ChipDefaults.chipColors(
            // Выбранный чип - белый текст, не выбранный - черный текст
            contentColor = if (isSelected) Color.White else Color.Black,
            // Выбранный чип - pink фон, не выбранный - white фон
            backgroundColor = if (isSelected) {
                colorResource(id = R.color.pink)
            } else {
                colorResource(id = R.color.white)
            }
        ),
        shape = RoundedCornerShape(60.dp),
        // Добавляем border для выбранного чипа
        border = if (isSelected) {
            BorderStroke(2.dp, colorResource(id = R.color.purple))
        } else null
    ) {
        Row(modifier = Modifier.height(40.dp)) {
            val image: Painter = rememberImagePainter(data = logo)

            Image(
                modifier = Modifier
                    .height(20.dp)
                    .width(20.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .align(Alignment.CenterVertically),
                painter = image,
                alignment = Alignment.Center,
                contentDescription = "",
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = filterText, modifier = Modifier.align(Alignment.CenterVertically))
        }
    }
}

@Composable
fun LoadingGif(
    context: Context,
    modifier: Modifier = Modifier
) {
    Image(
        painter = rememberAsyncImagePainter(
            ImageRequest.Builder(context).data(data = R.drawable.bouncel).apply(block = {
                size(Size.ORIGINAL)
            }).build(),
            imageLoader = context.gifLoader()
        ),
        contentDescription = null,
        modifier = modifier
            .fillMaxWidth()
            .height(90.dp)
    )
}

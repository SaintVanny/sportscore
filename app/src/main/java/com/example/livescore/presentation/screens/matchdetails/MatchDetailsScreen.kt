package com.example.livescore.presentation.screens.matchdetails

import com.example.livescore.domain.models.usesVolleyballTabs
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberImagePainter
import com.example.livescore.data.remote.dto.matchdetails.Lineup
import com.example.livescore.data.remote.dto.matchdetails.MatchEvent
import com.example.livescore.domain.models.FavouriteEntity
import com.example.livescore.domain.models.MatchDetailsModel
import com.example.livescore.domain.models.supportsLineups
import com.example.livescore.presentation.components.AddToFavouritesDialog
import com.example.livescore.presentation.screens.matchdetails.components.TabScreenOne
import com.example.livescore.presentation.screens.matchdetails.components.TabScreenThree
import com.example.livescore.presentation.screens.matchdetails.components.TabScreenTwo
import com.example.livescore.presentation.screens.matchdetails.components.MatchTimerWidget
import com.example.livescore.presentation.screens.matchdetails.components.MatchTimelineChart
import com.example.livescore.presentation.screens.matchdetails.components.VolleyballH2HTab
import com.example.livescore.presentation.screens.matchdetails.components.VolleyballStandingsTab
import com.example.livescore.presentation.screens.matchdetails.components.VolleyballTeamStatsTab
import com.google.accompanist.pager.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalPagerApi::class)
@Composable
fun MatchDetailsScreen(
    matchdetailsViewModel: MatchDetailsViewModel = hiltViewModel()
) {
    val matchesState = matchdetailsViewModel.state.value
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        matchesState.matchdetails?.let { match ->

            Box(
                modifier = Modifier
                    .height(240.dp)
                    .fillMaxWidth()

            ) {

                Column(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = com.example.livescore.R.drawable.me),
                        modifier = Modifier
                            .fillMaxSize(),
                        contentDescription = "",
                        contentScale = ContentScale.FillWidth

                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 40.dp)
                ) {
                    item {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceAround,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                            ) {
                                Text(
                                    text = when (matchesState.sportType) {
                                        com.example.livescore.domain.models.SportType.BASKETBALL -> "Basketball"
                                        com.example.livescore.domain.models.SportType.BASEBALL -> "Baseball"
                                        com.example.livescore.domain.models.SportType.HOCKEY -> "Hockey"
                                        com.example.livescore.domain.models.SportType.VOLLEYBALL -> "Volleyball"
                                        com.example.livescore.domain.models.SportType.SOCCER -> "Soccer"
                                        null -> "Sports"  // Fallback если тип не определен
                                    },
                                    fontSize = 22.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceAround,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 10.dp)
                            ) {
                                Text(
                                    text = "Week 10",
                                    fontSize = 18.sp,
                                    color = Color.LightGray,
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .fillMaxSize()
                                    .padding(start = 30.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .width(100.dp)
                                        .padding(start = 20.dp)
                                ) {

                                    Row {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        val image: Painter =
                                            rememberImagePainter(data = match.home_team?.logo)
                                        Image(
                                            modifier = Modifier
                                                .height(50.dp)
                                                .width(50.dp)
                                                .clip(RoundedCornerShape(8.dp)),
                                            painter = image,
                                            alignment = Alignment.Center,
                                            contentDescription = "",
                                            contentScale = ContentScale.Crop
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "${match.home_team?.name}",
                                        style = MaterialTheme.typography.body1,
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        modifier = Modifier.clickable {
                                            match.home_team?.let { homeTeam ->
                                                matchdetailsViewModel.onEntityNameClick(
                                                    FavouriteEntity.Team(
                                                        teamId = homeTeam.team_id,
                                                        teamName = homeTeam.name,
                                                        logo = homeTeam.logo
                                                    )
                                                )
                                            }
                                        }
                                    )
                                    Text(
                                        text = "     Home",
                                        style = MaterialTheme.typography.body1,
                                        color = Color.LightGray,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .width(100.dp)
                                        .align(alignment = Alignment.CenterVertically)
                                ) {
//                                    Row() {
//                                        val imaged: Painter =
//                                            rememberImagePainter(data = com.example.livescore.R.drawable.premier_logo)
//
//                                        Image(
//                                            modifier = Modifier
//                                                .height(100.dp)
//                                                .width(80.dp)
//                                                .clip(RoundedCornerShape(8.dp)),
//                                            painter = imaged,
//                                            alignment = Alignment.Center,
//                                            contentDescription = "",
//                                            contentScale = ContentScale.Crop
//                                        )
//                                    }

                                    Column() {

                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = " ${match.stats?.ft_score}",
                                                style = MaterialTheme.typography.h1,
                                                color = Color.White,
                                                fontSize = 52.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(top = 10.dp)
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.padding(
                                                32.dp,
                                                1.dp,
                                                1.dp,
                                                1.dp
                                            )
                                        ) {
                                            MatchTimerWidget(
                                                minute = match.minute,
                                                status = match.status,
                                                statusCode = match.status_code
                                            )
                                        }
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .width(100.dp)
                                        .padding(end = 12.dp)
                                ) {
                                    Row() {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        val imagetwo: Painter =
                                            rememberImagePainter(data = match.away_team?.logo)

                                        Image(
                                            modifier = Modifier
                                                .height(50.dp)
                                                .width(50.dp)
                                                .clip(RoundedCornerShape(8.dp)),
                                            painter = imagetwo,
                                            alignment = Alignment.Center,
                                            contentDescription = "",
                                            contentScale = ContentScale.Crop
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${match.away_team?.name}",
                                        style = MaterialTheme.typography.body1,
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        modifier = Modifier.clickable {
                                            match.away_team?.let { awayTeam ->
                                                matchdetailsViewModel.onEntityNameClick(
                                                    FavouriteEntity.Team(
                                                        teamId = awayTeam.team_id,
                                                        teamName = awayTeam.name,
                                                        logo = awayTeam.logo
                                                    )
                                                )
                                            }
                                        }
                                    )
                                    Text(
                                        text = "     Away",
                                        style = MaterialTheme.typography.body1,
                                        color = Color.LightGray,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // График активности матча
            if (match.match_events != null && match.match_events.isNotEmpty()) {
                MatchTimelineChart(
                    events = match.match_events,
                    homeTeamId = match.home_team?.team_id ?: 0,
                    awayTeamId = match.away_team?.team_id ?: 0
                )
            }

            // Табы с детальной информацией
            // Безопасная проверка всех необходимых данных
            val events = match.match_events ?: emptyList()
            val lineups = match.lineups ?: emptyList()
            val homeTeamId = match.home_team?.team_id ?: 0
            val awayTeamId = match.away_team?.team_id ?: 0

            TabScreen(
                match = events,
                one = homeTeamId,
                two = awayTeamId,
                lineup = lineups,
                masa = match,
                matchId = match.match_id.toString(),
                sportType = matchesState.sportType,
                onPlayerClick = { player ->
                    matchdetailsViewModel.onEntityNameClick(player)
                }
            )
        }

        if (matchesState.error.isNotBlank()) {
            Text(
                text = matchesState.error,
                color = MaterialTheme.colors.error,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }
        if (matchesState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(33.dp)
                    .padding(top = 100.dp)
            )
        }
    }

    // Диалог добавления в избранное
    if (matchdetailsViewModel.showFavouritesDialog.value) {
        matchdetailsViewModel.selectedEntity.value?.let { entity ->
            val entityName = when (entity) {
                is FavouriteEntity.Team -> entity.teamName
                is FavouriteEntity.Player -> entity.playerName
                is FavouriteEntity.Tournament -> entity.leagueName
            }

            AddToFavouritesDialog(
                entityName = entityName,
                onConfirm = {
                    matchdetailsViewModel.addToFavourites()
                },
                onDismiss = {
                    matchdetailsViewModel.dismissDialog()
                }
            )
        }
    }
}

@ExperimentalPagerApi
@Composable
fun TabScreen(
    match: List<MatchEvent>,
    one: Int,
    two: Int,
    lineup: List<Lineup>,
    masa: MatchDetailsModel,
    matchId: String,
    sportType: com.example.livescore.domain.models.SportType?,
    onPlayerClick: (FavouriteEntity.Player) -> Unit
) {
    // Динамически определяем количество вкладок в зависимости от типа спорта
    val pageCount = when {
        sportType?.usesVolleyballTabs == true -> 3  // H2H, Standings, Team Stats
        sportType?.supportsLineups == true -> 3     // Events, Lineup, Stats (только Soccer)
        else -> 2                                    // Events, Stats (Basketball, Hockey, Baseball)
    }
    val pagerState = rememberPagerState(pageCount = pageCount)

    Column(
        modifier = Modifier.background(Color.White)
    ) {
        Tabs(pagerState = pagerState, sportType = sportType)
        TabsContent(pagerState = pagerState, match, one, two, lineup, masa, matchId, sportType, onPlayerClick)
    }
}

@ExperimentalPagerApi
@Composable
fun Tabs(pagerState: PagerState, sportType: com.example.livescore.domain.models.SportType?) {

    // Условно создаём список вкладок в зависимости от типа спорта
    val list = when {
        sportType?.usesVolleyballTabs == true -> {
            listOf("H2H", "Standings", "Team Stats")
        }
        sportType?.supportsLineups == true -> {
            listOf("Events", "Lineup", "Stats")
        }
        else -> {
            listOf("Events", "Stats")
        }
    }

    val scope = rememberCoroutineScope()
    TabRow(
        selectedTabIndex = pagerState.currentPage,
        backgroundColor = colorResource(id = com.example.livescore.R.color.purple),
        contentColor = Color.White,
        divider = {
            TabRowDefaults.Divider(
                thickness = 3.dp,
                color = Color.White
            )
        },
        indicator = { tabPositions ->
            TabRowDefaults.Indicator(
                Modifier
                    .pagerTabIndicatorOffset(pagerState, tabPositions)
                    .width(20.dp),
                height = 3.dp,
                color = Color.Red
            )
        }
    ) {
        list.forEachIndexed { index, _ ->
            Tab(
                text = {
                    Text(
                        text = list[index],
                        color = if (pagerState.currentPage == index) Color.White else Color.LightGray
                    )
                },
                selected = pagerState.currentPage == index,
                onClick = {
                    scope.launch {
                        pagerState.animateScrollToPage(index)
                    }
                },

            )
        }
    }
}

@ExperimentalPagerApi
@Composable
fun TabsContent(
    pagerState: PagerState,
    match: List<MatchEvent>,
    one: Int,
    two: Int,
    lineup: List<Lineup>,
    masa: MatchDetailsModel,
    matchId: String,
    sportType: com.example.livescore.domain.models.SportType?,
    onPlayerClick: (FavouriteEntity.Player) -> Unit
) {

    HorizontalPager(state = pagerState) { page ->
        // Маппинг индексов в зависимости от типа спорта
        when {
            // Volleyball: H2H, Standings, Team Stats
            sportType?.usesVolleyballTabs == true -> {
                // Получаем ViewModel для доступа к volleyball данным
                val viewModel: MatchDetailsViewModel = hiltViewModel()
                val state = viewModel.state.value

                when (page) {
                    0 -> {
                        // H2H вкладка
                        VolleyballH2HTab(
                            matches = state.volleyballH2H,
                            isLoading = state.volleyballH2HLoading,
                            error = state.volleyballH2HError
                        )
                    }
                    1 -> {
                        // Standings вкладка
                        VolleyballStandingsTab(
                            standingsGroups = state.volleyballStandings,
                            isLoading = state.volleyballStandingsLoading,
                            error = state.volleyballStandingsError
                        )
                    }
                    2 -> {
                        // Team Stats вкладка
                        VolleyballTeamStatsTab(
                            teamStats = state.volleyballTeamStats,
                            isLoading = state.volleyballTeamStatsLoading,
                            error = state.volleyballTeamStatsError
                        )
                    }
                }
            }
            // Soccer: Events, Lineup, Stats
            sportType?.supportsLineups == true -> {
                when (page) {
                    0 -> TabScreenOne(
                        tabName = "This is a Match events Tab Layout",
                        match = match,
                        one = one,
                        two = two,
                        onPlayerClick = onPlayerClick
                    )
                    1 -> TabScreenTwo(
                        tabName = "This is a Lineup tab Layout",
                        lineup = lineup,
                        one = one,
                        two = two,
                        onPlayerClick = onPlayerClick
                    )
                    2 -> TabScreenThree(
                        tabName = "This is a stats tab Layout",
                        stata = masa,
                        sportType = sportType
                    )
                }
            }
            // Остальные виды спорта: Events, Stats
            else -> {
                when (page) {
                    0 -> TabScreenOne(
                        tabName = "This is a Match events Tab Layout",
                        match = match,
                        one = one,
                        two = two,
                        onPlayerClick = onPlayerClick
                    )
                    1 -> TabScreenThree(
                        tabName = "This is a stats tab Layout",
                        stata = masa,
                        sportType = sportType
                    )
                }
            }
        }
    }
}

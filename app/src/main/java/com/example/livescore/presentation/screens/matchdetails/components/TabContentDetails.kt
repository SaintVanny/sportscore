package com.example.livescore.presentation.screens.matchdetails.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.End
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import com.example.livescore.R
import com.example.livescore.data.remote.dto.matchdetails.Lineup
import com.example.livescore.data.remote.dto.matchdetails.MatchEvent
import com.example.livescore.domain.models.FavouriteEntity
import com.example.livescore.domain.models.MatchDetailsModel
import com.example.livescore.ui.theme.SpAtkColor
import com.example.livescore.data.remote.dto.apibaseball.BaseballScoresDto
import com.example.livescore.data.remote.dto.apibaseball.BaseballTeamsDto
import com.example.livescore.data.remote.dto.apibaseball.BaseballTeamDto
import com.example.livescore.data.remote.dto.apibaseball.BaseballTeamScoreDto
import com.example.livescore.data.remote.dto.apibaseball.StatusDto

@Composable
fun TabScreenOne(
    tabName: String,
    match: List<MatchEvent>,
    one: Int,
    two: Int,
    onPlayerClick: (FavouriteEntity.Player) -> Unit = {}
) {
    Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
    ) {
        Card(
                modifier = Modifier
                        .padding(6.dp)
                        .fillMaxSize(),
                shape = RoundedCornerShape(6.dp),
                elevation = 3.dp,
        ) {
            // Проверяем, есть ли события
            if (match.isEmpty()) {
                // Показываем сообщение о недоступности событий
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Нет событий",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "События появятся после начала матча",
                        fontSize = 14.sp,
                        color = Color.LightGray,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                        modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .fillMaxSize()

                ) {
                    items(items = match) { item ->

                    if (item.team_id == one) {

                        Column(modifier = Modifier.fillMaxSize()) {
                            Column(modifier = Modifier.align(Alignment.Start)) {
                                // Голы (Soccer/Hockey/Basketball)
                                if (item.type == "goal") {
                                    Row(modifier = Modifier.padding(start = 16.dp, top = 8.dp)) {
                                        Text(
                                                text = item.minute.toString(),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.CenterVertically),
                                                fontSize = 15.sp
                                        )

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Image(
                                                painter = painterResource(id = R.drawable.reggae),
                                                modifier = Modifier
                                                        .height(38.dp)
                                                        .width(38.dp)
                                                        .padding(10.dp)
                                                        .align(Alignment.CenterVertically),
                                                contentDescription = "",

                                                )

                                        Spacer(modifier = Modifier.width(4.dp))

                                        Column(modifier = Modifier.align(Alignment.CenterVertically)) {
                                            val goalType = when {
                                                item.own_goal -> " (OG)"
                                                item.penalty -> " (PEN)"
                                                else -> ""
                                            }
                                            Text(
                                                    text = item.player_name + goalType + " (${item.result})",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = if (item.own_goal) Color.Red else Color.Black,
                                                    modifier = Modifier.clickable {
                                                        onPlayerClick(
                                                            FavouriteEntity.Player(
                                                                playerId = item.player_id,
                                                                playerName = item.player_name,
                                                                teamName = null
                                                            )
                                                        )
                                                    }
                                            )
                                            if (item.related_player_name != null && !item.penalty) {
                                                Text(
                                                        text = "Assist by " + item.related_player_name,
                                                        color = Color.Gray,
                                                        fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }

                                // Раны (Baseball)
                                if (item.type == "run") {
                                    Row(modifier = Modifier.padding(start = 16.dp, top = 8.dp)) {
                                        // Отображаем номер иннинга вместо минуты
                                        Text(
                                                text = "Inn ${item.minute}",
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.CenterVertically),
                                                fontSize = 15.sp
                                        )

                                        Spacer(modifier = Modifier.width(10.dp))

                                        // Иконка бейсбольного мяча
                                        Image(
                                                painter = painterResource(id = R.drawable.reggae),
                                                modifier = Modifier
                                                        .height(38.dp)
                                                        .width(38.dp)
                                                        .padding(10.dp)
                                                        .align(Alignment.CenterVertically),
                                                contentDescription = "",
                                                colorFilter = ColorFilter.tint(Color(0xFF2196F3))  // Синий цвет для Baseball
                                        )

                                        Spacer(modifier = Modifier.width(4.dp))

                                        Column(modifier = Modifier.align(Alignment.CenterVertically)) {
                                            Text(
                                                    text = item.player_name,  // Название команды
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = Color.Black
                                            )
                                            Text(
                                                    text = item.result,  // "Run scored" или "2 runs scored"
                                                    color = Color.Gray,
                                                    fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                                if (item.type == "substitution") {
                                    Row(modifier = Modifier.padding(start = 16.dp, top = 8.dp)) {
                                        Text(
                                                text = item.minute.toString(),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.CenterVertically),
                                                fontSize = 15.sp
                                        )

                                        Spacer(modifier = Modifier.width(18.dp))

                                        Column {
                                            Card(
                                                    shape = RoundedCornerShape(100.dp),
                                                    modifier = Modifier.padding(top = 4.dp)
                                            ) {
                                                Column {
                                                    Row(
                                                            modifier = Modifier
                                                                    .size(14.dp)
                                                                    .background(Color.Green)
                                                    ) {
                                                        Image(
                                                                imageVector = Icons.Default.ArrowForward,
                                                                modifier = Modifier
                                                                        .fillMaxSize()
                                                                        .padding(2.dp)
                                                                        .align(Alignment.CenterVertically),
                                                                contentDescription = "",
                                                                colorFilter = ColorFilter.tint(Color.White)
                                                        )
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(1.dp))

                                            Card(
                                                    shape = RoundedCornerShape(100.dp),
                                                    modifier = Modifier
                                            ) {
                                                Column {
                                                    Row(
                                                            modifier = Modifier
                                                                    .size(14.dp)
                                                                    .background(Color.Red)
                                                    ) {
                                                        Image(
                                                                imageVector = Icons.Default.ArrowBack,
                                                                modifier = Modifier
                                                                        .fillMaxSize()
                                                                        .padding(2.dp)
                                                                        .align(Alignment.CenterVertically),
                                                                contentDescription = "",
                                                                colorFilter = ColorFilter.tint(Color.White)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(20.dp))

                                        Column {
                                            Text(
                                                    text = item.related_player_name,
                                                    fontSize = 14.sp,
                                                    color = Color.Green
                                            )
                                            Spacer(modifier = Modifier.height(1.dp))

                                            Text(
                                                    text = item.player_name,
                                                    fontSize = 14.sp,
                                                    color = Color.Red
                                            )
                                        }
                                    }
                                }

                                if (item.type == "yellowcard") {
                                    Row(
                                            modifier = Modifier.padding(
                                                    start = 16.dp,
                                                    top = 8.dp,
                                                    bottom = 8.dp
                                            )
                                    ) {
                                        Text(
                                                text = item.minute.toString(),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.CenterVertically),
                                                fontSize = 15.sp
                                        )

                                        Spacer(modifier = Modifier.width(18.dp))

                                        Card(
                                                modifier = Modifier
                                                        .align(Alignment.CenterVertically)
                                                        .height(16.dp)
                                                        .width(12.dp)
                                                        .background(
                                                                Color.Yellow
                                                        )
                                        ) {
                                            Box(
                                                    modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(Color.Yellow)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(20.dp))

                                        Text(
                                                text = item.player_name,
                                                fontSize = 14.sp,
                                                modifier = Modifier.align(CenterVertically)
                                        )
                                    }
                                }

                                if (item.type == "redcard") {
                                    Row(
                                            modifier = Modifier.padding(
                                                    start = 16.dp,
                                                    top = 8.dp,
                                                    bottom = 8.dp
                                            )
                                    ) {
                                        Text(
                                                text = item.minute.toString(),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.CenterVertically),
                                                fontSize = 15.sp
                                        )

                                        Spacer(modifier = Modifier.width(18.dp))

                                        Card(
                                                modifier = Modifier
                                                        .align(Alignment.CenterVertically)
                                                        .height(16.dp)
                                                        .width(12.dp)
                                                        .background(
                                                                Color.Red
                                                        )
                                        ) {
                                            Box(
                                                    modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(Color.Red)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(20.dp))

                                        Text(
                                                text = item.player_name,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Red,
                                                modifier = Modifier.align(CenterVertically)
                                        )
                                    }
                                }

                                if (item.type == "injury") {
                                    Row(
                                            modifier = Modifier.padding(
                                                    start = 16.dp,
                                                    top = 8.dp,
                                                    bottom = 8.dp
                                            )
                                    ) {
                                        Text(
                                                text = item.minute.toString(),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.CenterVertically),
                                                fontSize = 15.sp
                                        )

                                        Spacer(modifier = Modifier.width(18.dp))

                                        Image(
                                                imageVector = Icons.Default.Warning,
                                                modifier = Modifier
                                                        .size(22.dp)
                                                        .padding(2.dp)
                                                        .align(Alignment.CenterVertically),
                                                contentDescription = "",
                                                colorFilter = ColorFilter.tint(Color.Red)
                                        )

                                        Spacer(modifier = Modifier.width(20.dp))

                                        Text(
                                                text = item.player_name,
                                                fontSize = 14.sp,
                                                modifier = Modifier.align(CenterVertically)
                                        )
                                    }
                                }

                                if (item.type == "back from injury") {
                                    Row(
                                            modifier = Modifier.padding(
                                                    start = 16.dp,
                                                    top = 8.dp,
                                                    bottom = 8.dp
                                            )
                                    ) {
                                        Text(
                                                text = item.minute.toString(),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.CenterVertically),
                                                fontSize = 15.sp
                                        )

                                        Spacer(modifier = Modifier.width(18.dp))

                                        Image(
                                                imageVector = Icons.Default.Add,
                                                modifier = Modifier
                                                        .size(22.dp)
                                                        .padding(2.dp)
                                                        .align(Alignment.CenterVertically),
                                                contentDescription = "",
                                                colorFilter = ColorFilter.tint(Color.Green)
                                        )

                                        Spacer(modifier = Modifier.width(20.dp))

                                        Text(
                                                text = item.player_name,
                                                fontSize = 14.sp,
                                                modifier = Modifier.align(CenterVertically)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (item.team_id == two) {

                        Column(
                                modifier = Modifier
                                        .align(End)
                                        .fillMaxSize()
                        ) {
                            Column(modifier = Modifier.align(Alignment.End)) {
                                // Голы (Soccer/Hockey/Basketball)
                                if (item.type == "goal") {
                                    Row(modifier = Modifier.padding(end = 16.dp, top = 8.dp)) {

                                        Column(modifier = Modifier.align(Alignment.CenterVertically)) {
                                            val goalType = when {
                                                item.own_goal -> " (OG)"
                                                item.penalty -> " (PEN)"
                                                else -> ""
                                            }
                                            Text(
                                                    text = item.player_name + goalType + " (${item.result})",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = if (item.own_goal) Color.Red else Color.Black,
                                                    modifier = Modifier.clickable {
                                                        onPlayerClick(
                                                            FavouriteEntity.Player(
                                                                playerId = item.player_id,
                                                                playerName = item.player_name,
                                                                teamName = null
                                                            )
                                                        )
                                                    }
                                            )
                                            if (item.related_player_name != null && !item.penalty) {
                                                Text(
                                                        text = "Assist by " + item.related_player_name,
                                                        color = Color.Gray,
                                                        fontSize = 12.sp
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(4.dp))

                                        Image(
                                                painter = painterResource(id = R.drawable.reggae),
                                                modifier = Modifier
                                                        .height(38.dp)
                                                        .width(38.dp)
                                                        .padding(10.dp)
                                                        .align(Alignment.CenterVertically),
                                                contentDescription = "",

                                                )

                                        Spacer(modifier = Modifier.width(4.dp))

                                        Text(
                                                text = item.minute.toString(),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.CenterVertically),
                                                fontSize = 15.sp
                                        )
                                    }
                                }

                                // Раны (Baseball)
                                if (item.type == "run") {
                                    Row(modifier = Modifier.padding(end = 16.dp, top = 8.dp)) {

                                        Column(modifier = Modifier.align(Alignment.CenterVertically)) {
                                            Text(
                                                    text = item.player_name,  // Название команды
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = Color.Black
                                            )
                                            Text(
                                                    text = item.result,  // "Run scored" или "2 runs scored"
                                                    color = Color.Gray,
                                                    fontSize = 12.sp
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(4.dp))

                                        // Иконка бейсбольного мяча
                                        Image(
                                                painter = painterResource(id = R.drawable.reggae),
                                                modifier = Modifier
                                                        .height(38.dp)
                                                        .width(38.dp)
                                                        .padding(10.dp)
                                                        .align(Alignment.CenterVertically),
                                                contentDescription = "",
                                                colorFilter = ColorFilter.tint(Color(0xFF2196F3))  // Синий цвет для Baseball
                                        )

                                        Spacer(modifier = Modifier.width(10.dp))

                                        // Отображаем номер иннинга вместо минуты
                                        Text(
                                                text = "Inn ${item.minute}",
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.CenterVertically),
                                                fontSize = 15.sp
                                        )
                                    }
                                }

                                if (item.type == "substitution") {

                                    Row(modifier = Modifier.padding(end = 16.dp, top = 8.dp)) {

                                        Column {
                                            Text(
                                                    text = item.related_player_name,
                                                    fontSize = 14.sp,
                                                    color = Color.Green
                                            )
                                            Spacer(modifier = Modifier.height(1.dp))

                                            Text(
                                                    text = item.player_name,
                                                    fontSize = 14.sp,
                                                    color = Color.Red
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(20.dp))

                                        Column {
                                            Card(
                                                    shape = RoundedCornerShape(100.dp),
                                                    modifier = Modifier.padding(top = 4.dp)
                                            ) {
                                                Column {
                                                    Row(
                                                            modifier = Modifier
                                                                    .size(14.dp)
                                                                    .background(Color.Green)
                                                    ) {
                                                        Image(
                                                                imageVector = Icons.Default.ArrowBack,
                                                                modifier = Modifier
                                                                        .fillMaxSize()
                                                                        .padding(2.dp)
                                                                        .align(Alignment.CenterVertically),
                                                                contentDescription = "",
                                                                colorFilter = ColorFilter.tint(Color.White)
                                                        )
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(1.dp))

                                            Card(
                                                    shape = RoundedCornerShape(100.dp),
                                                    modifier = Modifier
                                            ) {
                                                Column {
                                                    Row(
                                                            modifier = Modifier
                                                                    .size(14.dp)
                                                                    .background(Color.Red)
                                                    ) {
                                                        Image(
                                                                imageVector = Icons.Default.ArrowForward,
                                                                modifier = Modifier
                                                                        .fillMaxSize()
                                                                        .padding(2.dp)
                                                                        .align(Alignment.CenterVertically),
                                                                contentDescription = "",
                                                                colorFilter = ColorFilter.tint(Color.White)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(18.dp))

                                        Text(
                                                text = item.minute.toString(),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.CenterVertically),
                                                fontSize = 15.sp
                                        )
                                    }
                                }
                                if (item.type == "yellowcard") {
                                    Row(
                                            modifier = Modifier.padding(
                                                    end = 16.dp,
                                                    top = 8.dp,
                                                    bottom = 8.dp
                                            )
                                    ) {
                                        Text(
                                                text = item.player_name,
                                                fontSize = 14.sp,
                                                modifier = Modifier.align(CenterVertically)
                                        )

                                        Spacer(modifier = Modifier.width(20.dp))

                                        Card(
                                                modifier = Modifier
                                                        .align(Alignment.CenterVertically)
                                                        .height(16.dp)
                                                        .width(12.dp)
                                                        .background(
                                                                Color.Yellow
                                                        )
                                        ) {
                                            Box(
                                                    modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(Color.Yellow)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(18.dp))

                                        Text(
                                                text = item.minute.toString(),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.CenterVertically),
                                                fontSize = 15.sp
                                        )
                                    }
                                }
                                if (item.type == "redcard") {
                                    Row(
                                            modifier = Modifier.padding(
                                                    end = 16.dp,
                                                    top = 8.dp,
                                                    bottom = 8.dp
                                            )
                                    ) {
                                        Text(
                                                text = item.player_name,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Red,
                                                modifier = Modifier.align(CenterVertically)
                                        )

                                        Spacer(modifier = Modifier.width(20.dp))

                                        Card(
                                                modifier = Modifier
                                                        .align(Alignment.CenterVertically)
                                                        .height(16.dp)
                                                        .width(12.dp)
                                                        .background(
                                                                Color.Red
                                                        )
                                        ) {
                                            Box(
                                                    modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(Color.Red)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(18.dp))

                                        Text(
                                                text = item.minute.toString(),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.CenterVertically),
                                                fontSize = 15.sp
                                        )
                                    }
                                }
                                if (item.type == "injury") {
                                    Row(
                                            modifier = Modifier.padding(
                                                    end = 16.dp,
                                                    top = 8.dp,
                                                    bottom = 8.dp
                                            )
                                    ) {

                                        Text(
                                                text = item.player_name,
                                                fontSize = 14.sp,
                                                modifier = Modifier.align(CenterVertically)
                                        )

                                        Spacer(modifier = Modifier.width(20.dp))

                                        Image(
                                                imageVector = Icons.Default.Warning,
                                                modifier = Modifier
                                                        .size(22.dp)
                                                        .padding(2.dp)
                                                        .align(Alignment.CenterVertically),
                                                contentDescription = "",
                                                colorFilter = ColorFilter.tint(Color.Red)
                                        )

                                        Spacer(modifier = Modifier.width(18.dp))

                                        Text(
                                                text = item.minute.toString(),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.CenterVertically),
                                                fontSize = 15.sp
                                        )
                                    }
                                }
                                if (item.type == "back from injury") {
                                    Row(
                                            modifier = Modifier.padding(
                                                    end = 16.dp,
                                                    top = 8.dp,
                                                    bottom = 8.dp
                                            )
                                    ) {

                                        Text(
                                                text = item.player_name,
                                                fontSize = 14.sp,
                                                modifier = Modifier.align(CenterVertically)
                                        )

                                        Spacer(modifier = Modifier.width(20.dp))

                                        Image(
                                                imageVector = Icons.Default.Add,
                                                modifier = Modifier
                                                        .size(22.dp)
                                                        .padding(2.dp)
                                                        .align(Alignment.CenterVertically),
                                                contentDescription = "",
                                                colorFilter = ColorFilter.tint(Color.Green)
                                        )

                                        Spacer(modifier = Modifier.width(18.dp))

                                        Text(
                                                text = item.minute.toString(),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.CenterVertically),
                                                fontSize = 15.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
fun TabScreenTwo(
    tabName: String,
    lineup: List<Lineup>,
    one: Int,
    two: Int,
    onPlayerClick: (FavouriteEntity.Player) -> Unit = {}
) {
    Card(
            modifier = Modifier
                    .padding(6.dp)
                    .fillMaxSize(),
            shape = RoundedCornerShape(6.dp),
            elevation = 3.dp,
    ) {
        // Проверяем, есть ли составы
        if (lineup.isEmpty()) {
            // Показываем сообщение о недоступности составов
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Составы недоступны",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Составы обычно публикуются за 20-40 минут до начала матча",
                    fontSize = 14.sp,
                    color = Color.LightGray,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(
                    modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
            ) {

                LazyRow(
                        modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight(),
                        horizontalArrangement = Arrangement.Start
                ) {
                    items(items = lineup) { item ->

                    if (item.team_id == one) {

                        Column(
                            modifier = Modifier
                                .width(180.dp)
                                .padding(start = 12.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            item.players.forEach { items ->
                                Column {

                                    Row(modifier = Modifier.padding(top = 16.dp)) {
                                        Card(
                                                shape = RoundedCornerShape(100.dp),
                                                modifier = Modifier.align(CenterVertically)
                                        ) {
                                            Column {
                                                Row(
                                                        modifier = Modifier
                                                                .size(20.dp)
                                                ) {
                                                    Image(
                                                            painter = painterResource(id = R.drawable.reggae),
                                                            modifier = Modifier
                                                                    .align(Alignment.CenterVertically),
                                                            contentDescription = "",
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                                text = items.lastname,
                                                fontSize = 14.sp,
                                                modifier = Modifier
                                                    .align(CenterVertically)
                                                    .clickable {
                                                        onPlayerClick(
                                                            FavouriteEntity.Player(
                                                                playerId = items.player_id,
                                                                playerName = items.lastname,
                                                                teamName = null
                                                            )
                                                        )
                                                    }
                                        )

                                        Spacer(modifier = Modifier.width(20.dp))

                                        Text(
                                                text = items.detailed.number.toString(),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.CenterVertically),
                                                fontSize = 15.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (item.team_id == two) {
                        Column(
                                modifier = Modifier
                                        .width(180.dp)
                                        .padding(end = 12.dp)
                                        .verticalScroll(rememberScrollState())
                        ) {
                            item.players.forEach { items ->
                                Column {

                                    Row(modifier = Modifier.padding(top = 16.dp)) {
                                        Card(
                                                shape = RoundedCornerShape(100.dp),
                                                modifier = Modifier.align(CenterVertically)
                                        ) {
                                            Column {
                                                Row(
                                                        modifier = Modifier
                                                                .size(20.dp)
                                                ) {
                                                    Image(
                                                            painter = painterResource(id = R.drawable.reggae),
                                                            modifier = Modifier
                                                                    .align(Alignment.CenterVertically),
                                                            contentDescription = "",
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                                text = items.lastname,
                                                fontSize = 14.sp,
                                                modifier = Modifier
                                                    .align(CenterVertically)
                                                    .clickable {
                                                        onPlayerClick(
                                                            FavouriteEntity.Player(
                                                                playerId = items.player_id,
                                                                playerName = items.lastname,
                                                                teamName = null
                                                            )
                                                        )
                                                    }
                                        )

                                        Spacer(modifier = Modifier.width(20.dp))

                                        Text(
                                                text = items.detailed.number.toString(),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.CenterVertically),
                                                fontSize = 15.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
fun TabScreenThree(
    tabName: String,
    stata: MatchDetailsModel,
    sportType: com.example.livescore.domain.models.SportType? = null
) {
    // Определяем тип спорта по событиям (Baseball события имеют type = "run")
    val isBaseball = stata.match_events?.any { it.type == "run" } == true

    // Hockey и Basketball используют periods вместо possession/shots статистики
    val isHockeyOrBasketball = sportType == com.example.livescore.domain.models.SportType.HOCKEY ||
            sportType == com.example.livescore.domain.models.SportType.BASKETBALL

    Card(
            modifier = Modifier
                    .padding(6.dp)
                    .fillMaxSize(),
            shape = RoundedCornerShape(6.dp),
            elevation = 3.dp,

            ) {
        // Проверяем, доступна ли статистика
        if (stata.match_statistics.isNullOrEmpty()) {
            // Показываем сообщение о недоступности статистики
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Статистика недоступна",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Статистика будет доступна после начала матча",
                    fontSize = 14.sp,
                    color = Color.LightGray,
                    textAlign = TextAlign.Center
                )
            }
        } else if (isHockeyOrBasketball) {
            // === Отображаем Hockey/Basketball статистику (счёт по периодам) ===
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Статистика для ${sportType?.displayName ?: "этого вида спорта"}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Детальная статистика по периодам будет добавлена в следующих версиях",
                    fontSize = 14.sp,
                    color = Color.LightGray,
                    textAlign = TextAlign.Center
                )
            }
        } else if (isBaseball) {
            // === Отображаем Baseball статистику (таблица иннингов) ===
            Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top,
                    modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(8.dp)
            ) {
                // Восстанавливаем Baseball данные из MatchDetailsModel
                val baseballData = reconstructBaseballDataFromMatchDetails(stata)

                if (baseballData != null) {
                    BaseballInningsTable(
                        scores = baseballData.scores,
                        teams = baseballData.teams,
                        status = baseballData.status
                    )
                } else {
                    // Fallback если не удалось восстановить данные
                    Text(
                        text = "Ошибка отображения Baseball статистики",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            // === Отображаем Soccer статистику (стандартная) ===
            Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top,
                    modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())

            ) {
                // Владение мячом - самый важный показатель
                if (stata.match_statistics?.size ?: 0 >= 2) {
                    BallPossessionBar(
                        homePossession = stata.match_statistics?.getOrNull(0)?.possessionpercent ?: 0,
                        awayPossession = stata.match_statistics?.getOrNull(1)?.possessionpercent ?: 0
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                PokemonBaseStats(pokemonInfo = stata)
                Spacer(modifier = Modifier.height(8.dp))
                AttacksAnimation(pokemonInfo = stata)
                Spacer(modifier = Modifier.height(8.dp))
                BallSafeAnimation(pokemonInfo = stata)
                Spacer(modifier = Modifier.height(8.dp))
                CornersAnimation(pokemonInfo = stata)
                Spacer(modifier = Modifier.height(8.dp))
                DangerousAttacksAnimation(pokemonInfo = stata)
                Spacer(modifier = Modifier.height(8.dp))
                FoulsAnimation(pokemonInfo = stata)
                Spacer(modifier = Modifier.height(8.dp))
                FreeKickAnimation(pokemonInfo = stata)
                Spacer(modifier = Modifier.height(8.dp))
                GoalAttemptsAnimation(pokemonInfo = stata)
                Spacer(modifier = Modifier.height(8.dp))
                GoalKickAnimation(pokemonInfo = stata)
                Spacer(modifier = Modifier.height(8.dp))
                GoalsAnimation(pokemonInfo = stata)
            }
        }
    }
}

/**
 * Вспомогательные данные для восстановления Baseball информации
 */
private data class BaseballDisplayData(
    val scores: BaseballScoresDto?,
    val teams: BaseballTeamsDto,
    val status: StatusDto
)

/**
 * Восстанавливает Baseball данные из MatchDetailsModel
 *
 * При маппинге GameResponse в MatchDetailsModel мы "упаковали" Baseball данные
 * в стандартные поля. Теперь распаковываем их обратно для отображения.
 *
 * Маппинг обратной конвертации:
 * - match_statistics[].goals → scores.total (общий счёт)
 * - match_events[] с type="run" → используем для восстановления innings
 * - home_team/away_team → BaseballTeamsDto
 * - status → StatusDto
 *
 * @return BaseballDisplayData или null если не удалось восстановить
 */
private fun reconstructBaseballDataFromMatchDetails(match: MatchDetailsModel): BaseballDisplayData? {
    try {
        // Получаем статистику для обеих команд
        val homeStats = match.match_statistics?.getOrNull(0) ?: return null
        val awayStats = match.match_statistics?.getOrNull(1) ?: return null

        // Восстанавливаем счёт по иннингам из событий
        val homeInnings = mutableMapOf<String, Int?>()
        val awayInnings = mutableMapOf<String, Int?>()

        match.match_events?.forEach { event ->
            if (event.type == "run") {
                val inningStr = event.minute.toString()
                // Извлекаем количество ранов из result ("Run scored" или "2 runs scored")
                val runs = when {
                    event.result.startsWith("Run scored") -> 1
                    else -> event.result.split(" ").firstOrNull()?.toIntOrNull() ?: 0
                }

                if (event.team_id == match.home_team?.team_id) {
                    homeInnings[inningStr] = runs
                } else {
                    awayInnings[inningStr] = runs
                }
            }
        }

        // Создаём BaseballScoresDto
        val scores = BaseballScoresDto(
            home = BaseballTeamScoreDto(
                innings = homeInnings,
                total = homeStats.goals  // goals используется для хранения runs
            ),
            away = BaseballTeamScoreDto(
                innings = awayInnings,
                total = awayStats.goals
            )
        )

        // Создаём BaseballTeamsDto
        val teams = BaseballTeamsDto(
            home = BaseballTeamDto(
                id = match.home_team?.team_id ?: 0,
                name = match.home_team?.name ?: "",
                logo = match.home_team?.logo
            ),
            away = BaseballTeamDto(
                id = match.away_team?.team_id ?: 0,
                name = match.away_team?.name ?: "",
                logo = match.away_team?.logo
            )
        )

        // Создаём StatusDto
        val status = StatusDto(
            long = match.status ?: "Unknown",
            short = when (match.status_code) {
                0 -> "NS"  // Not Started
                1 -> "IN${match.minute ?: 1}"  // Inning X (live)
                3 -> "FT"  // Finished
                else -> "NS"
            },
            timer = when (match.status_code) {
                1 -> "Inning ${match.minute ?: 1}"  // "Inning 5" для live
                else -> null  // null для NS/FT
            }
        )

        return BaseballDisplayData(
            scores = scores,
            teams = teams,
            status = status
        )
    } catch (e: Exception) {
        return null
    }
}

@Composable
fun PokemonBaseStats(
    pokemonInfo: MatchDetailsModel,
    animDelayPerItem: Int = 100
) {
    // Проверяем, что статистика доступна
    val statistics = pokemonInfo.match_statistics
    if (statistics.isNullOrEmpty()) return

    val maxBaseStat = remember {
        statistics.maxOf { it.shots_on_target }
    }
    Column(
            modifier = Modifier.fillMaxWidth()
    ) {
        Text(
                text = "Shots on Target",
                fontSize = 16.sp,
                color = MaterialTheme.colors.onSurface,
                modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (i in statistics.indices) {
                val stat = statistics[i]
                PokemonStat(
                        statName = "Shots on target",
                        statValue = stat.shots_on_target,
                        statMaxValue = maxBaseStat,
                        statColor = SpAtkColor,
                        animDelay = i * animDelayPerItem
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun PokemonStat(
    statName: String,
    statValue: Int,
    statMaxValue: Int,
    statColor: Color,
    height: Dp = 15.dp,
    animDuration: Int = 1000,
    animDelay: Int = 0
) {
    var animationPlayed by remember {
        mutableStateOf(false)
    }
    val curPercent = animateFloatAsState(
            targetValue = if (animationPlayed) {
                statValue / statMaxValue.toFloat()
            } else 0f,
            animationSpec = tween(
                    animDuration,
                    animDelay
            )
    )
    LaunchedEffect(key1 = true) {
        animationPlayed = true
    }
    Box(
            modifier = Modifier
                    .width(150.dp)
                    .clip(CircleShape)
                    .background(
                            if (isSystemInDarkTheme()) {
                                Color(0xFF505050)
                            } else {
                                Color.LightGray
                            }
                    ),
            contentAlignment = Alignment.TopStart
    ) {
        Row(
                horizontalArrangement = SpaceBetween,
                verticalAlignment = CenterVertically,
                modifier = Modifier

                        .fillMaxWidth(curPercent.value)
                        .clip(CircleShape)
                        .background(statColor)
                        .padding(horizontal = 8.dp, vertical =2.dp)
        ) {

            Text(
                    text = (curPercent.value * statMaxValue).toInt()
                            .toString(),
                    fontWeight = FontWeight.Bold, color = Color.White,
                    modifier = Modifier
                            .height(height)
                            .align(CenterVertically),
                    style = MaterialTheme.typography.caption,


            )
        }
    }
}

@Composable
fun AttacksAnimation(
    pokemonInfo: MatchDetailsModel,
    animDelayPerItem: Int = 100
) {
    val statistics = pokemonInfo.match_statistics
    if (statistics.isNullOrEmpty()) return

    val maxBaseStat = remember {
        statistics.maxOf { it.attacks }
    }
    Column(
            modifier = Modifier.fillMaxWidth()
    ) {
        Text(
                text = "Attacks",
                fontSize = 16.sp,
                color = MaterialTheme.colors.onSurface,
                modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (i in statistics.indices) {
                val stat = statistics[i]
                PokemonStat(
                        statName = "",
                        statValue = stat.attacks,
                        statMaxValue = maxBaseStat,
                        statColor = SpAtkColor,
                        animDelay = i * animDelayPerItem
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun BallSafeAnimation(
    pokemonInfo: MatchDetailsModel,
    animDelayPerItem: Int = 100
) {
    val statistics = pokemonInfo.match_statistics
    if (statistics.isNullOrEmpty()) return

    val maxBaseStat = remember {
        statistics.maxOf { it.ball_safe }
    }
    Column(
            modifier = Modifier.fillMaxWidth()
    ) {
        Text(
                text = "Ball safe",
                fontSize = 16.sp,
                color = MaterialTheme.colors.onSurface,
                modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (i in statistics.indices) {
                val stat = statistics[i]
                PokemonStat(
                        statName = "",
                        statValue = stat.ball_safe,
                        statMaxValue = maxBaseStat,
                        statColor = SpAtkColor,
                        animDelay = i * animDelayPerItem
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun CornersAnimation(
    pokemonInfo: MatchDetailsModel,
    animDelayPerItem: Int = 100
) {
    val statistics = pokemonInfo.match_statistics
    if (statistics.isNullOrEmpty()) return

    val maxBaseStat = remember {
        statistics.maxOf { it.corners }
    }
    Column(
            modifier = Modifier.fillMaxWidth()
    ) {
        Text(
                text = "Corners",
                fontSize = 16.sp,
                color = MaterialTheme.colors.onSurface,
                modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (i in statistics.indices) {
                val stat = statistics[i]
                PokemonStat(
                        statName = "",
                        statValue = stat.corners,
                        statMaxValue = maxBaseStat,
                        statColor = SpAtkColor,
                        animDelay = i * animDelayPerItem
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun DangerousAttacksAnimation(
    pokemonInfo: MatchDetailsModel,
    animDelayPerItem: Int = 100
) {
    val statistics = pokemonInfo.match_statistics
    if (statistics.isNullOrEmpty()) return

    val maxBaseStat = remember {
        statistics.maxOf { it.dangerous_attacks }
    }
    Column(
            modifier = Modifier.fillMaxWidth()
    ) {
        Text(
                text = "Dangerous attacks",
                fontSize = 16.sp,
                color = MaterialTheme.colors.onSurface,
                modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (i in statistics.indices) {
                val stat = statistics[i]
                PokemonStat(
                        statName = "",
                        statValue = stat.dangerous_attacks,
                        statMaxValue = maxBaseStat,
                        statColor = SpAtkColor,
                        animDelay = i * animDelayPerItem
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun FoulsAnimation(
    pokemonInfo: MatchDetailsModel,
    animDelayPerItem: Int = 100
) {
    val statistics = pokemonInfo.match_statistics
    if (statistics.isNullOrEmpty()) return

    val maxBaseStat = remember {
        statistics.maxOf { it.fouls }
    }
    Column(
            modifier = Modifier.fillMaxWidth()
    ) {
        Text(
                text = "Fouls",
                fontSize = 16.sp,
                color = MaterialTheme.colors.onSurface,
                modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (i in statistics.indices) {
                val stat = statistics[i]
                PokemonStat(
                        statName = "",
                        statValue = stat.fouls,
                        statMaxValue = maxBaseStat,
                        statColor = SpAtkColor,
                        animDelay = i * animDelayPerItem
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun FreeKickAnimation(
    pokemonInfo: MatchDetailsModel,
    animDelayPerItem: Int = 100
) {
    val statistics = pokemonInfo.match_statistics
    if (statistics.isNullOrEmpty()) return

    val maxBaseStat = remember {
        statistics.maxOf { it.free_kick }
    }
    Column(
            modifier = Modifier.fillMaxWidth()
    ) {
        Text(
                text = "Free kicks",
                fontSize = 16.sp,
                color = MaterialTheme.colors.onSurface,
                modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (i in statistics.indices) {
                val stat = statistics[i]
                PokemonStat(
                        statName = "",
                        statValue = stat.free_kick,
                        statMaxValue = maxBaseStat,
                        statColor = SpAtkColor,
                        animDelay = i * animDelayPerItem
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun GoalAttemptsAnimation(
    pokemonInfo: MatchDetailsModel,
    animDelayPerItem: Int = 100
) {
    val statistics = pokemonInfo.match_statistics
    if (statistics.isNullOrEmpty()) return

    val maxBaseStat = remember {
        statistics.maxOf { it.goal_attempts }
    }
    Column(
            modifier = Modifier.fillMaxWidth()
    ) {
        Text(
                text = "Goal attempts",
                fontSize = 16.sp,
                color = MaterialTheme.colors.onSurface,
                modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (i in statistics.indices) {
                val stat = statistics[i]
                PokemonStat(
                        statName = "",
                        statValue = stat.goal_attempts,
                        statMaxValue = maxBaseStat,
                        statColor = SpAtkColor,
                        animDelay = i * animDelayPerItem
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun GoalKickAnimation(
    pokemonInfo: MatchDetailsModel,
    animDelayPerItem: Int = 100
) {
    val statistics = pokemonInfo.match_statistics
    if (statistics.isNullOrEmpty()) return

    val maxBaseStat = remember {
        statistics.maxOf { it.goal_kick }
    }
    Column(
            modifier = Modifier.fillMaxWidth()
    ) {
        Text(
                text = "Goal kick",
                fontSize = 16.sp,
                color = MaterialTheme.colors.onSurface,
                modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (i in statistics.indices) {
                val stat = statistics[i]
                PokemonStat(
                        statName = "",
                        statValue = stat.goal_kick,
                        statMaxValue = maxBaseStat,
                        statColor = SpAtkColor,
                        animDelay = i * animDelayPerItem
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun GoalsAnimation(
    pokemonInfo: MatchDetailsModel,
    animDelayPerItem: Int = 100
) {
    val statistics = pokemonInfo.match_statistics
    if (statistics.isNullOrEmpty()) return

    val maxBaseStat = remember {
        statistics.maxOf { it.goals }
    }
    Column(
            modifier = Modifier.fillMaxWidth()
    ) {
        Text(
                text = "Goals",
                fontSize = 16.sp,
                color = MaterialTheme.colors.onSurface,
                modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (i in statistics.indices) {
                val stat = statistics[i]
                PokemonStat(
                        statName = "",
                        statValue = stat.goals,
                        statMaxValue = maxBaseStat,
                        statColor = SpAtkColor,
                        animDelay = i * animDelayPerItem
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

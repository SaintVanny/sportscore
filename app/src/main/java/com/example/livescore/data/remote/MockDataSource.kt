package com.example.livescore.data.remote

import com.example.livescore.data.remote.dto.matchdetails.*
import com.example.livescore.data.remote.dto.matches.*
import com.example.livescore.data.remote.dto.odds.*
import com.example.livescore.data.remote.dto.scorers.*
import com.example.livescore.data.remote.dto.standings.*

/**
 * Mock данные для разработки UI при недоступности API
 * Содержит минимальные примеры данных для всех endpoint'ов
 */
object MockDataSource {

    /**
     * Mock данные для списка матчей Football
     */
    fun getMockMatches(): MatchesResponseDto {
        return MatchesResponseDto(
            data = listOf(
                createMockMatchData(
                    matchId = 1001,
                    homeTeamName = "Manchester United",
                    awayTeamName = "Liverpool",
                    homeScore = 2,
                    awayScore = 1,
                    status = "inplay",
                    statusCode = 2,
                    minute = "67"
                ),
                createMockMatchData(
                    matchId = 1002,
                    homeTeamName = "Arsenal",
                    awayTeamName = "Chelsea",
                    homeScore = 3,
                    awayScore = 2,
                    status = "finished",
                    statusCode = 3,
                    minute = "90"
                ),
                createMockMatchData(
                    matchId = 1003,
                    homeTeamName = "Manchester City",
                    awayTeamName = "Tottenham",
                    homeScore = 0,
                    awayScore = 0,
                    status = "notstarted",
                    statusCode = 1,
                    minute = ""
                ),
                createMockMatchData(
                    matchId = 1003,
                    homeTeamName = "Manchester City",
                    awayTeamName = "Tottenham",
                    homeScore = 0,
                    awayScore = 0,
                    status = "notstarted",
                    statusCode = 1,
                    minute = ""
                )
            ),
            query = com.example.livescore.data.remote.dto.matches.Query(
                apikey = "mock_api_key",
                date_from = "2024-08-13",
                season_id = "1980"
            )
        )
    }

    private fun createMockMatchData(
        matchId: Int,
        homeTeamName: String,
        awayTeamName: String,
        homeScore: Int,
        awayScore: Int,
        status: String,
        statusCode: Int,
        minute: String
    ): com.example.livescore.data.remote.dto.matches.Data {
        return com.example.livescore.data.remote.dto.matches.Data(
            match_id = matchId,
            status = status,
            status_code = statusCode,
            minute = minute,
            league_id = 237,
            season_id = 1980,
            match_start = "2024-10-16 15:00:00",
            match_start_iso = "2024-10-16T15:00:00+00:00",
            referee_id = "1234",
            home_team = com.example.livescore.data.remote.dto.matches.HomeTeam(
                team_id = matchId * 10,
                name = homeTeamName,
                common_name = homeTeamName,
                short_code = homeTeamName.take(3).uppercase(),
                logo = "https://cdn.sportdataapi.com/images/soccer/teams/100/${matchId * 10}.png",
                country = com.example.livescore.data.remote.dto.matches.Country(
                    country_id = 42,
                    name = "England",
                    country_code = "GB-ENG",
                    continent = "Europe"
                )
            ),
            away_team = com.example.livescore.data.remote.dto.matches.AwayTeam(
                team_id = matchId * 10 + 1,
                name = awayTeamName,
                common_name = awayTeamName,
                short_code = awayTeamName.take(3).uppercase(),
                logo = "https://cdn.sportdataapi.com/images/soccer/teams/100/${matchId * 10 + 1}.png",
                country = com.example.livescore.data.remote.dto.matches.Country(
                    country_id = 42,
                    name = "England",
                    country_code = "GB-ENG",
                    continent = "Europe"
                )
            ),
            stats = com.example.livescore.data.remote.dto.matches.Stats(
                home_score = homeScore,
                away_score = awayScore,
                ht_score = if (statusCode >= 2) "$homeScore-$awayScore" else "",
                ft_score = if (statusCode == 3) "$homeScore-$awayScore" else "",
                et_score = "",
                ps_score = ""
            ),
            round = com.example.livescore.data.remote.dto.matches.Round(
                round_id = 10,
                name = "Regular Season - 10",
                is_current = true
            ),
            stage = com.example.livescore.data.remote.dto.matches.Stage(
                stage_id = 1654,
                name = "Regular Season"
            ),
            group = null,
            venue = com.example.livescore.data.remote.dto.matches.Venue(
                venue_id = 123,
                name = "Old Trafford",
                city = "Manchester",
                capacity = 75000,
                country_id = 42
            )
        )
    }

    /**
     * Mock данные для турнирной таблицы Football
     */
    fun getMockStandings(): StandingsResponseDto {
        return StandingsResponseDto(
            data = com.example.livescore.data.remote.dto.standings.Data(
                has_groups = 0,
                league_id = 237,
                season_id = 1980,
                standings = listOf(
                    createMockStanding(1, 101, 28, 22, 4, 2, 72, 22),
                    createMockStanding(2, 102, 28, 20, 5, 3, 68, 24),
                    createMockStanding(3, 103, 28, 19, 6, 3, 65, 23),
                    createMockStanding(4, 104, 28, 17, 5, 6, 59, 28),
                    createMockStanding(5, 105, 28, 16, 6, 6, 58, 32)
                )
            ),
            query = com.example.livescore.data.remote.dto.standings.Query(
                apikey = "mock_api_key",
                season_id = "1980"
            )
        )
    }

    private fun createMockStanding(
        position: Int,
        teamId: Int,
        played: Int,
        won: Int,
        drawn: Int,
        lost: Int,
        goalsFor: Int,
        goalsAgainst: Int
    ): com.example.livescore.data.remote.dto.standings.Standing {
        val points = won * 3 + drawn
        return com.example.livescore.data.remote.dto.standings.Standing(
            position = position,
            points = points,
            team_id = teamId,
            status = "same",
            result = if (position <= 4) "UEFA Champions League" else "",
            overall = com.example.livescore.data.remote.dto.standings.Overall(
                games_played = played,
                won = won,
                draw = drawn,
                lost = lost,
                goals_scored = goalsFor,
                goals_against = goalsAgainst,
                goals_diff = goalsFor - goalsAgainst
            ),
            home = com.example.livescore.data.remote.dto.standings.Home(
                games_played = played / 2,
                won = won / 2,
                draw = drawn / 2,
                lost = lost / 2,
                goals_scored = goalsFor / 2,
                goals_against = goalsAgainst / 2,
                goals_diff = (goalsFor - goalsAgainst) / 2
            ),
            away = com.example.livescore.data.remote.dto.standings.Away(
                games_played = played / 2,
                won = won / 2,
                draw = drawn / 2,
                lost = lost / 2,
                goals_scored = goalsFor / 2,
                goals_against = goalsAgainst / 2,
                goals_diff = (goalsFor - goalsAgainst) / 2
            )
        )
    }

    /**
     * Mock данные для списка бомбардиров Football
     */
    fun getMockScorers(): ScorersResponseDto {
        return ScorersResponseDto(
            data = listOf(
                createMockScorer(1, 1001, "Erling Haaland", 201, "Manchester City", 28),
                createMockScorer(2, 1002, "Mohamed Salah", 202, "Liverpool", 22),
                createMockScorer(3, 1003, "Harry Kane", 203, "Tottenham", 21),
                createMockScorer(4, 1004, "Bukayo Saka", 204, "Arsenal", 18),
                createMockScorer(5, 1005, "Marcus Rashford", 205, "Man United", 17)
            ),
            query = com.example.livescore.data.remote.dto.scorers.Query(
                apikey = "mock_api_key",
                season_id = "1980"
            )
        )
    }

    private fun createMockScorer(
        position: Int,
        playerId: Int,
        playerName: String,
        teamId: Int,
        teamName: String,
        goals: Int
    ): com.example.livescore.data.remote.dto.scorers.Data {
        return com.example.livescore.data.remote.dto.scorers.Data(
            player = com.example.livescore.data.remote.dto.scorers.Player(
                player_id = playerId,
                player_name = playerName
            ),
            team = com.example.livescore.data.remote.dto.scorers.Team(
                team_id = teamId,
                team_name = teamName
            ),
            goals = com.example.livescore.data.remote.dto.scorers.Goals(
                overall = goals,
                home = goals / 2,
                away = goals / 2
            ),
            league_id = 237,
            season_id = 1980,
            matches_played = 28,
            minutes_played = 2400,
            penalties = 3,
            pos = position,
            substituted_in = 2
        )
    }

    /**
     * Mock данные для деталей матча
     */
    fun getMockMatchDetails(matchId: String): MatchDetailsDto {
        return MatchDetailsDto(
            data = com.example.livescore.data.remote.dto.matchdetails.Data(
                match_id = matchId.toIntOrNull() ?: 1001,
                status_code = 3,
                status = "finished",
                match_start = "2024-10-16 15:00:00",
                match_start_iso = "2024-10-16T15:00:00+00:00",
                minute = 90,
                league_id = 237,
                season_id = 1980,
                referee_id = 1234,
                stage = com.example.livescore.data.remote.dto.matchdetails.Stage(
                    stage_id = 1654,
                    name = "Regular Season"
                ),
                round = com.example.livescore.data.remote.dto.matchdetails.Round(
                    round_id = 10,
                    name = "Regular Season - 10",
                    is_current = true
                ),
                group = com.example.livescore.data.remote.dto.matchdetails.Group(
                    group_id = 0,
                    group_name = ""
                ),
                home_team = com.example.livescore.data.remote.dto.matchdetails.HomeTeam(
                    team_id = 40,
                    name = "Manchester United",
                    short_code = "MUN",
                    common_name = "Man United",
                    logo = "https://cdn.sportdataapi.com/images/soccer/teams/100/40.png",
                    country = com.example.livescore.data.remote.dto.matchdetails.Country(
                        country_id = 42,
                        name = "England",
                        country_code = "GB-ENG",
                        continent = "Europe"
                    )
                ),
                away_team = com.example.livescore.data.remote.dto.matchdetails.AwayTeam(
                    team_id = 33,
                    name = "Liverpool",
                    short_code = "LIV",
                    common_name = "Liverpool",
                    logo = "https://cdn.sportdataapi.com/images/soccer/teams/100/33.png",
                    country = com.example.livescore.data.remote.dto.matchdetails.Country(
                        country_id = 42,
                        name = "England",
                        country_code = "GB-ENG",
                        continent = "Europe"
                    )
                ),
                stats = com.example.livescore.data.remote.dto.matchdetails.Stats(
                    ht_score = "1-0",
                    ft_score = "2-1",
                    et_score = "",
                    ps_score = ""
                ),
                venue = com.example.livescore.data.remote.dto.matchdetails.Venue(
                    venue_id = 123,
                    name = "Old Trafford",
                    capacity = 75000,
                    city = "Manchester",
                    country_id = 42
                ),
                lineups = createMockLineups(),
                match_statistics = createMockMatchStatistics(),
                match_events = createMockMatchEvents()
            ),
            query = com.example.livescore.data.remote.dto.matchdetails.Query(
                apikey = "mock_api_key"
            )
        )
    }

    /**
     * Mock данные для коэффициентов матча
     */
    fun getMockOdds(matchId: String): OddsResponseDto {
        return OddsResponseDto(
            data = com.example.livescore.data.remote.dto.odds.Data(
                FullTimeResult = X2FullTimeResult(
                    bookmakers = listOf(
                        Bookmaker(
                            bookmaker_id = 1,
                            bookmaker_name = "Bet365",
                            last_updated = "2024-10-16T12:00:00+00:00",
                            odds_data = OddsData(
                                home = "2.10",
                                draw = "3.40",
                                away = "3.60",
                                handicap = "",
                                minute = "",
                                over = "",
                                score = "",
                                under = ""
                            )
                        )
                    )
                ),
                AsianHandicap = AsianHandicap(
                    bookmakers = emptyList()
                ),
                OverUnder = OverUnderGoalLine(
                    bookmakers = emptyList()
                )
            ),
            query = com.example.livescore.data.remote.dto.odds.Query(
                apikey = "mock_api_key",
                type = "prematch"
            )
        )
    }

    /**
     * Создает mock события матча с различными типами
     */
    private fun createMockMatchEvents(): List<MatchEvent> {
        return listOf(
            // Гол домашней команды
            MatchEvent(
                extra_minute = 0,
                injured = "",
                minute = 12,
                own_goal = false,
                penalty = false,
                player_id = 401,
                player_name = "Bruno Fernandes",
                reason = "",
                related_player_id = 402,
                related_player_name = "Marcus Rashford",
                result = "1-0",
                team_id = 40,
                type = "goal"
            ),
            // Желтая карточка гостевой команды
            MatchEvent(
                extra_minute = 0,
                injured = "",
                minute = 25,
                own_goal = false,
                penalty = false,
                player_id = 331,
                player_name = "Virgil van Dijk",
                reason = "Foul",
                related_player_id = 0,
                related_player_name = "",
                result = "",
                team_id = 33,
                type = "yellowcard"
            ),
            // Пенальти и гол гостевой команды
            MatchEvent(
                extra_minute = 0,
                injured = "",
                minute = 38,
                own_goal = false,
                penalty = true,
                player_id = 332,
                player_name = "Mohamed Salah",
                reason = "",
                related_player_id = 0,
                related_player_name = "",
                result = "1-1",
                team_id = 33,
                type = "goal"
            ),
            // Замена домашней команды
            MatchEvent(
                extra_minute = 0,
                injured = "",
                minute = 56,
                own_goal = false,
                penalty = false,
                player_id = 403,
                player_name = "Jadon Sancho",
                reason = "Tactical",
                related_player_id = 404,
                related_player_name = "Antony",
                result = "",
                team_id = 40,
                type = "substitution"
            ),
            // Красная карточка гостевой команды
            MatchEvent(
                extra_minute = 0,
                injured = "",
                minute = 64,
                own_goal = false,
                penalty = false,
                player_id = 333,
                player_name = "Trent Alexander-Arnold",
                reason = "Violent conduct",
                related_player_id = 0,
                related_player_name = "",
                result = "",
                team_id = 33,
                type = "redcard"
            ),
            // Автогол гостевой команды
            MatchEvent(
                extra_minute = 0,
                injured = "",
                minute = 78,
                own_goal = true,
                penalty = false,
                player_id = 334,
                player_name = "Andrew Robertson",
                reason = "",
                related_player_id = 0,
                related_player_name = "",
                result = "2-1",
                team_id = 33,
                type = "goal"
            ),
            // Замена гостевой команды
            MatchEvent(
                extra_minute = 0,
                injured = "",
                minute = 85,
                own_goal = false,
                penalty = false,
                player_id = 335,
                player_name = "Darwin Nunez",
                reason = "Tactical",
                related_player_id = 336,
                related_player_name = "Luis Diaz",
                result = "",
                team_id = 33,
                type = "substitution"
            )
        )
    }

    /**
     * Создает mock статистику матча с владением мячом
     */
    private fun createMockMatchStatistics(): List<MatchStatistic> {
        return listOf(
            // Статистика домашней команды
            MatchStatistic(
                attacks = 112,
                ball_safe = 348,
                corners = 6,
                dangerous_attacks = 58,
                fouls = 12,
                free_kick = 18,
                goal_attempts = 14,
                goal_kick = 8,
                goals = 2,
                injuries = 0,
                offsides = 3,
                penalties = 0,
                possessionpercent = 58,
                possessiontime = 0,
                redcards = 0,
                shots_blocked = 4,
                shots_off_target = 5,
                shots_on_target = 9,
                shots_total = 14,
                substitutions = 3,
                team_id = 40,
                team_name = "Manchester United",
                throw_in = 22,
                yellowcards = 2,
                yellowredcards = 0
            ),
            // Статистика гостевой команды
            MatchStatistic(
                attacks = 98,
                ball_safe = 290,
                corners = 4,
                dangerous_attacks = 42,
                fouls = 15,
                free_kick = 14,
                goal_attempts = 11,
                goal_kick = 10,
                goals = 1,
                injuries = 0,
                offsides = 2,
                penalties = 1,
                possessionpercent = 42,
                possessiontime = 0,
                redcards = 1,
                shots_blocked = 3,
                shots_off_target = 4,
                shots_on_target = 7,
                shots_total = 11,
                substitutions = 3,
                team_id = 33,
                team_name = "Liverpool",
                throw_in = 18,
                yellowcards = 3,
                yellowredcards = 0
            )
        )
    }

    /**
     * Создает mock составы команд
     */
    private fun createMockLineups(): List<Lineup> {
        return listOf(
            // Состав домашней команды
            Lineup(
                team_id = 40,
                formation = "4-2-3-1",
                formation_confirmed = 1,
                players = listOf(
                    createMockPlayer(401, "De Gea", "David", 1, "Goalkeeper"),
                    createMockPlayer(402, "Wan-Bissaka", "Aaron", 29, "Defender"),
                    createMockPlayer(403, "Varane", "Raphael", 19, "Defender"),
                    createMockPlayer(404, "Martinez", "Lisandro", 6, "Defender"),
                    createMockPlayer(405, "Shaw", "Luke", 23, "Defender"),
                    createMockPlayer(406, "Casemiro", "Carlos", 18, "Midfielder"),
                    createMockPlayer(407, "Eriksen", "Christian", 14, "Midfielder"),
                    createMockPlayer(408, "Fernandes", "Bruno", 8, "Midfielder"),
                    createMockPlayer(409, "Antony", "Matheus", 21, "Midfielder"),
                    createMockPlayer(410, "Rashford", "Marcus", 10, "Forward"),
                    createMockPlayer(411, "Martial", "Anthony", 9, "Forward")
                )
            ),
            // Состав гостевой команды
            Lineup(
                team_id = 33,
                formation = "4-3-3",
                formation_confirmed = 1,
                players = listOf(
                    createMockPlayer(331, "Alisson", "Becker", 1, "Goalkeeper"),
                    createMockPlayer(332, "Alexander-Arnold", "Trent", 66, "Defender"),
                    createMockPlayer(333, "van Dijk", "Virgil", 4, "Defender"),
                    createMockPlayer(334, "Konate", "Ibrahima", 5, "Defender"),
                    createMockPlayer(335, "Robertson", "Andrew", 26, "Defender"),
                    createMockPlayer(336, "Fabinho", "Tavares", 3, "Midfielder"),
                    createMockPlayer(337, "Henderson", "Jordan", 14, "Midfielder"),
                    createMockPlayer(338, "Thiago", "Alcantara", 6, "Midfielder"),
                    createMockPlayer(339, "Salah", "Mohamed", 11, "Forward"),
                    createMockPlayer(340, "Nunez", "Darwin", 27, "Forward"),
                    createMockPlayer(341, "Diaz", "Luis", 23, "Forward")
                )
            )
        )
    }

    /**
     * Создает mock данные игрока для состава
     */
    private fun createMockPlayer(
        playerId: Int,
        lastname: String,
        firstname: String,
        number: Int,
        position: String
    ): com.example.livescore.data.remote.dto.matchdetails.Player {
        return com.example.livescore.data.remote.dto.matchdetails.Player(
            player_id = playerId,
            age = 25,
            birthday = "1998-01-01",
            country = com.example.livescore.data.remote.dto.matchdetails.Country(
                country_id = 42,
                name = "England",
                country_code = "GB-ENG",
                continent = "Europe"
            ),
            firstname = firstname,
            lastname = lastname,
            height = 180,
            weight = 75,
            img = "https://cdn.sportdataapi.com/images/soccer/players/${playerId}.png",
            detailed = com.example.livescore.data.remote.dto.matchdetails.Detailed(
                position = position,
                number = number,
                order = number
            )
        )
    }
}

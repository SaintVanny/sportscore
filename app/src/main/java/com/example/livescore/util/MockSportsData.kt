package com.example.livescore.util

import com.example.livescore.data.remote.dto.matches.*
import com.example.livescore.domain.models.DataModel
import com.example.livescore.domain.models.SportType

/**
 * Генератор моковых данных для различных видов спорта
 *
 * Используется для демонстрации функционала переключения между видами спорта
 * без необходимости реальных API calls. Для каждого вида спорта генерируются
 * как Live, так и Upcoming матчи.
 */
object MockSportsData {

    /**
     * Генерирует моковые данные матчей для указанного вида спорта
     *
     * @param sportType - тип спорта для генерации данных
     * @return список моковых матчей (минимум 1 Live и 1 Upcoming)
     */
    fun generateMockMatches(sportType: SportType): List<DataModel> {
        return when (sportType) {
            SportType.SOCCER -> generateSoccerMatches()
            SportType.TENNIS -> generateTennisMatches()
            SportType.BASKETBALL -> generateBasketballMatches()
            SportType.HOCKEY -> generateHockeyMatches()
            SportType.GOLF -> generateGolfMatches()
        }
    }

    /**
     * Генерирует моковые футбольные матчи
     * Примечание: в production для Soccer используются реальные API данные
     */
    private fun generateSoccerMatches(): List<DataModel> {
        return listOf(
            createMockMatch(
                matchId = 1001,
                homeTeam = "Manchester United",
                awayTeam = "Liverpool",
                homeScore = 2,
                awayScore = 1,
                status = "Live",
                minute = "65'"
            ),
            createMockMatch(
                matchId = 1002,
                homeTeam = "Arsenal",
                awayTeam = "Chelsea",
                homeScore = 0,
                awayScore = 0,
                status = "Upcoming",
                minute = null
            )
        )
    }

    /**
     * Генерирует моковые теннисные матчи
     * Для тенниса scores представляют сеты/геймы
     */
    private fun generateTennisMatches(): List<DataModel> {
        return listOf(
            createMockMatch(
                matchId = 2001,
                homeTeam = "Rafael Nadal",
                awayTeam = "Novak Djokovic",
                homeScore = 6,
                awayScore = 4,
                status = "Live",
                minute = "Set 2"
            ),
            createMockMatch(
                matchId = 2002,
                homeTeam = "Carlos Alcaraz",
                awayTeam = "Daniil Medvedev",
                homeScore = 0,
                awayScore = 0,
                status = "Upcoming",
                minute = null
            ),
            createMockMatch(
                matchId = 2003,
                homeTeam = "Iga Swiatek",
                awayTeam = "Aryna Sabalenka",
                homeScore = 7,
                awayScore = 6,
                status = "Live",
                minute = "Set 3"
            )
        )
    }

    /**
     * Генерирует моковые баскетбольные матчи
     * Для баскетбола scores обычно высокие (80-120 очков)
     */
    private fun generateBasketballMatches(): List<DataModel> {
        return listOf(
            createMockMatch(
                matchId = 3001,
                homeTeam = "LA Lakers",
                awayTeam = "Golden State Warriors",
                homeScore = 98,
                awayScore = 105,
                status = "Live",
                minute = "Q3 8:45"
            ),
            createMockMatch(
                matchId = 3002,
                homeTeam = "Boston Celtics",
                awayTeam = "Miami Heat",
                homeScore = 0,
                awayScore = 0,
                status = "Upcoming",
                minute = null
            ),
            createMockMatch(
                matchId = 3003,
                homeTeam = "Chicago Bulls",
                awayTeam = "New York Knicks",
                homeScore = 112,
                awayScore = 108,
                status = "Live",
                minute = "Q4 2:30"
            )
        )
    }

    /**
     * Генерирует моковые хоккейные матчи
     * Для хоккея scores обычно низкие (0-6 голов)
     */
    private fun generateHockeyMatches(): List<DataModel> {
        return listOf(
            createMockMatch(
                matchId = 4001,
                homeTeam = "Toronto Maple Leafs",
                awayTeam = "Montreal Canadiens",
                homeScore = 3,
                awayScore = 2,
                status = "Live",
                minute = "P2 12:34"
            ),
            createMockMatch(
                matchId = 4002,
                homeTeam = "Boston Bruins",
                awayTeam = "New York Rangers",
                homeScore = 0,
                awayScore = 0,
                status = "Upcoming",
                minute = null
            ),
            createMockMatch(
                matchId = 4003,
                homeTeam = "Tampa Bay Lightning",
                awayTeam = "Florida Panthers",
                homeScore = 4,
                awayScore = 4,
                status = "Live",
                minute = "P3 5:20"
            )
        )
    }

    /**
     * Генерирует моковые гольф матчи
     * Для гольфа scores отрицательные (под паром) или положительные (над паром)
     */
    private fun generateGolfMatches(): List<DataModel> {
        return listOf(
            createMockMatch(
                matchId = 5001,
                homeTeam = "Tiger Woods",
                awayTeam = "Rory McIlroy",
                homeScore = -5,
                awayScore = -3,
                status = "Live",
                minute = "Hole 14"
            ),
            createMockMatch(
                matchId = 5002,
                homeTeam = "Jordan Spieth",
                awayTeam = "Jon Rahm",
                homeScore = 0,
                awayScore = 0,
                status = "Upcoming",
                minute = null
            ),
            createMockMatch(
                matchId = 5003,
                homeTeam = "Brooks Koepka",
                awayTeam = "Dustin Johnson",
                homeScore = -2,
                awayScore = 1,
                status = "Live",
                minute = "Hole 16"
            )
        )
    }

    /**
     * Вспомогательный метод для создания моковых DataModel объектов
     *
     * @param matchId - уникальный ID матча
     * @param homeTeam - название домашней команды/игрока
     * @param awayTeam - название выездной команды/игрока
     * @param homeScore - счет домашней команды
     * @param awayScore - счет выездной команды
     * @param status - статус матча ("Live" или "Upcoming")
     * @param minute - текущая минута/период (null для Upcoming)
     * @return готовый DataModel объект
     */
    private fun createMockMatch(
        matchId: Int,
        homeTeam: String,
        awayTeam: String,
        homeScore: Int,
        awayScore: Int,
        status: String,
        minute: String?
    ): DataModel {
        // Создаем моковую страну для команд
        val mockCountry = Country(
            continent = "Mock Continent",
            country_code = "MC",
            country_id = 1,
            name = "Mock Country"
        )

        return DataModel(
            match_id = matchId,
            home_team = HomeTeam(
                name = homeTeam,
                team_id = matchId * 10,
                short_code = homeTeam.take(3).uppercase(),
                logo = "https://via.placeholder.com/50", // плейсхолдер для логотипа
                country = mockCountry,
                common_name = homeTeam
            ),
            away_team = AwayTeam(
                name = awayTeam,
                team_id = matchId * 10 + 1,
                short_code = awayTeam.take(3).uppercase(),
                logo = "https://via.placeholder.com/50", // плейсхолдер для логотипа
                country = mockCountry,
                common_name = awayTeam
            ),
            stats = Stats(
                home_score = homeScore,
                away_score = awayScore,
                ht_score = "0-0", // полувремя
                ft_score = if (status == "Live") "" else "$homeScore-$awayScore",
                et_score = "", // дополнительное время (пустая строка вместо null)
                ps_score = ""  // пенальти (пустая строка вместо null)
            ),
            status = status,
            status_code = if (status.lowercase() == "live") 1 else 0,
            minute = minute,
            match_start = "2025-10-16 15:00:00",
            match_start_iso = "2025-10-16T15:00:00Z",
            league_id = 100,
            season_id = 2025,
            stage = null,
            group = null,
            round = null,
            referee_id = null,
            venue = null
        )
    }
}

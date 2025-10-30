package com.example.livescore.domain.repository

import com.example.livescore.domain.models.*
import com.example.livescore.util.Resource
import kotlinx.coroutines.flow.Flow

interface MatchesRepository {
    fun getMatches(): Flow<Resource<List<DataModel>>>
    fun getBasketballMatches(): Flow<Resource<List<DataModel>>>
    fun getHockeyMatches(): Flow<Resource<List<DataModel>>>
    fun getBaseballMatches(): Flow<Resource<List<DataModel>>>
    fun getVolleyballMatches(): Flow<Resource<List<DataModel>>>
    fun getStandings(): Flow<Resource<List<StandingsModel>>>
    fun getMatchDetails(id: String): Flow<Resource<MatchDetailsModel>>
    fun getOdds(id: String): Flow<Resource<OddsModel>>
    fun getScorers(): Flow<Resource<List<ScorersModel>>>

    /**
     * Получить детальную информацию о матче с учётом типа спорта
     *
     * Этот метод выбирает правильный API endpoint в зависимости от типа спорта:
     * - SOCCER: использует API-Football v3 с тремя параллельными запросами:
     *   * /fixtures/statistics - детальная статистика матча
     *   * /fixtures/events - события матча (голы, карточки, замены)
     *   * /fixtures/lineups - составы команд
     *
     * - BASKETBALL, HOCKEY, BASEBALL, VOLLEYBALL: использует старый API
     *
     * @param id ID матча (fixture ID для API-Football v3)
     * @param sportType Тип спорта для определения источника данных
     * @return Flow с результатом (Success с данными или Error)
     *
     * Примечание: Для Soccer данные могут быть недоступны для матчей,
     * которые ещё не начались (NS) или были отменены
     */
    fun getMatchDetailsWithSport(id: String, sportType: SportType): Flow<Resource<MatchDetailsModel>>

    /**
     * Получить историю личных встреч двух команд в волейболе (Head-to-Head)
     *
     * @param teamId1 ID первой команды
     * @param teamId2 ID второй команды
     * @return Flow с списком предыдущих матчей между командами
     */
    fun getVolleyballHeadToHead(teamId1: Int, teamId2: Int): Flow<Resource<List<DataModel>>>

    /**
     * Получить турнирную таблицу волейбольной лиги
     *
     * @param leagueId ID лиги
     * @param season Сезон (формат "2021")
     * @return Flow с турнирной таблицей (может содержать несколько групп)
     */
    fun getVolleyballStandings(leagueId: Int, season: String): Flow<Resource<List<VolleyballStandingsGroup>>>

    /**
     * Получить статистику команды в волейбольной лиге за сезон
     *
     * @param leagueId ID лиги
     * @param season Сезон (формат "2021")
     * @param teamId ID команды
     * @return Flow со статистикой команды
     */
    fun getVolleyballTeamStats(leagueId: Int, season: String, teamId: Int): Flow<Resource<VolleyballTeamStatsModel>>
}

package com.example.livescore.data.remote.repository

import com.example.livescore.data.local.dao.MatchDetailsDao
import com.example.livescore.data.local.dao.MatchesDao
import com.example.livescore.data.remote.api.LivescoreApi
import com.example.livescore.data.remote.MockDataSource
import com.example.livescore.data.remote.mappers.toDomain
import com.example.livescore.data.remote.mappers.toEntity
import com.example.livescore.data.remote.mappers.toDataModel
import com.example.livescore.data.remote.mappers.toMatchStatistics
import com.example.livescore.data.remote.mappers.toMatchEvents
import com.example.livescore.data.remote.mappers.toLineups
import com.example.livescore.data.remote.dto.matchdetails.MatchStatistic
import com.example.livescore.data.remote.dto.matchdetails.MatchEvent
import com.example.livescore.data.remote.dto.matchdetails.Lineup
import com.example.livescore.domain.models.*
import com.example.livescore.domain.repository.MatchesRepository
import com.example.livescore.util.Constants
import com.example.livescore.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException

class MatchesRepositoryImpl(
    private val livescoreApi: LivescoreApi,
    private val matchesDao: MatchesDao,
    private val matchDetailsDao: MatchDetailsDao,
    private val apiFootballApi: com.example.livescore.data.remote.api.ApiFootballApi,
    private val apiBasketballApi: com.example.livescore.data.remote.api.ApiBasketballApi,
    private val apiHockeyApi: com.example.livescore.data.remote.api.ApiHockeyApi,
    private val apiBaseballApi: com.example.livescore.data.remote.api.ApiBaseballApi,
    private val apiVolleyballApi: com.example.livescore.data.remote.api.ApiVolleyballApi
) : MatchesRepository {
    override fun getMatches(): Flow<Resource<List<DataModel>>> = flow {
        emit(Resource.Loading())

        val getMatchesFromDb = matchesDao.getMatches().map { it.toDomain() }
        emit(Resource.Loading(data = getMatchesFromDb))

        try {
            if (Constants.USE_MOCK_DATA) {
                // Используем mock данные если флаг включён
                val apiResponse = MockDataSource.getMockMatches()
                val allMatches = apiResponse.data.map { it.toEntity() }
                emit(Resource.Success(allMatches))
                return@flow
            }

            // === Используем API-Football v3 ===

            // 1. Получаем live матчи
            val liveFixtures = apiFootballApi.getLiveFixtures()

            // 2. Получаем upcoming матчи на сегодня
            val todayDate = getTodayDate()
            val todayFixtures = apiFootballApi.getFixturesByDate(todayDate)

            // 3. Получаем upcoming матчи на завтра
            val tomorrowDate = getTomorrowDate()
            val tomorrowFixtures = apiFootballApi.getFixturesByDate(tomorrowDate)

            // 4. Объединяем все матчи
            val allFixtures = buildList {
                addAll(liveFixtures.response)
                addAll(todayFixtures.response)
                addAll(tomorrowFixtures.response)
            }

            // 5. Конвертируем в DataModel через мапперы
            val allMatches = allFixtures.map { fixtureResponse ->
                fixtureResponse.toDataModel()
            }

            // 6. Возвращаем результат
            emit(Resource.Success(allMatches))
            return@flow

        } catch (exception: IOException) {
            emit(
                Resource.Error(
                    message = "Connection Lost",
                    data = getMatchesFromDb
                )
            )
            return@flow
        } catch (exception: HttpException) {
            exception.response()?.errorBody()?.close()
            emit(
                Resource.Error(
                    message = exception.message(),
                    data = getMatchesFromDb
                )
            )
            return@flow
        } catch (exception: Exception) {
            emit(
                Resource.Error(
                    message = "Error: ${exception.message}",
                    data = getMatchesFromDb
                )
            )
            return@flow
        }
    }

    /**
     * Получить текущую дату в формате YYYY-MM-DD
     */
    private fun getTodayDate(): String {
        val formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")
        return java.time.LocalDate.now().format(formatter)
    }

    /**
     * Получить завтрашнюю дату в формате YYYY-MM-DD
     */
    private fun getTomorrowDate(): String {
        val formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")
        return java.time.LocalDate.now().plusDays(1).format(formatter)
    }

    /**
     * Получить Basketball матчи через API-Basketball v1
     *
     * Загружает матчи на сегодня и завтра, объединяет их и конвертирует в DataModel
     * Обрабатывает ошибки сети и HTTP exceptions
     */
    override fun getBasketballMatches(): Flow<Resource<List<DataModel>>> = flow {
        emit(Resource.Loading())

        try {
            // 1. Получаем игры на сегодня
            val todayDate = getTodayDate()
            val todayGames = apiBasketballApi.getGamesByDate(todayDate)

            // 2. Получаем игры на завтра
            val tomorrowDate = getTomorrowDate()
            val tomorrowGames = apiBasketballApi.getGamesByDate(tomorrowDate)

            // 3. Объединяем все игры
            val allGames = buildList {
                addAll(todayGames.response)
                addAll(tomorrowGames.response)
            }

            // 4. Конвертируем в DataModel через мапперы
            val matches = allGames.map { gameResponse ->
                gameResponse.toDataModel()
            }

            // 5. Возвращаем результат
            emit(Resource.Success(matches))
            return@flow

        } catch (exception: IOException) {
            emit(
                Resource.Error(
                    message = "Connection Lost"
                )
            )
            return@flow
        } catch (exception: HttpException) {
            exception.response()?.errorBody()?.close()
            emit(
                Resource.Error(
                    message = exception.message()
                )
            )
            return@flow
        } catch (exception: Exception) {
            emit(
                Resource.Error(
                    message = "Error: ${exception.message}"
                )
            )
            return@flow
        }
    }

    /**
     * Получить Hockey матчи через API-Hockey v1
     *
     * Загружает матчи на сегодня и завтра, объединяет их и конвертирует в DataModel
     * Обрабатывает ошибки сети и HTTP exceptions
     */
    override fun getHockeyMatches(): Flow<Resource<List<DataModel>>> = flow {
        emit(Resource.Loading())

        try {
            // 1. Получаем игры на сегодня
            val todayDate = getTodayDate()
            val todayGames = apiHockeyApi.getGamesByDate(todayDate)

            // 2. Получаем игры на завтра
            val tomorrowDate = getTomorrowDate()
            val tomorrowGames = apiHockeyApi.getGamesByDate(tomorrowDate)

            // 3. Объединяем все игры
            val allGames = buildList {
                addAll(todayGames.response)
                addAll(tomorrowGames.response)
            }

            // 4. Конвертируем в DataModel через мапперы
            val matches = allGames.map { gameResponse ->
                gameResponse.toDataModel()
            }

            // 5. Возвращаем результат
            emit(Resource.Success(matches))
            return@flow

        } catch (exception: IOException) {
            emit(
                Resource.Error(
                    message = "Connection Lost"
                )
            )
            return@flow
        } catch (exception: HttpException) {
            exception.response()?.errorBody()?.close()
            emit(
                Resource.Error(
                    message = exception.message()
                )
            )
            return@flow
        } catch (exception: Exception) {
            emit(
                Resource.Error(
                    message = "Error: ${exception.message}"
                )
            )
            return@flow
        }
    }

    /**
     * Получить Baseball игры через API-Baseball v1.0.9
     *
     * Загружает игры на сегодня и завтра, объединяет их и конвертирует в DataModel
     * Обрабатывает ошибки сети и HTTP exceptions
     */
    override fun getBaseballMatches(): Flow<Resource<List<DataModel>>> = flow {
        emit(Resource.Loading())

        try {
            // 1. Получаем игры на сегодня
            val todayDate = getTodayDate()
            val todayGames = apiBaseballApi.getGamesByDate(todayDate)

            // 2. Получаем игры на завтра
            val tomorrowDate = getTomorrowDate()
            val tomorrowGames = apiBaseballApi.getGamesByDate(tomorrowDate)

            // 3. Объединяем все игры
            val allGames = buildList {
                addAll(todayGames.response)
                addAll(tomorrowGames.response)
            }

            // 4. Конвертируем в DataModel через мапперы
            val matches = allGames.map { gameResponse ->
                gameResponse.toDataModel()
            }

            // 5. Возвращаем результат
            emit(Resource.Success(matches))
            return@flow

        } catch (exception: IOException) {
            emit(
                Resource.Error(
                    message = "Connection Lost"
                )
            )
            return@flow
        } catch (exception: HttpException) {
            exception.response()?.errorBody()?.close()
            emit(
                Resource.Error(
                    message = exception.message()
                )
            )
            return@flow
        } catch (exception: Exception) {
            emit(
                Resource.Error(
                    message = "Error: ${exception.message}"
                )
            )
            return@flow
        }
    }

    /**
     * Проверяет наличие ошибок в ответе API
     * errors может быть: null, [], ["error"], {"key": "value"}
     */
    private fun hasApiErrors(errors: Any?): Boolean {
        return when (errors) {
            null -> false
            is List<*> -> errors.isNotEmpty()
            is Map<*, *> -> errors.isNotEmpty()
            else -> true
        }
    }

    /**
     * Форматирует ошибки API для отображения пользователю
     */
    private fun formatApiError(errors: Any?): String {
        return when (errors) {
            is List<*> -> errors.joinToString(", ")
            is Map<*, *> -> errors.entries.joinToString(", ") { "${it.key}: ${it.value}" }
            else -> errors.toString()
        }
    }

    /**
     * Получить дату послезавтра в формате YYYY-MM-DD
     */
    private fun getDayAfterTomorrowDate(): String {
        val formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")
        return java.time.LocalDate.now().plusDays(2).format(formatter)
    }

    /**
     * Получить Volleyball матчи через API-Volleyball v1.0.1
     *
     * Загружает матчи на сегодня и завтра, объединяет их и конвертирует в DataModel
     * Обрабатывает ошибки сети и HTTP exceptions
     */
    override fun getVolleyballMatches(): Flow<Resource<List<DataModel>>> = flow {
        emit(Resource.Loading())

        try {
            // 1. Получаем игры на сегодня
            val todayDate = getTodayDate()
            val todayGames = apiVolleyballApi.getGamesByDate(todayDate)

            // 2. Получаем игры на завтра
            val tomorrowDate = getTomorrowDate()
            val tomorrowGames = apiVolleyballApi.getGamesByDate(tomorrowDate)

            // 3. Объединяем все игры
            val allGames = buildList {
                addAll(todayGames.response)
                addAll(tomorrowGames.response)
            }

            // 4. Конвертируем в DataModel через мапперы
            val matches = allGames.map { gameResponse ->
                gameResponse.toDataModel()
            }

            // 5. Возвращаем результат
            emit(Resource.Success(matches))
            return@flow

        } catch (exception: IOException) {
            emit(
                Resource.Error(
                    message = "Connection Lost"
                )
            )
            return@flow
        } catch (exception: HttpException) {
            exception.response()?.errorBody()?.close()
            emit(
                Resource.Error(
                    message = exception.message()
                )
            )
            return@flow
        } catch (exception: Exception) {
            emit(
                Resource.Error(
                    message = "Error: ${exception.message}"
                )
            )
            return@flow
        }
    }

    override fun getStandings(): Flow<Resource<List<StandingsModel>>> = flow {
        emit(Resource.Loading())

        try {
            // Используем mock данные если API недоступен
            val response = if (Constants.USE_MOCK_DATA) {
                MockDataSource.getMockStandings()
            } else {
                livescoreApi.geStandings()
            }
            val allStandings = response.data.standings.map { it.toEntity() }
            emit(Resource.Success(allStandings))
            return@flow
        } catch (exception: IOException) {
            emit(
                Resource.Error(
                    message = "Connection Lost"
                )
            )
            return@flow
        } catch (exception: HttpException) {
            exception.response()?.errorBody()?.close()
            emit(
                Resource.Error(
                    message = exception.message()
                )
            )
            return@flow
        }
    }

    override fun getMatchDetails(id: String): Flow<Resource<MatchDetailsModel>> = flow {
        emit(Resource.Loading())

//        val getMatchDetailsFromDb = matchDetailsDao.getMatchDetails().toDomain()
//        emit(Resource.Loading(data = getMatchDetailsFromDb))

        try {
            // Используем mock данные если API недоступен
            val apiResponse = if (Constants.USE_MOCK_DATA) {
                MockDataSource.getMockMatchDetails(id)
            } else {
                livescoreApi.getMatchDetails(id)
            }
//            matchesDao.deleteMatches()
//            matchesDao.insertMatches(apiResponse.data.map { it.toEntity() })
            val allMatches = apiResponse.data.toEntity()
            emit(Resource.Success(allMatches))
            return@flow
        } catch (exception: IOException) {
            emit(
                Resource.Error(
                    message = "Connection Lost"
                )
            )
            return@flow
        } catch (exception: HttpException) {
            exception.response()?.errorBody()?.close()
            emit(
                Resource.Error(
                    message = exception.message()
                )
            )
            return@flow
        }
    }

    // used to get the match odds
    override fun getOdds(id: String): Flow<Resource<OddsModel>> = flow {
        emit(Resource.Loading())

        try {
            // Используем mock данные если API недоступен
            val response = if (Constants.USE_MOCK_DATA) {
                MockDataSource.getMockOdds(id)
            } else {
                livescoreApi.getOdds(id)
            }
            val allStandings = response.data.toEntity()
            emit(Resource.Success(allStandings))
            return@flow
        } catch (exception: IOException) {
            emit(
                Resource.Error(
                    message = "Connection Lost"
                )
            )
            return@flow
        } catch (exception: HttpException) {
            exception.response()?.errorBody()?.close()
            emit(
                Resource.Error(
                    message = exception.message()
                )
            )
            return@flow
        }
    }

    override fun getScorers(): Flow<Resource<List<ScorersModel>>> = flow {
        emit(Resource.Loading())

        try {
            // Используем mock данные если API недоступен
            val response = if (Constants.USE_MOCK_DATA) {
                MockDataSource.getMockScorers()
            } else {
                livescoreApi.getScorers()
            }
            val allScorers = response.data.map { it.toEntity() }
            emit(Resource.Success(allScorers))
            return@flow
        } catch (exception: IOException) {
            emit(
                Resource.Error(
                    message = "Connection Lost"
                )
            )
            return@flow
        } catch (exception: HttpException) {
            exception.response()?.errorBody()?.close()
            emit(
                Resource.Error(
                    message = exception.message()
                )
            )
            return@flow
        }
    }

    /**
     * Получить детальную информацию о матче с учётом типа спорта
     *
     * Реализация интерфейса MatchesRepository.getMatchDetailsWithSport
     *
     * Для SOCCER использует API-Football v3 с тремя параллельными запросами:
     * - /fixtures/statistics - статистика матча
     * - /fixtures/events - события матча
     * - /fixtures/lineups - составы команд
     *
     * Для других видов спорта использует старый API (livescoreApi)
     *
     * @param id ID матча
     * @param sportType Тип спорта (SOCCER, BASKETBALL, HOCKEY, BASEBALL, VOLLEYBALL)
     * @return Flow с результатом загрузки
     */
    override fun getMatchDetailsWithSport(
        id: String,
        sportType: SportType
    ): Flow<Resource<MatchDetailsModel>> = flow {
        emit(Resource.Loading())

        try {
            when (sportType) {
                SportType.SOCCER -> {
                    // === Используем API-Football v3 для Soccer ===

                    val fixtureId = id.toIntOrNull() ?: throw IllegalArgumentException("Invalid fixture ID: $id")

                    // Выполняем три параллельных запроса для оптимизации производительности
                    // Используем coroutineScope для структурированного параллелизма
                    val (statisticsResponse, eventsResponse, lineupsResponse) = coroutineScope {
                        val statisticsDeferred = async(Dispatchers.IO) {
                            try {
                                apiFootballApi.getFixtureStatistics(fixtureId)
                            } catch (e: Exception) {
                                null // Статистика может быть недоступна для некоторых матчей
                            }
                        }

                        val eventsDeferred = async(Dispatchers.IO) {
                            try {
                                apiFootballApi.getFixtureEvents(fixtureId)
                            } catch (e: Exception) {
                                null // События могут быть недоступны
                            }
                        }

                        val lineupsDeferred = async(Dispatchers.IO) {
                            try {
                                apiFootballApi.getFixtureLineups(fixtureId)
                            } catch (e: Exception) {
                                null // Составы могут быть недоступны (особенно до начала матча)
                            }
                        }

                        // Ожидаем завершения всех запросов и возвращаем результаты
                        Triple(
                            statisticsDeferred.await(),
                            eventsDeferred.await(),
                            lineupsDeferred.await()
                        )
                    }

                    // Конвертируем ответы в доменные модели через мапперы
                    val matchStatistics = statisticsResponse?.toMatchStatistics() ?: emptyList<MatchStatistic>()
                    val matchEvents = eventsResponse?.toMatchEvents() ?: emptyList<MatchEvent>()
                    val lineups = lineupsResponse?.toLineups() ?: emptyList<Lineup>()

                    // Получаем базовую информацию о матче из существующего метода
                    // Это даст нам информацию о командах, счёте, времени и т.д.
                    // В идеале нужно сделать ещё один запрос к /fixtures?id={fixtureId}
                    // но для упрощения используем существующий метод
                    val baseMatchDetails = try {
                        // Пытаемся получить базовую информацию из старого API
                        // Если не получится, создадим минимальную структуру
                        val response = if (Constants.USE_MOCK_DATA) {
                            MockDataSource.getMockMatchDetails(id)
                        } else {
                            livescoreApi.getMatchDetails(id)
                        }
                        response.data.toEntity()
                    } catch (e: Exception) {
                        // Если базовая информация недоступна, возвращаем null
                        // В UI нужно будет обработать этот случай
                        null
                    }

                    // Объединяем базовую информацию с детальными данными из API-Football v3
                    val matchDetails = if (baseMatchDetails != null) {
                        baseMatchDetails.copy(
                            match_statistics = matchStatistics,
                            match_events = matchEvents,
                            lineups = lineups
                        )
                    } else {
                        // Если базовая информация недоступна, создаём минимальную структуру
                        // с детальными данными
                        MatchDetailsModel(
                            match_id = fixtureId,
                            match_statistics = matchStatistics,
                            match_events = matchEvents,
                            lineups = lineups,
                            home_team = null,
                            away_team = null,
                            stats = null,
                            status = null,
                            status_code = null,
                            match_start = null,
                            match_start_iso = null,
                            minute = null,
                            league_id = null,
                            season_id = null,
                            round = null,
                            stage = null,
                            venue = null,
                            group = null,
                            referee_id = null
                        )
                    }

                    emit(Resource.Success(matchDetails))
                    return@flow
                }

                // Для остальных видов спорта используем старый API
                SportType.BASKETBALL,
                SportType.HOCKEY,
                SportType.BASEBALL,
                SportType.VOLLEYBALL -> {
                    // Используем существующий метод для старого API
                    val apiResponse = if (Constants.USE_MOCK_DATA) {
                        MockDataSource.getMockMatchDetails(id)
                    } else {
                        livescoreApi.getMatchDetails(id)
                    }
                    val matchDetails = apiResponse.data.toEntity()
                    emit(Resource.Success(matchDetails))
                    return@flow
                }
            }
        } catch (exception: IOException) {
            emit(
                Resource.Error(
                    message = "Connection Lost"
                )
            )
            return@flow
        } catch (exception: HttpException) {
            exception.response()?.errorBody()?.close()
            emit(
                Resource.Error(
                    message = exception.message()
                )
            )
            return@flow
        } catch (exception: Exception) {
            emit(
                Resource.Error(
                    message = "Error: ${exception.message}"
                )
            )
            return@flow
        }
    }
}

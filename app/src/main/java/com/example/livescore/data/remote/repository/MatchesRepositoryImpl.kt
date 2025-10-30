package com.example.livescore.data.remote.repository

import com.example.livescore.data.local.dao.MatchDetailsDao
import com.example.livescore.data.local.dao.MatchesDao
import com.example.livescore.data.remote.MockDataSource
import com.example.livescore.data.remote.mappers.toDomain
import com.example.livescore.data.remote.mappers.toEntity
import com.example.livescore.data.remote.mappers.toDataModel
import com.example.livescore.data.remote.mappers.toMatchStatistics
import com.example.livescore.data.remote.mappers.toMatchEvents
import com.example.livescore.data.remote.mappers.toLineups
import com.example.livescore.data.remote.mappers.toMatchDetailsModel  // Soccer, Baseball & Basketball mappers
import com.example.livescore.data.remote.mappers.toVolleyballStandingModels
import com.example.livescore.data.remote.mappers.toVolleyballTeamStatsModel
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
    private val matchesDao: MatchesDao,
    private val matchDetailsDao: MatchDetailsDao,
    private val apiFootballApi: com.example.livescore.data.remote.api.ApiFootballApi,
    private val apiBasketballApi: com.example.livescore.data.remote.api.ApiBasketballApi,
    private val apiHockeyApi: com.example.livescore.data.remote.api.ApiHockeyApi,
    private val apiBaseballApi: com.example.livescore.data.remote.api.ApiBaseballApi,
    private val apiVolleyballApi: com.example.livescore.data.remote.api.ApiVolleyballApi
) : MatchesRepository {
    /**
     * Получить матчи ВСЕХ видов спорта (Football, Basketball, Hockey, Baseball, Volleyball)
     *
     * Загружает матчи параллельно из всех API, объединяет результаты.
     * Если один вид спорта не загрузился - всё равно возвращает остальные.
     *
     * @return Flow<Resource<List<DataModel>>> - объединённый список матчей всех видов спорта
     */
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

            // === Загружаем ВСЕ виды спорта параллельно ===
            coroutineScope {
                val todayDate = getTodayDate()
                val tomorrowDate = getTomorrowDate()

                // Параллельная загрузка всех видов спорта
                val footballDeferred = async {
                    try {
                        val liveFixtures = apiFootballApi.getLiveFixtures()
                        val todayFixtures = apiFootballApi.getFixturesByDate(todayDate)
                        val tomorrowFixtures = apiFootballApi.getFixturesByDate(tomorrowDate)

                        buildList {
                            addAll(liveFixtures.response.map { it.toDataModel() })
                            addAll(todayFixtures.response.map { it.toDataModel() })
                            addAll(tomorrowFixtures.response.map { it.toDataModel() })
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("MatchesRepo", "Football loading error: ${e.message}")
                        emptyList<DataModel>()
                    }
                }

                val basketballDeferred = async {
                    try {
                        val todayGames = apiBasketballApi.getGamesByDate(todayDate)
                        val tomorrowGames = apiBasketballApi.getGamesByDate(tomorrowDate)

                        buildList {
                            addAll(todayGames.response.map { it.toDataModel() })
                            addAll(tomorrowGames.response.map { it.toDataModel() })
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("MatchesRepo", "Basketball loading error: ${e.message}")
                        emptyList<DataModel>()
                    }
                }

                val hockeyDeferred = async {
                    try {
                        val todayGames = apiHockeyApi.getGamesByDate(todayDate)
                        val tomorrowGames = apiHockeyApi.getGamesByDate(tomorrowDate)

                        buildList {
                            addAll(todayGames.response.map { it.toDataModel() })
                            addAll(tomorrowGames.response.map { it.toDataModel() })
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("MatchesRepo", "Hockey loading error: ${e.message}")
                        emptyList<DataModel>()
                    }
                }

                val baseballDeferred = async {
                    try {
                        val todayGames = apiBaseballApi.getGamesByDate(todayDate)
                        val tomorrowGames = apiBaseballApi.getGamesByDate(tomorrowDate)

                        buildList {
                            addAll(todayGames.response.map { it.toDataModel() })
                            addAll(tomorrowGames.response.map { it.toDataModel() })
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("MatchesRepo", "Baseball loading error: ${e.message}")
                        emptyList<DataModel>()
                    }
                }

                val volleyballDeferred = async {
                    try {
                        val todayGames = apiVolleyballApi.getGamesByDate(todayDate)
                        val tomorrowGames = apiVolleyballApi.getGamesByDate(tomorrowDate)

                        buildList {
                            addAll(todayGames.response.map { it.toDataModel() })
                            addAll(tomorrowGames.response.map { it.toDataModel() })
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("MatchesRepo", "Volleyball loading error: ${e.message}")
                        emptyList<DataModel>()
                    }
                }

                // Ждём завершения всех запросов
                val footballMatches = footballDeferred.await()
                val basketballMatches = basketballDeferred.await()
                val hockeyMatches = hockeyDeferred.await()
                val baseballMatches = baseballDeferred.await()
                val volleyballMatches = volleyballDeferred.await()

                // Объединяем все матчи
                val allMatches = buildList {
                    addAll(footballMatches)
                    addAll(basketballMatches)
                    addAll(hockeyMatches)
                    addAll(baseballMatches)
                    addAll(volleyballMatches)
                }

                android.util.Log.d("MatchesRepo", "Total matches loaded: ${allMatches.size} " +
                        "(Football: ${footballMatches.size}, Basketball: ${basketballMatches.size}, " +
                        "Hockey: ${hockeyMatches.size}, Baseball: ${baseballMatches.size}, " +
                        "Volleyball: ${volleyballMatches.size})")

                // Если хотя бы один вид спорта загрузился - возвращаем данные
                if (allMatches.isNotEmpty()) {
                    emit(Resource.Success(allMatches))
                } else {
                    emit(Resource.Error("All sports APIs failed to load", data = getMatchesFromDb))
                }
            }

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

    /**
     * Получить турнирную таблицу
     *
     * ВАЖНО: Используются только mock данные, т.к. ни один из sport-specific API
     * не используется для standings в текущей реализации. livescoreApi удалён
     */
    override fun getStandings(): Flow<Resource<List<StandingsModel>>> = flow {
        emit(Resource.Loading())

        try {
            // Всегда используем mock данные, т.к. livescoreApi удалён
            val response = MockDataSource.getMockStandings()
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

    /**
     * Получить детальную информацию о матче (устаревший метод)
     *
     * DEPRECATED: Используйте getMatchDetailsWithSport(id, sportType) вместо этого метода
     *
     * Этот метод оставлен для обратной совместимости и всегда возвращает mock данные
     */
    override fun getMatchDetails(id: String): Flow<Resource<MatchDetailsModel>> = flow {
        emit(Resource.Loading())

        try {
            // Всегда используем mock данные, т.к. livescoreApi удалён
            val apiResponse = MockDataSource.getMockMatchDetails(id)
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

    /**
     * Получить коэффициенты ставок для матча
     *
     * ВАЖНО: Используются только mock данные, т.к. ни один из sport-specific API
     * не поддерживает получение коэффициентов. livescoreApi удалён
     */
    override fun getOdds(id: String): Flow<Resource<OddsModel>> = flow {
        emit(Resource.Loading())

        try {
            // Всегда используем mock данные, т.к. API для odds отсутствует
            val response = MockDataSource.getMockOdds(id)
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

    /**
     * Получить список лучших бомбардиров
     *
     * ВАЖНО: Используются только mock данные, т.к. ни один из sport-specific API
     * не поддерживает получение списка бомбардиров. livescoreApi удалён
     */
    override fun getScorers(): Flow<Resource<List<ScorersModel>>> = flow {
        emit(Resource.Loading())

        try {
            // Всегда используем mock данные, т.к. API для scorers отсутствует
            val response = MockDataSource.getMockScorers()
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

                    // Получаем базовую информацию о матче из API-Football v3
                    // Используем endpoint /fixtures?id={id} для получения:
                    // - team_id домашней и гостевой команды (критично для отображения событий!)
                    // - статуса матча, счёта, времени
                    // - информации о турнире и стадионе
                    val fixtureResponse = try {
                        apiFootballApi.getFixture(fixtureId)
                    } catch (e: Exception) {
                        // Если не удалось получить базовую информацию, возвращаем ошибку
                        // т.к. без team_id события не отобразятся корректно
                        emit(
                            Resource.Error(
                                message = "Failed to load match details: ${e.message}"
                            )
                        )
                        return@flow
                    }

                    // Проверяем, что response содержит данные о матче
                    if (fixtureResponse.response.isEmpty()) {
                        emit(
                            Resource.Error(
                                message = "Match not found (ID: $fixtureId)"
                            )
                        )
                        return@flow
                    }

                    // Преобразуем FixtureResponse в MatchDetailsModel с детальными данными
                    val matchDetails = fixtureResponse.response[0].toMatchDetailsModel(
                        matchStatistics = matchStatistics,
                        matchEvents = matchEvents,
                        lineups = lineups
                    )

                    emit(Resource.Success(matchDetails))
                    return@flow
                }

                SportType.BASEBALL -> {
                    // === Используем API-Baseball v1 для Baseball ===

                    val gameId = id.toIntOrNull() ?: throw IllegalArgumentException("Invalid game ID: $id")

                    // Получаем детальную информацию об игре через эндпоинт /games?id={id}
                    val gameResponse = try {
                        apiBaseballApi.getGameById(gameId)
                    } catch (e: Exception) {
                        emit(
                            Resource.Error(
                                message = "Failed to load Baseball game details: ${e.message}"
                            )
                        )
                        return@flow
                    }

                    // Проверяем, что response содержит данные об игре
                    if (gameResponse.response.isEmpty()) {
                        emit(
                            Resource.Error(
                                message = "Baseball game not found (ID: $gameId)"
                            )
                        )
                        return@flow
                    }

                    // Преобразуем GameResponse в MatchDetailsModel через маппер
                    val game = gameResponse.response[0]
                    val matchDetails = game.toMatchDetailsModel()

                    emit(Resource.Success(matchDetails))
                    return@flow
                }

                SportType.BASKETBALL -> {
                    // === Используем API-Basketball v1 для Basketball ===

                    val gameId = id.toIntOrNull() ?: throw IllegalArgumentException("Invalid game ID: $id")

                    // Получаем детальную информацию об игре через эндпоинт /games?id={id}
                    val gameResponse = try {
                        apiBasketballApi.getGameById(gameId)
                    } catch (e: Exception) {
                        emit(
                            Resource.Error(
                                message = "Failed to load Basketball game details: ${e.message}"
                            )
                        )
                        return@flow
                    }

                    // Проверяем, что response содержит данные об игре
                    if (gameResponse.response.isEmpty()) {
                        emit(
                            Resource.Error(
                                message = "Basketball game not found (ID: $gameId)"
                            )
                        )
                        return@flow
                    }

                    // Преобразуем GameResponse в MatchDetailsModel через маппер
                    val game = gameResponse.response[0]
                    val matchDetails = game.toMatchDetailsModel()

                    emit(Resource.Success(matchDetails))
                    return@flow
                }

                // ===== HOCKEY =====
                // Используем реальный Hockey API (API-Hockey v1)
                SportType.HOCKEY -> {
                    // Преобразуем string ID в integer для Hockey API
                    val gameId = id.toIntOrNull() ?: throw IllegalArgumentException("Invalid game ID: $id")

                    // Вызываем Hockey API для получения детальной информации об игре
                    val gameResponse = try {
                        apiHockeyApi.getGameById(gameId)
                    } catch (e: Exception) {
                        emit(
                            Resource.Error(
                                message = "Failed to load Hockey game details: ${e.message}"
                            )
                        )
                        return@flow
                    }

                    // Проверяем, что response содержит данные об игре
                    if (gameResponse.response.isEmpty()) {
                        emit(
                            Resource.Error(
                                message = "Hockey game not found (ID: $gameId)"
                            )
                        )
                        return@flow
                    }

                    // Преобразуем GameResponse в MatchDetailsModel через маппер
                    val game = gameResponse.response[0]
                    val matchDetails = game.toMatchDetailsModel()

                    emit(Resource.Success(matchDetails))
                    return@flow
                }

                // ===== VOLLEYBALL =====
                // Используем реальный Volleyball API (API-Volleyball v1)
                SportType.VOLLEYBALL -> {
                    // Преобразуем string ID в integer для Volleyball API
                    val gameId = id.toIntOrNull() ?: throw IllegalArgumentException("Invalid game ID: $id")

                    // Вызываем Volleyball API для получения детальной информации об игре
                    val gameResponse = try {
                        apiVolleyballApi.getGameById(gameId)
                    } catch (e: Exception) {
                        emit(
                            Resource.Error(
                                message = "Failed to load Volleyball game details: ${e.message}"
                            )
                        )
                        return@flow
                    }

                    // Проверяем, что response содержит данные об игре
                    if (gameResponse.response.isEmpty()) {
                        emit(
                            Resource.Error(
                                message = "Volleyball game not found (ID: $gameId)"
                            )
                        )
                        return@flow
                    }

                    // Преобразуем GameResponse в MatchDetailsModel через маппер
                    val game: com.example.livescore.data.remote.dto.apivolleyball.GameResponse = gameResponse.response[0]
                    val matchDetails = game.toMatchDetailsModel()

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

    /**
     * Получить историю личных встреч двух команд в волейболе
     */
    override fun getVolleyballHeadToHead(teamId1: Int, teamId2: Int): Flow<Resource<List<DataModel>>> = flow {
        emit(Resource.Loading())

        try {
            val h2hParam = "$teamId1-$teamId2"
            val response = apiVolleyballApi.getHeadToHead(h2hParam)

            if (response.response.isEmpty()) {
                emit(Resource.Error(message = "No H2H data found for teams $teamId1 and $teamId2"))
                return@flow
            }

            val matches = response.response.map { it.toDataModel() }
            emit(Resource.Success(matches))
        } catch (exception: IOException) {
            emit(Resource.Error(message = "Connection Lost"))
        } catch (exception: HttpException) {
            exception.response()?.errorBody()?.close()
            emit(Resource.Error(message = exception.message()))
        } catch (exception: Exception) {
            emit(Resource.Error(message = "Error: ${exception.message}"))
        }
    }

    /**
     * Получить турнирную таблицу волейбольной лиги
     */
    override fun getVolleyballStandings(leagueId: Int, season: String): Flow<Resource<List<VolleyballStandingsGroup>>> = flow {
        emit(Resource.Loading())

        try {
            val response = apiVolleyballApi.getStandings(leagueId, season)

            if (response.response.isEmpty()) {
                emit(Resource.Error(message = "No standings data found for league $leagueId, season $season"))
                return@flow
            }

            // response.response - это List<List<StandingDto>>, где каждый внутренний список - это группа
            val standingsGroups = response.response.map { group ->
                VolleyballStandingsGroup(
                    standings = group.toVolleyballStandingModels()
                )
            }

            emit(Resource.Success(standingsGroups))
        } catch (exception: IOException) {
            emit(Resource.Error(message = "Connection Lost"))
        } catch (exception: HttpException) {
            exception.response()?.errorBody()?.close()
            emit(Resource.Error(message = exception.message()))
        } catch (exception: Exception) {
            emit(Resource.Error(message = "Error: ${exception.message}"))
        }
    }

    /**
     * Получить статистику команды в волейбольной лиге за сезон
     */
    override fun getVolleyballTeamStats(leagueId: Int, season: String, teamId: Int): Flow<Resource<VolleyballTeamStatsModel>> = flow {
        emit(Resource.Loading())

        try {
            val response = apiVolleyballApi.getTeamStatistics(leagueId, season, teamId)

            if (response.response.isEmpty()) {
                emit(Resource.Error(message = "No team statistics found for team $teamId in league $leagueId, season $season"))
                return@flow
            }

            // API возвращает массив, берём первый элемент
            val teamStats = response.response.first().toVolleyballTeamStatsModel()
            emit(Resource.Success(teamStats))
        } catch (exception: IOException) {
            emit(Resource.Error(message = "Connection Lost"))
        } catch (exception: HttpException) {
            exception.response()?.errorBody()?.close()
            emit(Resource.Error(message = exception.message()))
        } catch (exception: Exception) {
            emit(Resource.Error(message = "Error: ${exception.message}"))
        }
    }
}

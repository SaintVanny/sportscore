package com.example.livescore.data.remote.repository

import com.example.livescore.data.local.dao.MatchDetailsDao
import com.example.livescore.data.local.dao.MatchesDao
import com.example.livescore.data.remote.api.LivescoreApi
import com.example.livescore.data.remote.MockDataSource
import com.example.livescore.data.remote.mappers.toDomain
import com.example.livescore.data.remote.mappers.toEntity
import com.example.livescore.data.remote.mappers.toDataModel
import com.example.livescore.domain.models.*
import com.example.livescore.domain.repository.MatchesRepository
import com.example.livescore.util.Constants
import com.example.livescore.util.Resource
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
    private val apiMmaApi: com.example.livescore.data.remote.api.ApiMmaApi,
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
     * Получить MMA бои через API-MMA v1.4.7
     *
     * Загружает бои на сегодня, завтра и послезавтра (т.к. MMA мероприятия редкие),
     * объединяет их и конвертирует в DataModel
     * Обрабатывает ошибки сети и HTTP exceptions
     */
    override fun getMmaMatches(): Flow<Resource<List<DataModel>>> = flow {
        emit(Resource.Loading())

        try {
            // 1. Получаем бои на сегодня
            val todayDate = getTodayDate()
            val todayFights = apiMmaApi.getFightsByDate(todayDate)

            // Проверяем на ошибки API (errors != null и не пустой массив)
            if (hasApiErrors(todayFights.errors)) {
                emit(Resource.Error(message = "MMA API Error: ${formatApiError(todayFights.errors)}"))
                return@flow
            }

            // 2. Получаем бои на завтра
            val tomorrowDate = getTomorrowDate()
            val tomorrowFights = apiMmaApi.getFightsByDate(tomorrowDate)

            if (hasApiErrors(tomorrowFights.errors)) {
                emit(Resource.Error(message = "MMA API Error: ${formatApiError(tomorrowFights.errors)}"))
                return@flow
            }

            // 3. Получаем бои на послезавтра (MMA мероприятия редкие, нужно больше дат)
            val dayAfterTomorrowDate = getDayAfterTomorrowDate()
            val dayAfterTomorrowFights = apiMmaApi.getFightsByDate(dayAfterTomorrowDate)

            if (hasApiErrors(dayAfterTomorrowFights.errors)) {
                emit(Resource.Error(message = "MMA API Error: ${formatApiError(dayAfterTomorrowFights.errors)}"))
                return@flow
            }

            // 4. Объединяем все бои
            val allFights = buildList {
                addAll(todayFights.response)
                addAll(tomorrowFights.response)
                addAll(dayAfterTomorrowFights.response)
            }

            // 5. Конвертируем в DataModel через мапперы
            val matches = allFights.map { fightResponse ->
                fightResponse.toDataModel()
            }

            // 6. Возвращаем результат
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
}

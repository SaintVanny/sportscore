package com.example.livescore.data.remote.repository

import com.example.livescore.data.local.dao.MatchDetailsDao
import com.example.livescore.data.local.dao.MatchesDao
import com.example.livescore.data.remote.api.LivescoreApi
import com.example.livescore.data.remote.MockDataSource
import com.example.livescore.data.remote.mappers.toDomain
import com.example.livescore.data.remote.mappers.toEntity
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
    private val matchDetailsDao: MatchDetailsDao
) : MatchesRepository {
    override fun getMatches(): Flow<Resource<List<DataModel>>> = flow {
        emit(Resource.Loading())

        val getMatchesFromDb = matchesDao.getMatches().map { it.toDomain() }
        emit(Resource.Loading(data = getMatchesFromDb))

        try {
            // Используем mock данные если API недоступен
            val apiResponse = if (Constants.USE_MOCK_DATA) {
                MockDataSource.getMockMatches()
            } else {
                livescoreApi.getMatches()
            }
//            matchesDao.deleteMatches()
//            matchesDao.insertMatches(apiResponse.data.map { it.toEntity() })
            val allMatches = apiResponse.data.map { it.toEntity() }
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

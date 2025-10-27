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
}

package com.example.livescore.domain.use_cases

import com.example.livescore.domain.models.VolleyballTeamStatsModel
import com.example.livescore.domain.repository.MatchesRepository
import com.example.livescore.util.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use Case для получения статистики команды в волейбольной лиге
 *
 * Возвращает детальную статистику команды в конкретной лиге/сезоне
 */
class GetVolleyballTeamStatsUseCase @Inject constructor(
    private val repository: MatchesRepository
) {
    /**
     * Получить статистику команды
     *
     * @param leagueId ID лиги
     * @param season Сезон (формат "2021")
     * @param teamId ID команды
     * @return Flow со статистикой команды
     */
    operator fun invoke(leagueId: Int, season: String, teamId: Int): Flow<Resource<VolleyballTeamStatsModel>> {
        return repository.getVolleyballTeamStats(leagueId, season, teamId)
    }
}

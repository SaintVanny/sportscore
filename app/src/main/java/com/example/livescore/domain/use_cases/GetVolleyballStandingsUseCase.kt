package com.example.livescore.domain.use_cases

import com.example.livescore.domain.models.VolleyballStandingsGroup
import com.example.livescore.domain.repository.MatchesRepository
import com.example.livescore.util.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use Case для получения турнирной таблицы волейбольной лиги
 *
 * Возвращает турнирную таблицу с позициями команд в лиге
 */
class GetVolleyballStandingsUseCase @Inject constructor(
    private val repository: MatchesRepository
) {
    /**
     * Получить турнирную таблицу
     *
     * @param leagueId ID лиги
     * @param season Сезон (формат "2021")
     * @return Flow с турнирной таблицей (может содержать несколько групп)
     */
    operator fun invoke(leagueId: Int, season: String): Flow<Resource<List<VolleyballStandingsGroup>>> {
        return repository.getVolleyballStandings(leagueId, season)
    }
}

package com.example.livescore.domain.use_cases

import com.example.livescore.domain.models.DataModel
import com.example.livescore.domain.repository.MatchesRepository
import com.example.livescore.util.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use Case для получения истории личных встреч двух команд в волейболе (H2H)
 *
 * Возвращает список предыдущих матчей между двумя командами
 */
class GetVolleyballH2HUseCase @Inject constructor(
    private val repository: MatchesRepository
) {
    /**
     * Получить историю встреч двух команд
     *
     * @param teamId1 ID первой команды
     * @param teamId2 ID второй команды
     * @return Flow с списком матчей
     */
    operator fun invoke(teamId1: Int, teamId2: Int): Flow<Resource<List<DataModel>>> {
        return repository.getVolleyballHeadToHead(teamId1, teamId2)
    }
}

package com.example.livescore.domain.use_cases

import com.example.livescore.domain.models.MatchDetailsModel
import com.example.livescore.domain.models.SportType
import com.example.livescore.domain.repository.MatchesRepository
import com.example.livescore.util.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use Case для получения детальной информации о матче
 *
 * Предоставляет два метода:
 * 1. invoke(id) - использует старый API (для обратной совместимости)
 * 2. invoke(id, sportType) - использует API с учётом типа спорта (новый метод)
 */
class GetMatchDetailsUseCase @Inject constructor(
    private val repository: MatchesRepository
) {
    /**
     * Получить детали матча через старый API
     *
     * Этот метод сохранён для обратной совместимости
     *
     * @param id ID матча
     * @return Flow с результатом загрузки
     */
    operator fun invoke(id: String): Flow<Resource<MatchDetailsModel>> {
        return repository.getMatchDetails(id)
    }

    /**
     * Получить детали матча с учётом типа спорта
     *
     * Рекомендуемый метод для использования, т.к. выбирает правильный API
     * в зависимости от типа спорта:
     * - SOCCER: использует API-Football v3 с детальными данными
     * - Остальные виды спорта: используют старый API
     *
     * @param id ID матча
     * @param sportType Тип спорта для определения источника данных
     * @return Flow с результатом загрузки
     */
    operator fun invoke(id: String, sportType: SportType): Flow<Resource<MatchDetailsModel>> {
        return repository.getMatchDetailsWithSport(id, sportType)
    }
}

package com.example.livescore.domain.use_cases

import com.example.livescore.data.local.entity.FavouriteTournamentsEntity
import com.example.livescore.domain.repository.FavouritesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use Case для получения всех избранных турниров
 * Возвращает Flow для реактивного обновления UI при изменениях в БД
 */
class GetAllFavouriteTournamentsUseCase @Inject constructor(
    private val repository: FavouritesRepository
) {
    /**
     * Получить все избранные турниры как Flow
     * @return Flow<List<FavouriteTournamentsEntity>> - поток избранных турниров
     */
    operator fun invoke(): Flow<List<FavouriteTournamentsEntity>> {
        return repository.getAllFavouriteTournaments()
    }
}

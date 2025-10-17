package com.example.livescore.domain.use_cases

import com.example.livescore.data.local.entity.FavouriteTeamsEntity
import com.example.livescore.domain.repository.FavouritesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use Case для получения всех избранных команд
 * Возвращает Flow для реактивного обновления UI при изменениях в БД
 */
class GetAllFavouriteTeamsUseCase @Inject constructor(
    private val repository: FavouritesRepository
) {
    /**
     * Получить все избранные команды как Flow
     * @return Flow<List<FavouriteTeamsEntity>> - поток избранных команд
     */
    operator fun invoke(): Flow<List<FavouriteTeamsEntity>> {
        return repository.getAllFavouriteTeams()
    }
}

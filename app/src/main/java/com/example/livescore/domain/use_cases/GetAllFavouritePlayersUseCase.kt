package com.example.livescore.domain.use_cases

import com.example.livescore.data.local.entity.FavouritePlayersEntity
import com.example.livescore.domain.repository.FavouritesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use Case для получения всех избранных игроков
 * Возвращает Flow для реактивного обновления UI при изменениях в БД
 */
class GetAllFavouritePlayersUseCase @Inject constructor(
    private val repository: FavouritesRepository
) {
    /**
     * Получить всех избранных игроков как Flow
     * @return Flow<List<FavouritePlayersEntity>> - поток избранных игроков
     */
    operator fun invoke(): Flow<List<FavouritePlayersEntity>> {
        return repository.getAllFavouritePlayers()
    }
}

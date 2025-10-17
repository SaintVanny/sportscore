package com.example.livescore.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.livescore.data.local.entity.FavouritePlayersEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO для работы с избранными игроками
 * Предоставляет методы для добавления, удаления и проверки игроков в избранном
 */
@Dao
interface FavouritePlayersDao {

    /**
     * Добавить игрока в избранное
     * При конфликте (игрок уже существует) - заменить
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(player: FavouritePlayersEntity)

    /**
     * Удалить игрока из избранного по ID
     */
    @Query("DELETE FROM favourite_players WHERE playerId = :playerId")
    suspend fun delete(playerId: Int)

    /**
     * Проверить, находится ли игрок в избранном
     * @return true если игрок в избранном, false если нет
     */
    @Query("SELECT EXISTS(SELECT 1 FROM favourite_players WHERE playerId = :playerId)")
    suspend fun isFavourite(playerId: Int): Boolean

    /**
     * Получить всех избранных игроков
     * Возвращает Flow для автоматического обновления UI
     */
    @Query("SELECT * FROM favourite_players ORDER BY addedTimestamp DESC")
    fun getAllFavouritePlayers(): Flow<List<FavouritePlayersEntity>>

    /**
     * Удалить всех избранных игроков (для тестирования/очистки)
     */
    @Query("DELETE FROM favourite_players")
    suspend fun deleteAll()
}

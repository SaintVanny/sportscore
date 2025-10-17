package com.example.livescore.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.livescore.data.local.entity.FavouriteTeamsEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO для работы с избранными командами
 * Предоставляет методы для добавления, удаления и проверки команд в избранном
 */
@Dao
interface FavouriteTeamsDao {

    /**
     * Добавить команду в избранное
     * При конфликте (команда уже существует) - заменить
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(team: FavouriteTeamsEntity)

    /**
     * Удалить команду из избранного по ID
     */
    @Query("DELETE FROM favourite_teams WHERE teamId = :teamId")
    suspend fun delete(teamId: Int)

    /**
     * Проверить, находится ли команда в избранном
     * @return true если команда в избранном, false если нет
     */
    @Query("SELECT EXISTS(SELECT 1 FROM favourite_teams WHERE teamId = :teamId)")
    suspend fun isFavourite(teamId: Int): Boolean

    /**
     * Получить все избранные команды
     * Возвращает Flow для автоматического обновления UI
     */
    @Query("SELECT * FROM favourite_teams ORDER BY addedTimestamp DESC")
    fun getAllFavouriteTeams(): Flow<List<FavouriteTeamsEntity>>

    /**
     * Удалить все избранные команды (для тестирования/очистки)
     */
    @Query("DELETE FROM favourite_teams")
    suspend fun deleteAll()
}

package com.example.livescore.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.livescore.data.local.entity.FavouriteTournamentsEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO для работы с избранными турнирами/лигами
 * Предоставляет методы для добавления, удаления и проверки турниров в избранном
 */
@Dao
interface FavouriteTournamentsDao {

    /**
     * Добавить турнир в избранное
     * При конфликте (турнир уже существует) - заменить
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tournament: FavouriteTournamentsEntity)

    /**
     * Удалить турнир из избранного по ID
     */
    @Query("DELETE FROM favourite_tournaments WHERE leagueId = :leagueId")
    suspend fun delete(leagueId: Int)

    /**
     * Проверить, находится ли турнир в избранном
     * @return true если турнир в избранном, false если нет
     */
    @Query("SELECT EXISTS(SELECT 1 FROM favourite_tournaments WHERE leagueId = :leagueId)")
    suspend fun isFavourite(leagueId: Int): Boolean

    /**
     * Получить все избранные турниры
     * Возвращает Flow для автоматического обновления UI
     */
    @Query("SELECT * FROM favourite_tournaments ORDER BY addedTimestamp DESC")
    fun getAllFavouriteTournaments(): Flow<List<FavouriteTournamentsEntity>>

    /**
     * Удалить все избранные турниры (для тестирования/очистки)
     */
    @Query("DELETE FROM favourite_tournaments")
    suspend fun deleteAll()
}

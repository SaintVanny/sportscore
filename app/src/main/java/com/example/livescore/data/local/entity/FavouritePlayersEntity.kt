package com.example.livescore.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity для хранения избранных игроков в локальной БД
 * Использует player_id как первичный ключ для уникальной идентификации
 */
@Entity(tableName = "favourite_players")
data class FavouritePlayersEntity(
    @PrimaryKey(autoGenerate = false)
    val playerId: Int,
    val playerName: String,
    val teamName: String?,
    val addedTimestamp: Long = System.currentTimeMillis()
)

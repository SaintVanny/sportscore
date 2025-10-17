package com.example.livescore.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity для хранения избранных команд в локальной БД
 * Хранит минимальную информацию для идентификации и отображения команды
 */
@Entity(tableName = "favourite_teams")
data class FavouriteTeamsEntity(
    @PrimaryKey(autoGenerate = false)
    val teamId: Int,
    val teamName: String,
    val logo: String?,
    val addedTimestamp: Long = System.currentTimeMillis()
)

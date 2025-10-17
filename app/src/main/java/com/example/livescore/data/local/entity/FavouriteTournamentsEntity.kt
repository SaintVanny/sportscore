package com.example.livescore.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity для хранения избранных турниров/лиг в локальной БД
 * Хранит league_id для связи с матчами и турнирами
 */
@Entity(tableName = "favourite_tournaments")
data class FavouriteTournamentsEntity(
    @PrimaryKey(autoGenerate = false)
    val leagueId: Int,
    val leagueName: String,
    val addedTimestamp: Long = System.currentTimeMillis()
)

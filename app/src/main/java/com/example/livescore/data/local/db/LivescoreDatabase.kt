package com.example.livescore.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.livescore.data.local.converters.Converters
import com.example.livescore.data.local.dao.FavouritePlayersDao
import com.example.livescore.data.local.dao.FavouriteTeamsDao
import com.example.livescore.data.local.dao.FavouriteTournamentsDao
import com.example.livescore.data.local.dao.MatchDetailsDao
import com.example.livescore.data.local.dao.MatchesDao
import com.example.livescore.data.local.entity.FavouritePlayersEntity
import com.example.livescore.data.local.entity.FavouriteTeamsEntity
import com.example.livescore.data.local.entity.FavouriteTournamentsEntity
import com.example.livescore.data.local.entity.MatchDetailsEntity
import com.example.livescore.data.local.entity.MatchesEntity

@TypeConverters(Converters::class)
@Database(
    entities = [
        MatchesEntity::class,
        MatchDetailsEntity::class,
        FavouriteTeamsEntity::class,
        FavouritePlayersEntity::class,
        FavouriteTournamentsEntity::class
    ],
    version = 22,
    exportSchema = false
)
abstract class LivescoreDatabase : RoomDatabase() {
    abstract fun MatchesDao(): MatchesDao
    abstract fun MatchDetailsDao(): MatchDetailsDao
    abstract fun FavouriteTeamsDao(): FavouriteTeamsDao
    abstract fun FavouritePlayersDao(): FavouritePlayersDao
    abstract fun FavouriteTournamentsDao(): FavouriteTournamentsDao
}

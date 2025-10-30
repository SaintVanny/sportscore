package com.example.livescore.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.livescore.data.remote.dto.matchdetails.AwayTeam
import com.example.livescore.data.remote.dto.matchdetails.Group
import com.example.livescore.data.remote.dto.matchdetails.HomeTeam
import com.example.livescore.data.remote.dto.matchdetails.Lineup
import com.example.livescore.data.remote.dto.matchdetails.MatchEvent
import com.example.livescore.data.remote.dto.matchdetails.MatchStatistic
import com.example.livescore.data.remote.dto.matchdetails.Round
import com.example.livescore.data.remote.dto.matchdetails.Stage
import com.example.livescore.data.remote.dto.matchdetails.Stats
import com.example.livescore.data.remote.dto.matchdetails.Venue

@Entity(tableName = "match_details")
data class MatchDetailsEntity(
    val away_team: AwayTeam,
    val group: Group,
    val home_team: HomeTeam,
    val league_id: Int,
    val lineups: List<Lineup>,
    val match_events: List<MatchEvent>,
    @PrimaryKey(autoGenerate = false)
    val match_id: Int,
    val match_start: String,
    val match_start_iso: String,
    val match_statistics: List<MatchStatistic>,
    val minute: Int,
    val referee_id: String,
    val round: Round,
    val season_id: Int,
    val stage: Stage,
    val stats: Stats,
    val status: String,
    val status_code: Int,
    val venue: Venue
)

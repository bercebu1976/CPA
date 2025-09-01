package com.example.pokerleague.data.model

import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    tableName = "tournament_results",
    primaryKeys = ["tournamentId", "playerId"],
    foreignKeys = [
        ForeignKey(
            entity = Tournament::class,
            parentColumns = ["id"],
            childColumns = ["tournamentId"]
        ),
        ForeignKey(
            entity = Player::class,
            parentColumns = ["id"],
            childColumns = ["playerId"]
        )
    ]
)
data class TournamentResult(
    val tournamentId: Long,
    val playerId: Long,
    val position: Int,
    val points: Int
)

package com.example.pokerleague.data.model

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class TournamentWithResults(
    @Embedded val tournament: Tournament,
    @Relation(
         parentColumn = "id",
         entity = Player::class,
         associateBy = Junction(
            value = TournamentResult::class,
            parentColumn = "tournamentId",
            entityColumn = "playerId"
         )
    )
    val players: List<Player>
)

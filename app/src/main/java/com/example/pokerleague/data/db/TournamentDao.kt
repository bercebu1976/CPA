package com.example.pokerleague.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.pokerleague.data.model.PlayerStandings
import com.example.pokerleague.data.model.Tournament
import com.example.pokerleague.data.model.TournamentResult
import com.example.pokerleague.data.model.TournamentWithResults
import kotlinx.coroutines.flow.Flow

@Dao
interface TournamentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournament(tournament: Tournament): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournamentResults(results: List<TournamentResult>)

    @Transaction
    @Query("SELECT * FROM tournaments ORDER BY date DESC")
    fun getAllTournamentsWithResults(): Flow<List<TournamentWithResults>>

    @Transaction
    @Query("SELECT * FROM tournaments WHERE id = :tournamentId")
    fun getTournamentWithResults(tournamentId: Long): Flow<TournamentWithResults>

    @Query("""
        SELECT p.id as playerId, p.name as playerName, IFNULL(SUM(tr.points), 0) as totalPoints
        FROM players p
        LEFT JOIN tournament_results tr ON p.id = tr.playerId
        GROUP BY p.id, p.name
        ORDER BY totalPoints DESC
    """)
    fun getPlayerStandings(): Flow<List<PlayerStandings>>
}

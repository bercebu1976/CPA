package com.example.pokerleague.data.repository

import com.example.pokerleague.data.db.PlayerDao
import com.example.pokerleague.data.db.TournamentDao
import com.example.pokerleague.data.model.Player
import com.example.pokerleague.data.model.Tournament
import com.example.pokerleague.data.model.TournamentResult
import com.example.pokerleague.data.model.PlayerStandings
import com.example.pokerleague.data.model.TournamentWithResults
import kotlinx.coroutines.flow.Flow

class PokerLeagueRepository(
    private val playerDao: PlayerDao,
    private val tournamentDao: TournamentDao
) {

    // --- Player Functions ---
    fun getAllPlayers(): Flow<List<Player>> = playerDao.getAllPlayers()

    fun getPlayerById(id: Long): Flow<Player> = playerDao.getPlayerById(id)

    suspend fun insertPlayer(player: Player) {
        playerDao.insertPlayer(player)
    }

    suspend fun updatePlayer(player: Player) {
        playerDao.updatePlayer(player)
    }

    suspend fun deletePlayer(player: Player) {
        playerDao.deletePlayer(player)
    }

    // --- Tournament Functions ---
    fun getPlayerStandings(): Flow<List<PlayerStandings>> = tournamentDao.getPlayerStandings()

    fun getAllTournamentsWithResults(): Flow<List<TournamentWithResults>> =
        tournamentDao.getAllTournamentsWithResults()

    fun getTournamentWithResults(tournamentId: Long): Flow<TournamentWithResults> =
        tournamentDao.getTournamentWithResults(tournamentId)

    suspend fun createTournament(tournament: Tournament, results: List<TournamentResult>) {
        val tournamentId = tournamentDao.insertTournament(tournament)
        // Assign the new tournamentId to all results before inserting them
        val resultsWithId = results.map { it.copy(tournamentId = tournamentId) }
        tournamentDao.insertTournamentResults(resultsWithId)
    }
}

package com.example.pokerleague.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pokerleague.data.model.Player
import com.example.pokerleague.data.model.Tournament
import com.example.pokerleague.data.model.TournamentResult
import com.example.pokerleague.data.model.TournamentWithResults
import com.example.pokerleague.data.repository.PokerLeagueRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Date

class TournamentViewModel(private val repository: PokerLeagueRepository) : ViewModel() {

    val allTournaments: StateFlow<List<TournamentWithResults>> = repository.getAllTournamentsWithResults()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allPlayers: StateFlow<List<Player>> = repository.getAllPlayers()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun createTournament(results: Map<Player, Int>) {
        viewModelScope.launch {
            val tournament = Tournament(date = Date())
            val tournamentResults = results.map { (player, position) ->
                TournamentResult(
                    tournamentId = 0, // Será reemplazado por el repositorio
                    playerId = player.id,
                    position = position,
                    points = calculatePoints(position)
                )
            }
            repository.createTournament(tournament, tournamentResults)
        }
    }

    private fun calculatePoints(position: Int): Int {
        return when (position) {
            1 -> 6
            2 -> 5
            3 -> 4
            4, 5 -> 3
            6, 7 -> 2
            8, 9 -> 1
            else -> 0
        }
    }
}

class TournamentViewModelFactory(private val repository: PokerLeagueRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TournamentViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TournamentViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

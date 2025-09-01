package com.example.pokerleague.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pokerleague.data.model.PlayerStandings
import com.example.pokerleague.data.model.TournamentWithResults
import com.example.pokerleague.data.repository.PokerLeagueRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn

class StandingsViewModel(private val repository: PokerLeagueRepository) : ViewModel() {

    val playerStandings: StateFlow<List<PlayerStandings>> = repository.getPlayerStandings()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun getTournamentDetails(tournamentId: Long): StateFlow<TournamentWithResults> {
        return repository.getTournamentWithResults(tournamentId)
            .filterNotNull() // The repository might emit null initially, we wait for the real value
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                // The initial value for the screen should be handled in the Composable
                initialValue = TournamentWithResults(
                    com.example.pokerleague.data.model.Tournament(id = -1, date = java.util.Date()),
                    emptyList()
                )
            )
    }
}

class StandingsViewModelFactory(private val repository: PokerLeagueRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StandingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StandingsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

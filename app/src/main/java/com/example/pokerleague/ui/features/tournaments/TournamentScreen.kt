package com.example.pokerleague.ui.features.tournaments

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Button
import androidx.compose.material.Checkbox
import androidx.compose.material.Divider
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pokerleague.data.model.Player
import com.example.pokerleague.data.model.TournamentWithResults
import com.example.pokerleague.viewmodel.TournamentViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun TournamentListScreen(
    tournamentViewModel: TournamentViewModel,
    onAddTournament: () -> Unit,
    onTournamentClick: (Long) -> Unit
) {
    val tournaments by tournamentViewModel.allTournaments.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTournament) {
                Icon(Icons.Default.Add, contentDescription = "Añadir Torneo")
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (tournaments.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Aún no hay torneos. ¡Añade uno!")
                    }
                }
            } else {
                items(tournaments, key = { it.tournament.id }) { tournament ->
                    TournamentRow(tournament = tournament) {
                        onTournamentClick(tournament.tournament.id)
                    }
                    Divider()
                }
            }
        }
    }
}

@Composable
fun TournamentRow(tournament: TournamentWithResults, onClick: () -> Unit) {
    val formatter = remember { SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.getDefault()) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "Torneo - ${formatter.format(tournament.tournament.date)}")
    }
}

@Composable
fun CreateTournamentScreen(
    tournamentViewModel: TournamentViewModel,
    onTournamentCreated: () -> Unit
) {
    val players by tournamentViewModel.allPlayers.collectAsState()
    val availablePlayers = players.toMutableList()
    val rankedPlayers = remember { mutableStateListOf<Player?>(null, null, null, null, null, null, null, null, null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Clasifica a los 9 mejores jugadores", style = MaterialTheme.typography.h6)
        Spacer(Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(9) { index ->
                RankedPlayerEditor(
                    rank = index + 1,
                    availablePlayers = availablePlayers,
                    selectedPlayer = rankedPlayers[index],
                    onPlayerSelected = { player ->
                        // Remove from other selections if already present
                        val currentIndex = rankedPlayers.indexOf(player)
                        if (currentIndex != -1) {
                            rankedPlayers[currentIndex] = null
                        }
                        rankedPlayers[index] = player
                    }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                val results = rankedPlayers.mapIndexedNotNull { index, player ->
                    if (player != null) {
                        player to (index + 1)
                    } else null
                }.toMap()
                tournamentViewModel.createTournament(results)
                onTournamentCreated()
            },
            enabled = rankedPlayers.any { it != null }
        ) {
            Text("Guardar Torneo")
        }
    }
}

@Composable
fun RankedPlayerEditor(
    rank: Int,
    availablePlayers: List<Player>,
    selectedPlayer: Player?,
    onPlayerSelected: (Player) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Posición $rank:", modifier = Modifier.weight(1f))

        Box(modifier = Modifier.weight(2f)) {
            Text(
                text = selectedPlayer?.name ?: "Seleccionar jugador",
                modifier = Modifier.fillMaxWidth().clickable { expanded = true }.padding(8.dp)
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                availablePlayers.forEach { player ->
                    DropdownMenuItem(onClick = {
                        onPlayerSelected(player)
                        expanded = false
                    }) {
                        Text(player.name)
                    }
                }
            }
        }
    }
}

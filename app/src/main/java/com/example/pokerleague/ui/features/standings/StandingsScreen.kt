package com.example.pokerleague.ui.features.standings

import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Divider
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pokerleague.data.model.PlayerStandings
import com.example.pokerleague.viewmodel.StandingsViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun StandingsScreen(standingsViewModel: StandingsViewModel) {
    val standings by standingsViewModel.playerStandings.collectAsState()
    val context = LocalContext.current

    Scaffold(
        floatingActionButton = {
            if (standings.isNotEmpty()) {
                FloatingActionButton(onClick = {
                    val report = generateStandingsReport(standings)
                    val sendIntent: Intent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, report)
                        type = "text/plain"
                    }
                    val shareIntent = Intent.createChooser(sendIntent, null)
                    context.startActivity(shareIntent)
                }) {
                    Icon(Icons.Default.Share, contentDescription = "Share Standings")
                }
            }
        }
    ) { padding ->
        if (standings.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Todavía no hay datos para la clasificación.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp)
            ) {
                item {
                    StandingsHeader()
                    Divider()
                }
                items(standings, key = { it.playerId }) { standing ->
                    StandingRow(standing = standing)
                    Divider()
                }
            }
        }
    }
}

private fun generateStandingsReport(standings: List<PlayerStandings>): String {
    val builder = StringBuilder()
    builder.append("Informe de Clasificación de la Liga de Póker\n")
    builder.append("========================================\n\n")
    standings.forEachIndexed { index, standing ->
        builder.append("${index + 1}. ${standing.playerName} - ${standing.totalPoints} puntos\n")
    }
    return builder.toString()
}

@Composable
fun StandingsHeader() {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text("Jugador", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
        Text("Puntos", fontWeight = FontWeight.Bold)
    }
}

@Composable
fun StandingRow(standing: PlayerStandings) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(standing.playerName, modifier = Modifier.weight(1f))
        Text(standing.totalPoints.toString())
    }
}

@Composable
fun TournamentDetailsScreen(tournamentId: Long, standingsViewModel: StandingsViewModel) {
    val tournamentDetails by standingsViewModel.getTournamentDetails(tournamentId).collectAsState()
    val formatter = remember { SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()) }

    if (tournamentDetails.tournament.id == -1L) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // The DAO doesn't guarantee order, so we sort here by position
    val results = tournamentDetails.players.mapNotNull { player ->
        val result = tournamentDetails.results.find { it.playerId == player.id }
        result?.let { Triple(it.position, player.name, it.points) }
    }.sortedBy { it.first }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            Text(
                "Resultados del Torneo - ${formatter.format(tournamentDetails.tournament.date)}",
                style = MaterialTheme.typography.h5
            )
            Spacer(Modifier.height(16.dp))
            ResultHeader()
            Divider()
        }
        items(results) { (position, playerName, points) ->
            ResultRow(
                position = position,
                playerName = playerName,
                points = points
            )
            Divider()
        }
    }
}

@Composable
fun ResultHeader() {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text("Pos", modifier = Modifier.width(40.dp), fontWeight = FontWeight.Bold)
        Text("Jugador", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
        Text("Puntos", fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ResultRow(position: Int, playerName: String, points: Int) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(position.toString(), modifier = Modifier.width(40.dp))
        Text(playerName, modifier = Modifier.weight(1f))
        Text(points.toString())
    }
}

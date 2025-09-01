package com.example.pokerleague.ui.features.players

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.Divider
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import com.example.pokerleague.viewmodel.PlayerViewModel

@Composable
fun PlayerScreen(playerViewModel: PlayerViewModel) {
    val players by playerViewModel.allPlayers.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var playerToEdit by remember { mutableStateOf<Player?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                playerToEdit = null
                showDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Añadir Jugador")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            if (players.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Aún no hay jugadores. ¡Añade uno!")
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(players, key = { it.id }) { player ->
                        PlayerRow(
                            player = player,
                            onEdit = {
                                playerToEdit = it
                                showDialog = true
                            },
                            onDelete = { playerViewModel.deletePlayer(it) }
                        )
                        Divider()
                    }
                }
            }
        }

        if (showDialog) {
            AddEditPlayerDialog(
                player = playerToEdit,
                onDismiss = { showDialog = false },
                onSave = { playerName ->
                    if (playerToEdit == null) {
                        playerViewModel.insertPlayer(playerName)
                    } else {
                        playerViewModel.updatePlayer(playerToEdit!!.copy(name = playerName))
                    }
                    showDialog = false
                }
            )
        }
    }
}

@Composable
fun PlayerRow(player: Player, onEdit: (Player) -> Unit, onDelete: (Player) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = player.name, modifier = Modifier.weight(1f))
        IconButton(onClick = { onEdit(player) }) {
            Icon(Icons.Default.Edit, contentDescription = "Editar Jugador")
        }
        IconButton(onClick = { onDelete(player) }) {
            Icon(Icons.Default.Delete, contentDescription = "Eliminar Jugador")
        }
    }
}

@Composable
fun AddEditPlayerDialog(
    player: Player?,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember(player) { mutableStateOf(player?.name ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (player == null) "Añadir Jugador" else "Editar Jugador") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre del Jugador") },
                singleLine = true
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name)
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

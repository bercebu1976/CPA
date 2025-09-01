package com.example.pokerleague

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.Icon
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pokerleague.data.db.AppDatabase
import com.example.pokerleague.data.repository.PokerLeagueRepository
import com.example.pokerleague.ui.features.players.PlayerScreen
import com.example.pokerleague.ui.features.settings.SettingsScreen
import com.example.pokerleague.ui.features.standings.StandingsScreen
import com.example.pokerleague.ui.features.standings.TournamentDetailsScreen
import com.example.pokerleague.ui.features.tournaments.CreateTournamentScreen
import com.example.pokerleague.ui.features.tournaments.TournamentListScreen
import com.example.pokerleague.ui.theme.PokerLeagueTheme
import com.example.pokerleague.viewmodel.PlayerViewModel
import com.example.pokerleague.viewmodel.PlayerViewModelFactory
import com.example.pokerleague.viewmodel.StandingsViewModel
import com.example.pokerleague.viewmodel.StandingsViewModelFactory
import com.example.pokerleague.viewmodel.TournamentViewModel
import com.example.pokerleague.viewmodel.TournamentViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // This would normally be provided by a Dependency Injection framework like Hilt
        val database by lazy { AppDatabase.getDatabase(applicationContext) }
        val repository by lazy { PokerLeagueRepository(database.playerDao(), database.tournamentDao()) }

        setContent {
            PokerLeagueTheme {
                AppNavigation(repository)
            }
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Standings : Screen("standings", "Clasificación", Icons.Default.Home)
    object Tournaments : Screen("tournaments", "Torneos", Icons.Default.List)
    object Players : Screen("players", "Jugadores", Icons.Default.Person)
    object Settings : Screen("settings", "Ajustes", Icons.Default.Settings)
}

@Composable
fun AppNavigation(repository: PokerLeagueRepository) {
    val navController = rememberNavController()
    val items = listOf(
        Screen.Standings,
        Screen.Tournaments,
        Screen.Players,
        Screen.Settings
    )
    Scaffold(
        bottomBar = {
            BottomNavigation {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    BottomNavigationItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(navController, startDestination = Screen.Standings.route, Modifier.padding(innerPadding)) {
            composable(Screen.Players.route) {
                val playerViewModel: PlayerViewModel = viewModel(factory = PlayerViewModelFactory(repository))
                PlayerScreen(playerViewModel)
            }
            composable(Screen.Tournaments.route) {
                val tournamentViewModel: TournamentViewModel = viewModel(factory = TournamentViewModelFactory(repository))
                TournamentListScreen(
                    tournamentViewModel = tournamentViewModel,
                    onAddTournament = { navController.navigate("create_tournament") },
                    onTournamentClick = { tournamentId -> navController.navigate("tournament_details/$tournamentId") }
                )
            }
            composable(Screen.Standings.route) {
                val standingsViewModel: StandingsViewModel = viewModel(factory = StandingsViewModelFactory(repository))
                StandingsScreen(standingsViewModel)
            }
            composable(Screen.Settings.route) {
                SettingsScreen()
            }
            composable("create_tournament") {
                val tournamentViewModel: TournamentViewModel = viewModel(factory = TournamentViewModelFactory(repository))
                CreateTournamentScreen(
                    tournamentViewModel = tournamentViewModel,
                    onTournamentCreated = { navController.popBackStack() }
                )
            }
            composable(
                route = "tournament_details/{tournamentId}",
                arguments = listOf(navArgument("tournamentId") { type = NavType.LongType })
            ) { backStackEntry ->
                val tournamentId = backStackEntry.arguments?.getLong("tournamentId") ?: 0L
                val standingsViewModel: StandingsViewModel = viewModel(factory = StandingsViewModelFactory(repository))
                TournamentDetailsScreen(tournamentId, standingsViewModel)
            }
        }
    }
}

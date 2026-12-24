package com.allfreeapps.theballgame.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.allfreeapps.theballgame.navigation.Screen
import com.allfreeapps.theballgame.service.SettingsRepository
import com.allfreeapps.theballgame.ui.composables.GameLayout
import com.allfreeapps.theballgame.ui.composables.GameOverScreen
import com.allfreeapps.theballgame.ui.composables.ScoreTableScreen
import com.allfreeapps.theballgame.ui.composables.SettingsScreen
import com.allfreeapps.theballgame.ui.composables.WelcomeScreen
import com.allfreeapps.theballgame.ui.theme.TheBallGameTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            InitialView(settingsRepository = settingsRepository)
        }
    }
}

@Composable
fun InitialView(
    settingsRepository: SettingsRepository
) {
    val settings by settingsRepository.settings.collectAsState()

    TheBallGameTheme(
        darkTheme = settings.darkTheme,
        followSystem = settings.systemTheme
    ) {
        val navController = rememberNavController()
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Welcome.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Welcome.route) {
                    WelcomeScreen(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                            .background(MaterialTheme.colorScheme.surface),
                        onSettingsClicked = {
                            navController.navigate(Screen.Settings.route)
                        },
                        onStartButtonClicked = {
                            navController.navigate(Screen.Game.route)
                        }
                    )
                }

                composable(Screen.Game.route) {
                    GameLayout(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surface),
                        onSettingsClicked = {
                            navController.navigate(Screen.Settings.route)
                        },
                        gameOver = { finalScore ->
                            navController.navigate(Screen.GameOver.createRoute(finalScore)) {
                                popUpTo(Screen.Game.route) {
                                    inclusive = true
                                }
                            }
                        }
                    )
                }

                composable(
                    route = Screen.GameOver.route,
                    arguments = listOf(navArgument("score") { type = NavType.IntType })
                ) { backStackEntry ->
                    val score = backStackEntry.arguments?.getInt("score") ?: 0
                    GameOverScreen(
                        modifier = Modifier
                            .padding(4.dp)
                            .background(MaterialTheme.colorScheme.secondary),
                        score = score,
                        onSaveScoreClicked = {
                            navController.navigate(Screen.Scores.route) {
                                popUpTo(Screen.GameOver.route) { inclusive = true }
                            }
                        },
                        onSkipClicked = {
                            navController.navigate(Screen.Welcome.route) {
                                popUpTo(Screen.GameOver.route) { inclusive = true }
                            }
                        },
                        onSettingsClicked = {
                            navController.navigate(Screen.Settings.route)
                        }
                    )
                }

                composable(Screen.Settings.route) {
                    SettingsScreen(
                        modifier = Modifier
                            .padding(4.dp)
                            .background(MaterialTheme.colorScheme.primary),
                        onBackClicked = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(Screen.Scores.route) {
                    ScoreTableScreen(
                        modifier = Modifier.padding(4.dp),
                        onCloseScoresClicked = {
                            navController.navigate(Screen.Welcome.route) {
                                popUpTo(Screen.Scores.route) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }
}

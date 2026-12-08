package com.example.battleshipsmobilegame

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.battleshipsmobilegame.screens.GameParametersScreen
import com.example.battleshipsmobilegame.screens.MainMenuScreen
import com.example.battleshipsmobilegame.ui.theme.BattleshipsMobileGameTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BattleshipsMobileGameTheme {
                val navController = rememberNavController()
                val context = LocalContext.current

                // rememberSaveable zachowuje imiona
                var player1Name by rememberSaveable { mutableStateOf("") }
                var player2Name by rememberSaveable { mutableStateOf("") }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "main_menu",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("main_menu") {
                            MainMenuScreen(
                                hasSavedGame = false,
                                onNewGameClick = {
                                    player1Name = ""
                                    player2Name = ""
                                    navController.navigate("parameters")
                                }
                            )
                        }

                        composable("parameters") {
                            GameParametersScreen(
                                player1Name = player1Name,
                                onPlayer1NameChange = { player1Name = it },
                                player2Name = player2Name,
                                onPlayer2NameChange = { player2Name = it },
                                onPlayClick = {
                                    val intent = Intent(context, GameActivity::class.java).apply {
                                        putExtra(GameActivity.EXTRA_PLAYER_1_NAME, player1Name)
                                        putExtra(GameActivity.EXTRA_PLAYER_2_NAME, player2Name)
                                    }
                                    context.startActivity(intent)
                                    navController.popBackStack("main_menu", inclusive = false)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
package com.example.battleshipsmobilegame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.battleshipsmobilegame.models.CellState
import com.example.battleshipsmobilegame.screens.ActionScreen
import com.example.battleshipsmobilegame.screens.ChangeTurnScreen
import com.example.battleshipsmobilegame.screens.SetupBattleShipsScreen
import com.example.battleshipsmobilegame.screens.SetupTurnScreen
import com.example.battleshipsmobilegame.screens.WinnerScreen
import com.example.battleshipsmobilegame.ui.theme.BattleshipsMobileGameTheme
import com.example.battleshipsmobilegame.viewmodel.GameViewModel

class GameActivity : ComponentActivity() {

    companion object {
        const val EXTRA_PLAYER_1_NAME = "EXTRA_PLAYER_1_NAME"
        const val EXTRA_PLAYER_2_NAME = "EXTRA_PLAYER_2_NAME"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val p1Name = intent.getStringExtra(EXTRA_PLAYER_1_NAME) ?: "Player 1"
        val p2Name = intent.getStringExtra(EXTRA_PLAYER_2_NAME) ?: "Player 2"

        setContent {
            BattleshipsMobileGameTheme {
                val navController = rememberNavController()
                val gameViewModel: GameViewModel = viewModel()
                val uiState by gameViewModel.uiState.collectAsState()

                LaunchedEffect(Unit) {
                    if (savedInstanceState == null) {
                        gameViewModel.initGame(p1Name, p2Name)
                    }
                }

                LaunchedEffect(uiState.winnerName) {
                    if (uiState.winnerName != null) {
                        navController.navigate("winner") {
                            popUpTo("action_screen") { inclusive = true }
                        }
                    }
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "transition_setup_p1",
                        modifier = Modifier.padding(innerPadding),
                        enterTransition = { EnterTransition.None },
                        exitTransition = { ExitTransition.None }
                    ) {

                        // Układanie statków Gracza 1
                        composable("transition_setup_p1") {
                            SetupTurnScreen(
                                player = uiState.player1.name,
                                onReadyClick = {
                                    navController.navigate("setup_p1") {
                                        popUpTo("transition_setup_p1") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("setup_p1") {
                            SetupBattleShipsScreen(
                                player = uiState.player1.name,
                                boardState = { row, col -> uiState.player1.ownBoard[row - 1][col - 1] },
                                onCellClick = { row, col ->
                                    gameViewModel.onSetupCellClick(isPlayer1 = true, row = row, col = col)
                                },
                                isConfirmEnabled = gameViewModel.isFleetReady(isPlayer1 = true),
                                onReadyClick = {
                                    navController.navigate("transition_setup_p2") {
                                        popUpTo("setup_p1") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // Układanie statków Gracza 2
                        composable("transition_setup_p2") {
                            SetupTurnScreen(
                                player = uiState.player2.name,
                                onReadyClick = {
                                    navController.navigate("setup_p2") {
                                        popUpTo("transition_setup_p2") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("setup_p2") {
                            SetupBattleShipsScreen(
                                player = uiState.player2.name,
                                boardState = { row, col -> uiState.player2.ownBoard[row - 1][col - 1] },
                                onCellClick = { row, col ->
                                    gameViewModel.onSetupCellClick(isPlayer1 = false, row = row, col = col)
                                },
                                isConfirmEnabled = gameViewModel.isFleetReady(isPlayer1 = false),
                                onReadyClick = {
                                    navController.navigate("transition_combat") {
                                        popUpTo("setup_p2") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // Następna tura gracza
                        composable("transition_combat") {
                            ChangeTurnScreen(
                                player = uiState.currentPlayer.name,
                                result = uiState.turnResultMessage,
                                onReadyClick = {
                                    gameViewModel.startNextTurn()
                                    navController.navigate("action_screen") {
                                        popUpTo("transition_combat") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // Tura atakowania
                        composable("action_screen") {
                            ActionScreen(
                                player = uiState.currentPlayer.name,
                                ownBoardState = { r, c ->
                                    if (uiState.isBoardHidden) CellState.UNKNOWN else uiState.currentPlayer.ownBoard[r - 1][c - 1]
                                },
                                targetBoardState = { r, c ->
                                    if (uiState.isBoardHidden) CellState.UNKNOWN else uiState.currentPlayer.targetBoard[r - 1][c - 1]
                                },
                                remainingEnemyShipsText = "Not implemented",
                                onTargetCellLongClick = { r, c ->
                                    if (!uiState.isBoardHidden) gameViewModel.onTargetCellLongClick(r, c)
                                },
                                onTargetCellClick = { r, c ->
                                    if (!uiState.isBoardHidden) gameViewModel.onAttackCellClick(r, c)
                                },
                                onEndTurnClick = {
                                    gameViewModel.prepareTurnChange()
                                    navController.navigate("transition_combat") {
                                        popUpTo("action_screen") { inclusive = true }
                                    }
                                },
                                shotResultText = uiState.shotResultText,
                                canShoot = uiState.canShoot
                            )
                        }

                        // Ekran wygrania
                        composable("winner") {
                            WinnerScreen(
                                player = uiState.winnerName ?: "",
                                onPlayAgainClick = {
                                    gameViewModel.playAgain()
                                    navController.navigate("transition_setup_p1") {
                                        popUpTo("winner") { inclusive = true }
                                    }
                                },
                                onMenuClick = {
                                    finish()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
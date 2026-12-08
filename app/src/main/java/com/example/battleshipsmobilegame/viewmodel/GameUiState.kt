package com.example.battleshipsmobilegame.viewmodel

import com.example.battleshipsmobilegame.models.Player

data class GameUiState(
    val hasSavedGame: Boolean = false,
    val player1: Player = Player(id = 1, name = "Player 1"),
    val player2: Player = Player(id = 2, name = "Player 2"),
    val isPlayer1Turn: Boolean = true,
    val hitsInCurrentTurn: Int = 0,
    val turnResultMessage: String = "",
    val canShoot: Boolean = true,
    val shotResultText: String = "",
    val winnerName: String? = null,
    val isBoardHidden: Boolean = false
) {
    val currentPlayer: Player get() = if (isPlayer1Turn) player1 else player2
    val defenderPlayer: Player get() = if (isPlayer1Turn) player2 else player1
}
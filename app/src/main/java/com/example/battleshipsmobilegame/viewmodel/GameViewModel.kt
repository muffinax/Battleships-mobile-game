package com.example.battleshipsmobilegame.viewmodel

import androidx.lifecycle.ViewModel
import com.example.battleshipsmobilegame.logic.GameLogic
import com.example.battleshipsmobilegame.logic.ShotType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import com.example.battleshipsmobilegame.models.Player

class GameViewModel : ViewModel() {

    private val gameLogic = GameLogic()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun resetGame() {
        _uiState.value = GameUiState()
    }

    fun updatePlayer1Name(name: String) {
        _uiState.update { it.copy(player1 = it.player1.copy(name = name)) }
    }

    fun updatePlayer2Name(name: String) {
        _uiState.update { it.copy(player2 = it.player2.copy(name = name)) }
    }

    fun initGame(p1Name: String, p2Name: String) {
        _uiState.value = GameUiState(
            player1 = Player(id = 1, name = p1Name.ifBlank { "Player 1" }),
            player2 = Player(id = 2, name = p2Name.ifBlank { "Player 2" })
        )
    }

    fun playAgain() {
        val currentP1 = _uiState.value.player1.name
        val currentP2 = _uiState.value.player2.name
        initGame(currentP1, currentP2)
    }

    fun isFleetReady(isPlayer1: Boolean): Boolean {
        val board = if (isPlayer1) _uiState.value.player1.ownBoard else _uiState.value.player2.ownBoard
        return gameLogic.isFleetComplete(board)
    }

    fun onSetupCellClick(isPlayer1: Boolean, row: Int, col: Int) {
        _uiState.update { state ->
            if (isPlayer1) {
                val newBoard = gameLogic.toggleShipPlacement(state.player1.ownBoard, row, col)
                state.copy(player1 = state.player1.copy(ownBoard = newBoard))
            } else {
                val newBoard = gameLogic.toggleShipPlacement(state.player2.ownBoard, row, col)
                state.copy(player2 = state.player2.copy(ownBoard = newBoard))
            }
        }
    }

    fun onTargetCellLongClick(row: Int, col: Int) {
        _uiState.update { state ->
            val newTargetBoard = gameLogic.togglePrediction(state.currentPlayer.targetBoard, row, col)
            if (state.isPlayer1Turn) {
                state.copy(player1 = state.player1.copy(targetBoard = newTargetBoard))
            } else {
                state.copy(player2 = state.player2.copy(targetBoard = newTargetBoard))
            }
        }
    }

    fun onAttackCellClick(row: Int, col: Int) {
        _uiState.update { state ->
            if (!state.canShoot) return@update state

            val result = gameLogic.attack(
                state.currentPlayer.targetBoard,
                state.defenderPlayer.ownBoard,
                row,
                col
            )

            val updatedAttacker = state.currentPlayer.copy(targetBoard = result.newTargetBoard)
            val updatedDefender = state.defenderPlayer.copy(ownBoard = result.newDefenderBoard)

            val newP1 = if (state.isPlayer1Turn) updatedAttacker else updatedDefender
            val newP2 = if (state.isPlayer1Turn) updatedDefender else updatedAttacker

            if (gameLogic.isGameOver(updatedDefender.ownBoard)) {
                return@update state.copy(
                    player1 = newP1,
                    player2 = newP2,
                    winnerName = updatedAttacker.name
                )
            }

            when (result.shotType) {
                ShotType.HIT, ShotType.SUNK -> state.copy(
                    player1 = newP1,
                    player2 = newP2,
                    shotResultText = if (result.shotType == ShotType.SUNK) "Sunk!" else "Hit!",
                    hitsInCurrentTurn = state.hitsInCurrentTurn + 1
                )
                ShotType.MISS -> state.copy(
                    player1 = newP1,
                    player2 = newP2,
                    shotResultText = "Miss!",
                    canShoot = false
                )
                ShotType.IGNORED -> state
            }
        }
    }

    fun prepareTurnChange() {
        _uiState.update { state ->
            val message = if (state.hitsInCurrentTurn > 0) {
                "Your opponent hit ${state.hitsInCurrentTurn} of your ship cells!"
            } else {
                "Your opponent missed completely!"
            }

            state.copy(
                isBoardHidden = true,
                turnResultMessage = message,
                hitsInCurrentTurn = 0,
                canShoot = true,
                shotResultText = "",
                isPlayer1Turn = !state.isPlayer1Turn
            )
        }
    }

    fun startNextTurn() {
        _uiState.update { state ->
            state.copy(isBoardHidden = false)
        }
    }

    fun onEndTurn() {
        _uiState.update { state ->
            val message = if (state.hitsInCurrentTurn > 0) {
                "Your opponent hit ${state.hitsInCurrentTurn} of your ship cells!"
            } else {
                "Your opponent missed completely!"
            }

            state.copy(
                turnResultMessage = message,
                hitsInCurrentTurn = 0,
                canShoot = true,
                shotResultText = "",
                isPlayer1Turn = !state.isPlayer1Turn
            )
        }
    }
}
package com.example.battleshipsmobilegame.models

enum class CellState {
    WATER,      // Empty "water"
    SHIP,       // Placed ship
    HIT,        // Successfully hit ship
    SUNK,       // Successfully sunk ship
    MISS,       // Missed shot
    UNKNOWN,    // Undiscovered opponent's cell
    PREDICTION  // Suspecting that place being a miss by a player
}
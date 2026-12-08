package ua.edu.battleship.game

enum class ShotResult {
    MISS,

    HIT,

    SUNK;

    val givesExtraTurn: Boolean
        get() = this != MISS
}

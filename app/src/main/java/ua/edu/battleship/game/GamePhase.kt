package ua.edu.battleship.game

enum class GamePhase {
    SETUP,

    PLAYER_TURN,

    COMPUTER_TURN,

    PLAYER_WON,

    COMPUTER_WON;

    val isOver: Boolean
        get() = this == PLAYER_WON || this == COMPUTER_WON
}

package ua.edu.battleship.game

enum class Orientation(internal val rowStep: Int, internal val columnStep: Int) {
    HORIZONTAL(0, 1),

    VERTICAL(1, 0),
}

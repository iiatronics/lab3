package ua.edu.battleship.game

import java.io.Serializable

data class Shot(
    val shooter: Side,
    val target: Coordinate,
    val result: ShotResult,
) : Serializable {
    companion object {
        private const val serialVersionUID = 1L
    }
}

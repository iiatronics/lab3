package ua.edu.battleship.game

import java.io.Serializable

interface ShotStrategy : Serializable {
    fun nextTarget(opponentBoard: Board): Coordinate
}

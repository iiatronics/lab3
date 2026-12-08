package ua.edu.battleship.game

import java.io.Serializable

data class Coordinate(val row: Int, val column: Int) : Serializable {
    val isOnBoard: Boolean
        get() = row in 0 until Board.SIZE && column in 0 until Board.SIZE

    fun sideNeighbours(): List<Coordinate> =
        listOf(
            Coordinate(row - 1, column),
            Coordinate(row + 1, column),
            Coordinate(row, column - 1),
            Coordinate(row, column + 1),
        ).filter { it.isOnBoard }

    fun allNeighbours(): List<Coordinate> =
        (-1..1).flatMap { rowShift ->
            (-1..1).map { columnShift -> Coordinate(row + rowShift, column + columnShift) }
        }.filter { it != this && it.isOnBoard }

    companion object {
        private const val serialVersionUID = 1L
    }
}

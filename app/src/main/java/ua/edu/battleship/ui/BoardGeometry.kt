package ua.edu.battleship.ui

import kotlin.math.floor
import kotlin.math.min
import ua.edu.battleship.game.Board
import ua.edu.battleship.game.Coordinate

class BoardGeometry(width: Float, height: Float) {
    val cellSize: Float = min(width, height) / (Board.SIZE + LABEL_CELLS)

    val left: Float = (width - cellSize * (Board.SIZE + LABEL_CELLS)) / 2

    val top: Float = (height - cellSize * (Board.SIZE + LABEL_CELLS)) / 2

    val gridLeft: Float = left + cellSize * LABEL_CELLS

    val gridTop: Float = top + cellSize * LABEL_CELLS

    val gridRight: Float = gridLeft + cellSize * Board.SIZE

    val gridBottom: Float = gridTop + cellSize * Board.SIZE

    fun cellLeft(column: Int): Float = gridLeft + column * cellSize

    fun cellTop(row: Int): Float = gridTop + row * cellSize

    fun cellAt(x: Float, y: Float): Coordinate? {
        if (cellSize <= 0f) {
            return null
        }
        val cell = Coordinate(
            row = floor((y - gridTop) / cellSize).toInt(),
            column = floor((x - gridLeft) / cellSize).toInt(),
        )
        return cell.takeIf { it.isOnBoard }
    }

    private companion object {
        const val LABEL_CELLS = 1
    }
}

package ua.edu.battleship.ui

import java.util.Locale
import ua.edu.battleship.game.Board
import ua.edu.battleship.game.Coordinate

class CoordinateFormatter(private val columnLetters: String, private val locale: Locale) {
    init {
        require(columnLetters.length == Board.SIZE) {
            "Exactly ${Board.SIZE} column letters are required: '$columnLetters'"
        }
    }

    fun columnLabel(column: Int): String = columnLetters[column].toString()

    fun rowLabel(row: Int): String = String.format(locale, "%d", row + 1)

    fun format(cell: Coordinate): String = columnLabel(cell.column) + rowLabel(cell.row)
}

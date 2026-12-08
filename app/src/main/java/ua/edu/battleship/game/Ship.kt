package ua.edu.battleship.game

import java.io.Serializable

class Ship(
    val bow: Coordinate,
    val size: Int,
    val orientation: Orientation,
) : Serializable {
    init {
        require(size in MIN_SIZE..MAX_SIZE) { "Ship size must be $MIN_SIZE..$MAX_SIZE: $size" }
    }

    val cells: List<Coordinate> = List(size) { index ->
        Coordinate(
            bow.row + index * orientation.rowStep,
            bow.column + index * orientation.columnStep,
        )
    }

    private val damagedCells = HashSet<Coordinate>()

    val hitCount: Int
        get() = damagedCells.size

    val isSunk: Boolean
        get() = damagedCells.size == size

    val isOnBoard: Boolean
        get() = cells.all { it.isOnBoard }

    fun occupies(cell: Coordinate): Boolean = cell in cells

    fun surroundings(): Set<Coordinate> =
        cells.flatMap { it.allNeighbours() }.filterNot { occupies(it) }.toSet()

    internal fun hit(cell: Coordinate): Boolean {
        if (!occupies(cell)) {
            return false
        }
        damagedCells.add(cell)
        return true
    }

    override fun toString(): String = "Ship(bow=$bow, size=$size, $orientation)"

    companion object {
        const val MIN_SIZE = 1
        const val MAX_SIZE = 4
        private const val serialVersionUID = 1L
    }
}

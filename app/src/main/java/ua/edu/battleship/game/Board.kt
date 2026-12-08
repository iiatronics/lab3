package ua.edu.battleship.game

import java.io.Serializable

class Board : Serializable {
    private val fleet = ArrayList<Ship>()
    private val shotCells = HashSet<Coordinate>()

    val ships: List<Ship>
        get() = fleet.toList()

    val shipsAfloat: Int
        get() = fleet.count { !it.isSunk }

    val allShipsSunk: Boolean
        get() = fleet.isNotEmpty() && fleet.all { it.isSunk }

    fun canPlace(ship: Ship): Boolean {
        if (!ship.isOnBoard) {
            return false
        }
        val forbidden = fleet.flatMap { it.cells + it.surroundings() }.toSet()
        return ship.cells.none { it in forbidden }
    }

    fun place(ship: Ship) {
        check(shotCells.isEmpty()) { "Ships cannot be placed after the first shot" }
        require(canPlace(ship)) { "$ship cannot be placed on the board" }
        fleet.add(ship)
    }

    fun clear() {
        fleet.clear()
        shotCells.clear()
    }

    fun shipAt(cell: Coordinate): Ship? = fleet.firstOrNull { it.occupies(cell) }

    fun isShot(cell: Coordinate): Boolean = cell in shotCells

    fun unshotCells(): List<Coordinate> =
        ALL_CELLS.filterNot { isShot(it) }

    fun shoot(target: Coordinate): ShotResult {
        require(target.isOnBoard) { "$target is outside of the board" }
        check(!isShot(target)) { "$target has already been shot" }
        shotCells.add(target)
        val ship = shipAt(target) ?: return ShotResult.MISS
        ship.hit(target)
        if (!ship.isSunk) {
            return ShotResult.HIT
        }
        shotCells.addAll(ship.surroundings())
        return ShotResult.SUNK
    }

    fun stateAt(cell: Coordinate, revealShips: Boolean): CellState {
        val ship = shipAt(cell)
        return when {
            ship == null -> if (isShot(cell)) CellState.MISS else CellState.EMPTY
            ship.isSunk -> CellState.SUNK
            isShot(cell) -> CellState.HIT
            revealShips -> CellState.SHIP
            else -> CellState.EMPTY
        }
    }

    companion object {
        const val SIZE = 10

        val ALL_CELLS: List<Coordinate> =
            (0 until SIZE).flatMap { row -> (0 until SIZE).map { column -> Coordinate(row, column) } }

        private const val serialVersionUID = 1L
    }
}

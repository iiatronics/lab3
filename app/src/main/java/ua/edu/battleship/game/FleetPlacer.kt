package ua.edu.battleship.game

import java.io.Serializable
import java.util.Random

class FleetPlacer(private val random: Random = Random()) : Serializable {
    fun placeRandomly(board: Board, shipSizes: List<Int> = CLASSIC_FLEET) {
        repeat(MAX_ATTEMPTS) {
            if (tryToPlace(board, shipSizes)) {
                return
            }
        }
        board.clear()
        throw IllegalArgumentException("The fleet $shipSizes does not fit the board")
    }

    private fun tryToPlace(board: Board, shipSizes: List<Int>): Boolean {
        board.clear()
        for (size in shipSizes.sortedDescending()) {
            val places = possiblePlaces(board, size)
            if (places.isEmpty()) {
                return false
            }
            board.place(places[random.nextInt(places.size)])
        }
        return true
    }

    private fun possiblePlaces(board: Board, size: Int): List<Ship> =
        Board.ALL_CELLS.flatMap { bow ->
            val orientations =
                if (size == 1) listOf(Orientation.HORIZONTAL) else Orientation.entries
            orientations.map { Ship(bow, size, it) }
        }.filter { board.canPlace(it) }

    companion object {
        val CLASSIC_FLEET: List<Int> = listOf(4, 3, 3, 2, 2, 2, 1, 1, 1, 1)

        private const val MAX_ATTEMPTS = 100
        private const val serialVersionUID = 1L
    }
}

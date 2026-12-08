package ua.edu.battleship.game

import java.util.Random

class HuntTargetShotStrategy(private val random: Random = Random()) : ShotStrategy {
    override fun nextTarget(opponentBoard: Board): Coordinate {
        val candidates = targetCandidates(opponentBoard).ifEmpty { huntCandidates(opponentBoard) }
        check(candidates.isNotEmpty()) { "There is no cell left to shoot at" }
        return candidates[random.nextInt(candidates.size)]
    }

    private fun targetCandidates(board: Board): List<Coordinate> {
        val damaged = Board.ALL_CELLS.filter { board.visibleStateAt(it) == CellState.HIT }
        val firstDamaged = damaged.firstOrNull() ?: return emptyList()
        val ship = connectedCells(firstDamaged, damaged)
        val possibleContinuations = when {
            ship.size == 1 -> firstDamaged.sideNeighbours()
            ship.all { it.row == firstDamaged.row } -> {
                val columns = ship.map { it.column }
                listOf(
                    Coordinate(firstDamaged.row, columns.min() - 1),
                    Coordinate(firstDamaged.row, columns.max() + 1),
                )
            }
            else -> {
                val rows = ship.map { it.row }
                listOf(
                    Coordinate(rows.min() - 1, firstDamaged.column),
                    Coordinate(rows.max() + 1, firstDamaged.column),
                )
            }
        }
        return possibleContinuations.filter { it.isOnBoard && !board.isShot(it) }
    }

    private fun connectedCells(start: Coordinate, damaged: List<Coordinate>): Set<Coordinate> {
        val group = LinkedHashSet<Coordinate>()
        val queue = ArrayDeque(listOf(start))
        while (queue.isNotEmpty()) {
            val cell = queue.removeFirst()
            if (group.add(cell)) {
                queue.addAll(cell.sideNeighbours().filter { it in damaged && it !in group })
            }
        }
        return group
    }

    private fun huntCandidates(board: Board): List<Coordinate> {
        val unshot = board.unshotCells()
        return unshot.filter { (it.row + it.column) % 2 == 0 }.ifEmpty { unshot }
    }

    private fun Board.visibleStateAt(cell: Coordinate): CellState =
        stateAt(cell, revealShips = false)

    companion object {
        private const val serialVersionUID = 1L
    }
}

package ua.edu.battleship.game

import java.util.Random

class RandomShotStrategy(private val random: Random = Random()) : ShotStrategy {
    override fun nextTarget(opponentBoard: Board): Coordinate {
        val candidates = opponentBoard.unshotCells()
        check(candidates.isNotEmpty()) { "There is no cell left to shoot at" }
        return candidates[random.nextInt(candidates.size)]
    }

    companion object {
        private const val serialVersionUID = 1L
    }
}

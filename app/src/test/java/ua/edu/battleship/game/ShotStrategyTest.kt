package ua.edu.battleship.game

import java.util.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ShotStrategyTest {
    private fun boardWith(vararg ships: Ship) = Board().apply { ships.forEach { place(it) } }

    private fun shootEverything(board: Board, except: Coordinate) {
        Board.ALL_CELLS.filter { it != except && !board.isShot(it) }.forEach { board.shoot(it) }
    }

    private fun playAlone(strategy: ShotStrategy, seed: Long): Int {
        val board = Board().also { FleetPlacer(Random(seed)).placeRandomly(it) }
        var shots = 0
        while (!board.allShipsSunk) {
            val target = strategy.nextTarget(board)
            assertFalse("the strategy repeats a shot at $target", board.isShot(target))
            board.shoot(target)
            shots++
        }
        return shots
    }

    @Test
    fun `random strategy shoots only at unshot cells`() {
        val board = boardWith()
        val strategy = RandomShotStrategy(Random(1))

        repeat(100) {
            val target = strategy.nextTarget(board)
            assertFalse(board.isShot(target))
            board.shoot(target)
        }
        assertTrue(board.unshotCells().isEmpty())
    }

    @Test
    fun `random strategy finds the last free cell`() {
        val board = boardWith()
        shootEverything(board, except = Coordinate(7, 3))

        assertEquals(Coordinate(7, 3), RandomShotStrategy(Random(1)).nextTarget(board))
    }

    @Test
    fun `random strategy cannot shoot at a full board`() {
        val board = boardWith()
        Board.ALL_CELLS.forEach { board.shoot(it) }

        assertThrows(IllegalStateException::class.java) {
            RandomShotStrategy(Random(1)).nextTarget(board)
        }
    }

    @Test
    fun `random strategy sinks the whole fleet sooner or later`() {
        assertTrue(playAlone(RandomShotStrategy(Random(5)), seed = 5) <= 100)
    }

    @Test
    fun `hunting goes in a chess-board pattern`() {
        val board = boardWith()
        val strategy = HuntTargetShotStrategy(Random(1))

        repeat(50) {
            val target = strategy.nextTarget(board)
            assertEquals(0, (target.row + target.column) % 2)
            board.shoot(target)
        }
    }

    @Test
    fun `when the pattern is exhausted the remaining cells are used`() {
        val board = boardWith()
        Board.ALL_CELLS.filter { (it.row + it.column) % 2 == 0 }.forEach { board.shoot(it) }

        val target = HuntTargetShotStrategy(Random(1)).nextTarget(board)

        assertEquals(1, (target.row + target.column) % 2)
    }

    @Test
    fun `after a hit the next shot goes next to the damaged cell`() {
        val board = boardWith(Ship(Coordinate(5, 5), 3, Orientation.HORIZONTAL))
        board.shoot(Coordinate(5, 5))
        val strategy = HuntTargetShotStrategy(Random(1))

        repeat(20) {
            assertTrue(strategy.nextTarget(board) in Coordinate(5, 5).sideNeighbours())
        }
    }

    @Test
    fun `cells that are already shot are not tried again around a hit`() {
        val board = boardWith(Ship(Coordinate(5, 5), 3, Orientation.HORIZONTAL))
        board.shoot(Coordinate(5, 5))
        board.shoot(Coordinate(4, 5))
        board.shoot(Coordinate(6, 5))
        board.shoot(Coordinate(5, 4))

        assertEquals(Coordinate(5, 6), HuntTargetShotStrategy(Random(1)).nextTarget(board))
    }

    @Test
    fun `two hits in a row are continued along the row`() {
        val board = boardWith(Ship(Coordinate(5, 4), 4, Orientation.HORIZONTAL))
        board.shoot(Coordinate(5, 5))
        board.shoot(Coordinate(5, 6))
        val strategy = HuntTargetShotStrategy(Random(1))

        repeat(20) {
            assertTrue(strategy.nextTarget(board) in listOf(Coordinate(5, 4), Coordinate(5, 7)))
        }
    }

    @Test
    fun `two hits in a column are continued along the column`() {
        val board = boardWith(Ship(Coordinate(3, 2), 4, Orientation.VERTICAL))
        board.shoot(Coordinate(4, 2))
        board.shoot(Coordinate(5, 2))
        val strategy = HuntTargetShotStrategy(Random(1))

        repeat(20) {
            assertTrue(strategy.nextTarget(board) in listOf(Coordinate(3, 2), Coordinate(6, 2)))
        }
    }

    @Test
    fun `the line of a ship is not continued over the edge or over a miss`() {
        val board = boardWith(Ship(Coordinate(0, 0), 3, Orientation.VERTICAL))
        board.shoot(Coordinate(0, 0))
        board.shoot(Coordinate(1, 0))

        assertEquals(Coordinate(2, 0), HuntTargetShotStrategy(Random(1)).nextTarget(board))
    }

    @Test
    fun `after a ship is sunk the hunt goes on`() {
        val board = boardWith(
            Ship(Coordinate(5, 5), 1, Orientation.HORIZONTAL),
            Ship(Coordinate(0, 0), 2, Orientation.HORIZONTAL),
        )
        board.shoot(Coordinate(5, 5))
        val strategy = HuntTargetShotStrategy(Random(1))

        repeat(20) {
            val target = strategy.nextTarget(board)
            assertFalse(board.isShot(target))
            assertEquals(0, (target.row + target.column) % 2)
        }
    }

    @Test
    fun `strategy does not look at hidden ships`() {
        val empty = boardWith()
        val withShip = boardWith(Ship(Coordinate(9, 0), 4, Orientation.HORIZONTAL))

        assertEquals(
            HuntTargetShotStrategy(Random(11)).nextTarget(empty),
            HuntTargetShotStrategy(Random(11)).nextTarget(withShip),
        )
    }

    @Test
    fun `hunt and target strategy cannot shoot at a full board`() {
        val board = boardWith()
        Board.ALL_CELLS.forEach { board.shoot(it) }

        assertThrows(IllegalStateException::class.java) {
            HuntTargetShotStrategy(Random(1)).nextTarget(board)
        }
    }

    @Test
    fun `hunt and target strategy always sinks the whole fleet`() {
        for (seed in 0L until 100L) {
            assertTrue(playAlone(HuntTargetShotStrategy(Random(seed)), seed) <= 100)
        }
    }

    @Test
    fun `hunt and target strategy needs fewer shots than the random one`() {
        val seeds = 0L until 100L
        val smart = seeds.sumOf { playAlone(HuntTargetShotStrategy(Random(it)), it) }
        val random = seeds.sumOf { playAlone(RandomShotStrategy(Random(it)), it) }

        assertTrue("smart=$smart random=$random", smart < random)
    }

    @Test
    fun `every difficulty has its own strategy`() {
        assertTrue(Difficulty.EASY.createStrategy(Random(1)) is RandomShotStrategy)
        assertTrue(Difficulty.NORMAL.createStrategy(Random(1)) is HuntTargetShotStrategy)
    }
}

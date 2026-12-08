package ua.edu.battleship.game

import java.util.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class FleetPlacerTest {
    private fun layout(board: Board) = board.ships.map { it.toString() }.sorted()

    @Test
    fun `classic fleet has ten ships that cover twenty cells`() {
        assertEquals(10, FleetPlacer.CLASSIC_FLEET.size)
        assertEquals(20, FleetPlacer.CLASSIC_FLEET.sum())
        assertEquals(listOf(4, 3, 3, 2, 2, 2, 1, 1, 1, 1), FleetPlacer.CLASSIC_FLEET)
    }

    @Test
    fun `places the whole classic fleet`() {
        val board = Board()

        FleetPlacer(Random(1)).placeRandomly(board)

        assertEquals(
            FleetPlacer.CLASSIC_FLEET.sorted(),
            board.ships.map { it.size }.sorted(),
        )
    }

    @Test
    fun `placed ships follow the rules for any seed`() {
        for (seed in 0L until 200L) {
            val board = Board()

            FleetPlacer(Random(seed)).placeRandomly(board)

            val cells = board.ships.flatMap { it.cells }
            assertEquals("seed $seed", 20, cells.toSet().size)
            assertTrue("seed $seed", cells.all { it.isOnBoard })
            board.ships.forEach { ship ->
                val others = board.ships.filter { it !== ship }.flatMap { it.cells }
                assertTrue("seed $seed", ship.surroundings().none { it in others })
            }
        }
    }

    @Test
    fun `the same seed gives the same layout`() {
        val first = Board().also { FleetPlacer(Random(42)).placeRandomly(it) }
        val second = Board().also { FleetPlacer(Random(42)).placeRandomly(it) }

        assertEquals(layout(first), layout(second))
    }

    @Test
    fun `different seeds give different layouts`() {
        val first = Board().also { FleetPlacer(Random(1)).placeRandomly(it) }
        val second = Board().also { FleetPlacer(Random(2)).placeRandomly(it) }

        assertNotEquals(layout(first), layout(second))
    }

    @Test
    fun `new placement replaces the old one`() {
        val board = Board()
        val placer = FleetPlacer(Random(7))
        placer.placeRandomly(board)
        val before = layout(board)

        placer.placeRandomly(board)

        assertEquals(10, board.ships.size)
        assertNotEquals(before, layout(board))
    }

    @Test
    fun `custom fleet can be placed`() {
        val board = Board()

        FleetPlacer(Random(3)).placeRandomly(board, listOf(2, 4))

        assertEquals(listOf(4, 2), board.ships.map { it.size })
    }

    @Test
    fun `fleet that does not fit the board is rejected`() {
        val board = Board()
        val tooManyShips = List(60) { 4 }

        assertThrows(IllegalArgumentException::class.java) {
            FleetPlacer(Random(5)).placeRandomly(board, tooManyShips)
        }
        assertFalse(board.ships.isNotEmpty())
    }
}

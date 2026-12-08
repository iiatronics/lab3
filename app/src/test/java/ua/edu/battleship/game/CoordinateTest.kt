package ua.edu.battleship.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoordinateTest {
    @Test
    fun `cells inside the board are on board`() {
        assertTrue(Coordinate(0, 0).isOnBoard)
        assertTrue(Coordinate(9, 9).isOnBoard)
        assertTrue(Coordinate(4, 7).isOnBoard)
    }

    @Test
    fun `cells outside of the board are not on board`() {
        assertFalse(Coordinate(-1, 0).isOnBoard)
        assertFalse(Coordinate(0, -1).isOnBoard)
        assertFalse(Coordinate(10, 0).isOnBoard)
        assertFalse(Coordinate(0, 10).isOnBoard)
    }

    @Test
    fun `cell in the middle has four side neighbours`() {
        assertEquals(
            setOf(Coordinate(4, 5), Coordinate(6, 5), Coordinate(5, 4), Coordinate(5, 6)),
            Coordinate(5, 5).sideNeighbours().toSet(),
        )
    }

    @Test
    fun `corner cell has two side neighbours`() {
        assertEquals(
            setOf(Coordinate(1, 0), Coordinate(0, 1)),
            Coordinate(0, 0).sideNeighbours().toSet(),
        )
    }

    @Test
    fun `cell in the middle has eight neighbours`() {
        val neighbours = Coordinate(5, 5).allNeighbours()

        assertEquals(8, neighbours.toSet().size)
        assertFalse(Coordinate(5, 5) in neighbours)
        assertTrue(Coordinate(4, 4) in neighbours)
        assertTrue(Coordinate(6, 6) in neighbours)
    }

    @Test
    fun `corner cell has three neighbours`() {
        assertEquals(
            setOf(Coordinate(8, 9), Coordinate(9, 8), Coordinate(8, 8)),
            Coordinate(9, 9).allNeighbours().toSet(),
        )
    }

    @Test
    fun `coordinates with the same row and column are equal`() {
        assertEquals(Coordinate(2, 3), Coordinate(2, 3))
        assertEquals(Coordinate(2, 3).hashCode(), Coordinate(2, 3).hashCode())
    }
}

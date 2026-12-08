package ua.edu.battleship.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ShipTest {
    @Test
    fun `horizontal ship goes from the bow to the right`() {
        val ship = Ship(Coordinate(2, 3), 3, Orientation.HORIZONTAL)

        assertEquals(listOf(Coordinate(2, 3), Coordinate(2, 4), Coordinate(2, 5)), ship.cells)
    }

    @Test
    fun `vertical ship goes from the bow down`() {
        val ship = Ship(Coordinate(2, 3), 3, Orientation.VERTICAL)

        assertEquals(listOf(Coordinate(2, 3), Coordinate(3, 3), Coordinate(4, 3)), ship.cells)
    }

    @Test
    fun `size outside of the allowed range is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            Ship(Coordinate(0, 0), 0, Orientation.HORIZONTAL)
        }
        assertThrows(IllegalArgumentException::class.java) {
            Ship(Coordinate(0, 0), 5, Orientation.HORIZONTAL)
        }
    }

    @Test
    fun `ship knows whether it fits the board`() {
        assertTrue(Ship(Coordinate(0, 6), 4, Orientation.HORIZONTAL).isOnBoard)
        assertFalse(Ship(Coordinate(0, 7), 4, Orientation.HORIZONTAL).isOnBoard)
        assertTrue(Ship(Coordinate(6, 9), 4, Orientation.VERTICAL).isOnBoard)
        assertFalse(Ship(Coordinate(7, 9), 4, Orientation.VERTICAL).isOnBoard)
        assertFalse(Ship(Coordinate(-1, 0), 1, Orientation.VERTICAL).isOnBoard)
    }

    @Test
    fun `ship occupies only its cells`() {
        val ship = Ship(Coordinate(5, 5), 2, Orientation.HORIZONTAL)

        assertTrue(ship.occupies(Coordinate(5, 5)))
        assertTrue(ship.occupies(Coordinate(5, 6)))
        assertFalse(ship.occupies(Coordinate(5, 7)))
        assertFalse(ship.occupies(Coordinate(6, 5)))
    }

    @Test
    fun `surroundings of a ship in the middle form a frame around it`() {
        val ship = Ship(Coordinate(5, 5), 2, Orientation.HORIZONTAL)

        val surroundings = ship.surroundings()

        assertEquals(10, surroundings.size)
        assertTrue(Coordinate(4, 4) in surroundings)
        assertTrue(Coordinate(6, 7) in surroundings)
        assertFalse(Coordinate(5, 5) in surroundings)
        assertFalse(Coordinate(5, 8) in surroundings)
    }

    @Test
    fun `surroundings of a ship in the corner stay on the board`() {
        val ship = Ship(Coordinate(0, 0), 1, Orientation.HORIZONTAL)

        assertEquals(
            setOf(Coordinate(0, 1), Coordinate(1, 0), Coordinate(1, 1)),
            ship.surroundings(),
        )
    }

    @Test
    fun `ship sinks when all its cells are hit`() {
        val ship = Ship(Coordinate(1, 1), 2, Orientation.VERTICAL)

        assertTrue(ship.hit(Coordinate(1, 1)))
        assertFalse(ship.isSunk)
        assertEquals(1, ship.hitCount)

        assertTrue(ship.hit(Coordinate(2, 1)))
        assertTrue(ship.isSunk)
        assertEquals(2, ship.hitCount)
    }

    @Test
    fun `shot past the ship does not damage it`() {
        val ship = Ship(Coordinate(1, 1), 1, Orientation.HORIZONTAL)

        assertFalse(ship.hit(Coordinate(1, 2)))
        assertFalse(ship.isSunk)
        assertEquals(0, ship.hitCount)
    }

    @Test
    fun `hitting the same cell twice counts once`() {
        val ship = Ship(Coordinate(1, 1), 2, Orientation.HORIZONTAL)

        ship.hit(Coordinate(1, 1))
        ship.hit(Coordinate(1, 1))

        assertEquals(1, ship.hitCount)
        assertFalse(ship.isSunk)
    }

    @Test
    fun `text representation describes the ship`() {
        assertEquals(
            "Ship(bow=Coordinate(row=1, column=2), size=3, VERTICAL)",
            Ship(Coordinate(1, 2), 3, Orientation.VERTICAL).toString(),
        )
    }
}

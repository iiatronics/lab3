package ua.edu.battleship.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BoardTest {
    private lateinit var board: Board

    @Before
    fun setUp() {
        board = Board()
    }

    private fun ship(row: Int, column: Int, size: Int, orientation: Orientation = Orientation.HORIZONTAL) =
        Ship(Coordinate(row, column), size, orientation)

    @Test
    fun `board has one hundred cells`() {
        assertEquals(100, Board.ALL_CELLS.size)
        assertEquals(100, Board.ALL_CELLS.toSet().size)
        assertTrue(Board.ALL_CELLS.all { it.isOnBoard })
    }

    @Test
    fun `new board is empty`() {
        assertTrue(board.ships.isEmpty())
        assertEquals(0, board.shipsAfloat)
        assertEquals(100, board.unshotCells().size)
        assertTrue(Board.ALL_CELLS.all { board.stateAt(it, revealShips = true) == CellState.EMPTY })
    }

    @Test
    fun `empty board is not a lost battle`() {
        assertFalse(board.allShipsSunk)
    }

    @Test
    fun `placed ship stands on the board`() {
        val ship = ship(2, 2, 3)

        board.place(ship)

        assertEquals(listOf(ship), board.ships)
        assertSame(ship, board.shipAt(Coordinate(2, 4)))
        assertNull(board.shipAt(Coordinate(2, 5)))
        assertEquals(1, board.shipsAfloat)
    }

    @Test
    fun `ship cannot leave the board`() {
        assertFalse(board.canPlace(ship(0, 8, 3)))
        assertThrows(IllegalArgumentException::class.java) { board.place(ship(0, 8, 3)) }
    }

    @Test
    fun `ships cannot overlap`() {
        board.place(ship(2, 2, 3))

        assertFalse(board.canPlace(ship(1, 3, 3, Orientation.VERTICAL)))
    }

    @Test
    fun `ships cannot touch by a side`() {
        board.place(ship(2, 2, 3))

        assertFalse(board.canPlace(ship(3, 2, 2)))
        assertFalse(board.canPlace(ship(2, 5, 1)))
    }

    @Test
    fun `ships cannot touch by a corner`() {
        board.place(ship(2, 2, 3))

        assertFalse(board.canPlace(ship(3, 5, 1)))
        assertFalse(board.canPlace(ship(1, 1, 1)))
    }

    @Test
    fun `ships can stand one cell apart`() {
        board.place(ship(2, 2, 3))

        assertTrue(board.canPlace(ship(4, 2, 3)))
        assertTrue(board.canPlace(ship(2, 6, 1)))
    }

    @Test
    fun `ships cannot be placed after the first shot`() {
        board.place(ship(0, 0, 1))
        board.shoot(Coordinate(9, 9))

        assertThrows(IllegalStateException::class.java) { board.place(ship(5, 5, 1)) }
    }

    @Test
    fun `shot into the water is a miss`() {
        board.place(ship(0, 0, 2))

        assertEquals(ShotResult.MISS, board.shoot(Coordinate(5, 5)))
        assertTrue(board.isShot(Coordinate(5, 5)))
        assertEquals(CellState.MISS, board.stateAt(Coordinate(5, 5), revealShips = false))
    }

    @Test
    fun `shot at a ship is a hit`() {
        board.place(ship(0, 0, 2))

        assertEquals(ShotResult.HIT, board.shoot(Coordinate(0, 0)))
        assertEquals(CellState.HIT, board.stateAt(Coordinate(0, 0), revealShips = false))
        assertEquals(1, board.shipsAfloat)
    }

    @Test
    fun `shot at the last cell sinks the ship`() {
        board.place(ship(0, 0, 2))
        board.shoot(Coordinate(0, 0))

        assertEquals(ShotResult.SUNK, board.shoot(Coordinate(0, 1)))
        assertEquals(CellState.SUNK, board.stateAt(Coordinate(0, 0), revealShips = false))
        assertEquals(CellState.SUNK, board.stateAt(Coordinate(0, 1), revealShips = false))
        assertEquals(0, board.shipsAfloat)
    }

    @Test
    fun `cells around a sunk ship are opened automatically`() {
        board.place(ship(5, 5, 1))

        board.shoot(Coordinate(5, 5))

        Coordinate(5, 5).allNeighbours().forEach {
            assertTrue(board.isShot(it))
            assertEquals(CellState.MISS, board.stateAt(it, revealShips = false))
        }
        assertEquals(91, board.unshotCells().size)
    }

    @Test
    fun `cells around a damaged ship stay closed`() {
        board.place(ship(5, 5, 2))

        board.shoot(Coordinate(5, 5))

        assertFalse(board.isShot(Coordinate(4, 5)))
        assertEquals(99, board.unshotCells().size)
    }

    @Test
    fun `cell cannot be shot twice`() {
        board.shoot(Coordinate(1, 1))

        assertThrows(IllegalStateException::class.java) { board.shoot(Coordinate(1, 1)) }
    }

    @Test
    fun `cell opened around a sunk ship cannot be shot`() {
        board.place(ship(5, 5, 1))
        board.shoot(Coordinate(5, 5))

        assertThrows(IllegalStateException::class.java) { board.shoot(Coordinate(4, 4)) }
    }

    @Test
    fun `cell outside of the board cannot be shot`() {
        assertThrows(IllegalArgumentException::class.java) { board.shoot(Coordinate(10, 0)) }
    }

    @Test
    fun `owner sees the ships and the opponent does not`() {
        board.place(ship(0, 0, 2))

        assertEquals(CellState.SHIP, board.stateAt(Coordinate(0, 0), revealShips = true))
        assertEquals(CellState.EMPTY, board.stateAt(Coordinate(0, 0), revealShips = false))
    }

    @Test
    fun `both sides see the results of shots`() {
        board.place(ship(0, 0, 2))
        board.shoot(Coordinate(0, 0))
        board.shoot(Coordinate(9, 9))

        for (reveal in listOf(true, false)) {
            assertEquals(CellState.HIT, board.stateAt(Coordinate(0, 0), reveal))
            assertEquals(CellState.MISS, board.stateAt(Coordinate(9, 9), reveal))
        }
    }

    @Test
    fun `battle is lost when every ship is sunk`() {
        board.place(ship(0, 0, 1))
        board.place(ship(5, 5, 1))

        board.shoot(Coordinate(0, 0))
        assertFalse(board.allShipsSunk)

        board.shoot(Coordinate(5, 5))
        assertTrue(board.allShipsSunk)
    }

    @Test
    fun `clear removes ships and shots`() {
        board.place(ship(0, 0, 1))
        board.shoot(Coordinate(0, 0))

        board.clear()

        assertTrue(board.ships.isEmpty())
        assertEquals(100, board.unshotCells().size)
        assertTrue(board.canPlace(ship(0, 0, 1)))
    }

    @Test
    fun `list of ships cannot be changed from outside`() {
        board.place(ship(0, 0, 1))

        val ships = board.ships
        board.clear()

        assertEquals(1, ships.size)
        assertTrue(board.ships.isEmpty())
    }
}

package ua.edu.battleship.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ua.edu.battleship.game.Board
import ua.edu.battleship.game.Coordinate

class BoardGeometryTest {
    private val delta = 0.001f

    @Test
    fun `square area is divided into eleven rows and columns`() {
        val geometry = BoardGeometry(110f, 110f)

        assertEquals(10f, geometry.cellSize, delta)
        assertEquals(0f, geometry.left, delta)
        assertEquals(0f, geometry.top, delta)
        assertEquals(10f, geometry.gridLeft, delta)
        assertEquals(10f, geometry.gridTop, delta)
        assertEquals(110f, geometry.gridRight, delta)
        assertEquals(110f, geometry.gridBottom, delta)
    }

    @Test
    fun `board is centred in a wide area`() {
        val geometry = BoardGeometry(310f, 110f)

        assertEquals(10f, geometry.cellSize, delta)
        assertEquals(100f, geometry.left, delta)
        assertEquals(0f, geometry.top, delta)
        assertEquals(110f, geometry.gridLeft, delta)
        assertEquals(210f, geometry.gridRight, delta)
    }

    @Test
    fun `board is centred in a tall area`() {
        val geometry = BoardGeometry(110f, 310f)

        assertEquals(10f, geometry.cellSize, delta)
        assertEquals(0f, geometry.left, delta)
        assertEquals(100f, geometry.top, delta)
        assertEquals(110f, geometry.gridTop, delta)
        assertEquals(210f, geometry.gridBottom, delta)
    }

    @Test
    fun `cells go from the corner of the grid`() {
        val geometry = BoardGeometry(110f, 110f)

        assertEquals(10f, geometry.cellLeft(0), delta)
        assertEquals(10f, geometry.cellTop(0), delta)
        assertEquals(100f, geometry.cellLeft(9), delta)
        assertEquals(40f, geometry.cellTop(3), delta)
    }

    @Test
    fun `point inside a cell gives this cell`() {
        val geometry = BoardGeometry(110f, 110f)

        assertEquals(Coordinate(0, 0), geometry.cellAt(10f, 10f))
        assertEquals(Coordinate(0, 0), geometry.cellAt(19.9f, 19.9f))
        assertEquals(Coordinate(3, 7), geometry.cellAt(85f, 45f))
        assertEquals(Coordinate(9, 9), geometry.cellAt(109.9f, 109.9f))
    }

    @Test
    fun `every cell is found by its centre`() {
        val geometry = BoardGeometry(480f, 700f)

        for (cell in Board.ALL_CELLS) {
            val x = geometry.cellLeft(cell.column) + geometry.cellSize / 2
            val y = geometry.cellTop(cell.row) + geometry.cellSize / 2
            assertEquals(cell, geometry.cellAt(x, y))
        }
    }

    @Test
    fun `labels are not cells`() {
        val geometry = BoardGeometry(110f, 110f)

        assertNull(geometry.cellAt(5f, 50f))
        assertNull(geometry.cellAt(50f, 5f))
        assertNull(geometry.cellAt(9.9f, 9.9f))
    }

    @Test
    fun `points outside of the board are not cells`() {
        val geometry = BoardGeometry(310f, 110f)

        assertNull(geometry.cellAt(50f, 50f))
        assertNull(geometry.cellAt(250f, 50f))
        assertNull(geometry.cellAt(150f, -1f))
        assertNull(geometry.cellAt(150f, 110f))
    }

    @Test
    fun `view without size has no cells`() {
        val geometry = BoardGeometry(0f, 0f)

        assertEquals(0f, geometry.cellSize, delta)
        assertNull(geometry.cellAt(0f, 0f))
    }
}

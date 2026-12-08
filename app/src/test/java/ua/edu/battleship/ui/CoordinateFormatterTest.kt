package ua.edu.battleship.ui

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import ua.edu.battleship.game.Coordinate

class CoordinateFormatterTest {
    private val english = CoordinateFormatter("ABCDEFGHIJ", Locale.ENGLISH)

    @Test
    fun `cell is written as a letter of the column and a number of the row`() {
        assertEquals("A1", english.format(Coordinate(0, 0)))
        assertEquals("B4", english.format(Coordinate(3, 1)))
        assertEquals("J10", english.format(Coordinate(9, 9)))
    }

    @Test
    fun `labels of rows start from one`() {
        assertEquals("1", english.rowLabel(0))
        assertEquals("10", english.rowLabel(9))
    }

    @Test
    fun `labels of columns are taken from the given letters`() {
        assertEquals("A", english.columnLabel(0))
        assertEquals("J", english.columnLabel(9))
    }

    @Test
    fun `every language has its own letters`() {
        val ukrainian = CoordinateFormatter("АБВГДЕЖЗИК", Locale.forLanguageTag("uk"))

        assertEquals("А1", ukrainian.format(Coordinate(0, 0)))
        assertEquals("К10", ukrainian.format(Coordinate(9, 9)))
        assertEquals("Ж", ukrainian.columnLabel(6))
    }

    @Test
    fun `numbers are written with the digits of the language`() {
        val arabic = CoordinateFormatter("ABCDEFGHIJ", Locale.forLanguageTag("ar-EG-u-nu-arab"))

        assertEquals("٣", arabic.rowLabel(2))
    }

    @Test
    fun `wrong number of letters is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            CoordinateFormatter("ABC", Locale.ENGLISH)
        }
        assertThrows(IllegalArgumentException::class.java) {
            CoordinateFormatter("ABCDEFGHIJK", Locale.ENGLISH)
        }
    }
}

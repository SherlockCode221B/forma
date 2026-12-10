package app.forma.domain.history

import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MonthGridsTest {

    @Test
    fun `aligns the first day under its weekday`() {
        val grid = MonthGrids.build(YearMonth.of(2026, 12), emptySet())

        assertEquals(1, grid.leadingBlanks)
        assertEquals(35, grid.cells.size)
        assertNull(grid.cells.first())
        assertEquals(false, grid.cells[1])
    }

    @Test
    fun `marks every kept day`() {
        val kept = setOf(
            LocalDate.of(2026, 12, 1).toEpochDay(),
            LocalDate.of(2026, 12, 10).toEpochDay(),
            LocalDate.of(2026, 12, 31).toEpochDay(),
        )

        val grid = MonthGrids.build(YearMonth.of(2026, 12), kept)

        assertTrue(grid.cells[1] == true)
        assertTrue(grid.cells[10] == true)
        assertTrue(grid.cells[31] == true)
        assertEquals(3, grid.keptCount)
    }

    @Test
    fun `pads a month that needs six weeks`() {
        val grid = MonthGrids.build(YearMonth.of(2026, 8), emptySet())

        assertEquals(5, grid.leadingBlanks)
        assertEquals(42, grid.cells.size)
        assertEquals(6, grid.weeks.size)
        assertTrue(grid.weeks.all { it.size == 7 })
    }

    @Test
    fun `ignores days from other months`() {
        val kept = setOf(
            LocalDate.of(2026, 11, 30).toEpochDay(),
            LocalDate.of(2027, 1, 1).toEpochDay(),
        )

        val grid = MonthGrids.build(YearMonth.of(2026, 12), kept)

        assertEquals(0, grid.keptCount)
    }
}
package app.forma.domain.history

import java.time.YearMonth

/**
 * One month of kept days as a Monday-first grid. `null` cells are padding, so
 * every week has exactly seven slots.
 */
data class MonthGrid(
    val month: YearMonth,
    val leadingBlanks: Int,
    val cells: List<Boolean?>,
) {
    val keptCount: Int
        get() = cells.count { it == true }

    val weeks: List<List<Boolean?>>
        get() = cells.chunked(7)
}

object MonthGrids {

    fun build(month: YearMonth, keptEpochDays: Set<Long>): MonthGrid {
        val leading = month.atDay(1).dayOfWeek.value - 1
        val days = (1..month.lengthOfMonth()).map { day ->
            keptEpochDays.contains(month.atDay(day).toEpochDay())
        }
        val cells = buildList<Boolean?> {
            repeat(leading) { add(null) }
            addAll(days)
            while (size % 7 != 0) add(null)
        }
        return MonthGrid(month = month, leadingBlanks = leading, cells = cells)
    }
}
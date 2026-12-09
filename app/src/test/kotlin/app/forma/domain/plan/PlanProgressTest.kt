package app.forma.domain.plan

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class PlanProgressTest {

    private val start = LocalDate.of(2026, 12, 9)
    private val startEpoch = start.toEpochDay()

    @Test
    fun startsOnWeekOne() {
        assertEquals(1, PlanProgress.weekIndex(startEpoch, start))
    }

    @Test
    fun lastDayOfWeekOne() {
        assertEquals(1, PlanProgress.weekIndex(startEpoch, start.plusDays(6)))
    }

    @Test
    fun daySevenIsWeekTwo() {
        assertEquals(2, PlanProgress.weekIndex(startEpoch, start.plusDays(7)))
    }

    @Test
    fun capsAtFourWeeks() {
        assertEquals(4, PlanProgress.weekIndex(startEpoch, start.plusDays(21)))
        assertEquals(4, PlanProgress.weekIndex(startEpoch, start.plusDays(90)))
    }

    @Test
    fun missingStartFallsBackToWeekOne() {
        assertEquals(1, PlanProgress.weekIndex(0L, start))
    }

    @Test
    fun datesBeforeTheStartStayOnWeekOne() {
        assertEquals(1, PlanProgress.weekIndex(startEpoch, start.minusDays(3)))
    }
}

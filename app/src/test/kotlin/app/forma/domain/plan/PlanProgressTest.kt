package app.forma.domain.plan

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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

    @Test
    fun completesAfterFourFullWeeks() {
        assertFalse(PlanProgress.isComplete(startEpoch, start.plusDays(27)))
        assertTrue(PlanProgress.isComplete(startEpoch, start.plusDays(28)))
        assertTrue(PlanProgress.isComplete(startEpoch, start.plusDays(90)))
    }

    @Test
    fun missingStartIsNeverComplete() {
        assertFalse(PlanProgress.isComplete(0L, start.plusDays(90)))
    }

    @Test
    fun futureStartIsNotComplete() {
        assertFalse(PlanProgress.isComplete(startEpoch, start.minusDays(1)))
    }

    @Test
    fun editingAFinishedPlanStartsToday() {
        val today = start.plusDays(28)
        assertEquals(
            today.toEpochDay(),
            PlanProgress.startForEditedPlan(startEpoch, startEpoch, today),
        )
    }

    @Test
    fun editingMidBlockKeepsTheOriginalStart() {
        val today = start.plusDays(10)
        assertEquals(
            startEpoch,
            PlanProgress.startForEditedPlan(startEpoch, startEpoch, today),
        )
    }

    @Test
    fun firstInterviewKeepsTheSubmittedStart() {
        val today = start
        assertEquals(
            today.toEpochDay(),
            PlanProgress.startForEditedPlan(0L, today.toEpochDay(), today),
        )
    }
}

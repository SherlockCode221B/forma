package app.forma.domain.history

import app.forma.domain.model.SessionLog
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrainingProgressTest {

    // Wednesday 9 December 2026; the week starts Monday 7 December.
    private val today = LocalDate.of(2026, 12, 9)

    private fun session(day: LocalDate, sets: Int) =
        SessionLog(
            workoutId = "week1-monday",
            epochDay = day.toEpochDay(),
            loggedSets = sets,
        )

    @Test
    fun `buckets start on Monday and end with the current week`() {
        val weeks = TrainingProgress.lastWeeks(emptyList(), today)
        assertEquals(8, weeks.size)
        assertEquals(LocalDate.of(2026, 10, 19).toEpochDay(), weeks.first().weekStartEpochDay)
        assertEquals(LocalDate.of(2026, 12, 7).toEpochDay(), weeks.last().weekStartEpochDay)
        assertTrue(weeks.all { it.sets == 0 && it.daysKept == 0 })
    }

    @Test
    fun `sessions land in the week that contains them`() {
        val sessions = listOf(
            session(LocalDate.of(2026, 12, 9), 9),
            session(LocalDate.of(2026, 12, 7), 8),
            session(LocalDate.of(2026, 12, 7), 4),
            session(LocalDate.of(2026, 11, 30), 12),
            session(LocalDate.of(2026, 10, 19), 10),
        )
        val weeks = TrainingProgress.lastWeeks(sessions, today)
        assertEquals(9 + 8 + 4, weeks.last().sets)
        assertEquals(2, weeks.last().daysKept)
        assertEquals(12, weeks[6].sets)
        assertEquals(10, weeks.first().sets)
        assertEquals(0, weeks[5].sets)
    }

    @Test
    fun `ignores future rows, zero-set rows, and rows outside the window`() {
        val sessions = listOf(
            session(today.plusDays(1), 9),
            SessionLog("week1-monday", today.toEpochDay(), 0),
            session(today.minusWeeks(9), 15),
        )
        val weeks = TrainingProgress.lastWeeks(sessions, today)
        assertTrue(weeks.all { it.sets == 0 })
    }

    @Test
    fun `counts only the requested number of weeks`() {
        assertTrue(TrainingProgress.lastWeeks(emptyList(), today, weeks = 0).isEmpty())
        assertTrue(TrainingProgress.lastWeeks(emptyList(), today, weeks = -2).isEmpty())
        val four = TrainingProgress.lastWeeks(emptyList(), today, weeks = 4)
        assertEquals(4, four.size)
        assertEquals(LocalDate.of(2026, 11, 16).toEpochDay(), four.first().weekStartEpochDay)
    }
}

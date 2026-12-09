package app.forma.domain.history

import app.forma.domain.model.SessionLog
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class StreakCalculatorTest {

    private val today: LocalDate = LocalDate.of(2026, 12, 9)

    private fun days(vararg offsets: Long) = offsets.map { offset ->
        SessionLog(
            workoutId = "week1-monday",
            epochDay = today.minusDays(offset).toEpochDay(),
            loggedSets = 9,
        )
    }

    @Test
    fun noSessionsMeansNoStreak() {
        assertEquals(0, StreakCalculator.current(emptyList(), today))
    }

    @Test
    fun todayOnlyIsOneDay() {
        assertEquals(1, StreakCalculator.current(days(0), today))
    }

    @Test
    fun consecutiveDaysCount() {
        assertEquals(3, StreakCalculator.current(days(0, 1, 2), today))
    }

    @Test
    fun yesterdayKeepsTheStreakAlive() {
        assertEquals(2, StreakCalculator.current(days(1, 2), today))
    }

    @Test
    fun missedDayEndsTheStreak() {
        assertEquals(0, StreakCalculator.current(days(2, 3, 4), today))
    }

    @Test
    fun duplicateSessionsOnOneDayCountOnce() {
        assertEquals(2, StreakCalculator.current(days(0, 0, 1, 1), today))
    }

    @Test
    fun gapStopsCounting() {
        assertEquals(2, StreakCalculator.current(days(0, 1, 3, 4), today))
    }
}

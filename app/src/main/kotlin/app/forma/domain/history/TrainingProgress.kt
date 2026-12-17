package app.forma.domain.history

import app.forma.domain.model.SessionLog
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** One Monday-to-Sunday week of finished training. */
data class WeekSets(
    val weekStartEpochDay: Long,
    val sets: Int,
    val daysKept: Int,
)

/**
 * Buckets kept sessions into calendar weeks ending today, so the progress
 * chart shows consistency without any network or health data.
 */
object TrainingProgress {

    const val DefaultWeeks: Int = 8

    fun lastWeeks(
        sessions: List<SessionLog>,
        today: LocalDate,
        weeks: Int = DefaultWeeks,
    ): List<WeekSets> {
        if (weeks <= 0) return emptyList()
        val todayEpoch = today.toEpochDay()
        val thisMonday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toEpochDay()
        val kept = sessions.filter { it.loggedSets > 0 && it.epochDay in 1..todayEpoch }
        return (weeks - 1 downTo 0).map { offset ->
            val start = thisMonday - offset * 7L
            val end = minOf(start + 6L, todayEpoch)
            val inWeek = kept.filter { it.epochDay in start..end }
            WeekSets(
                weekStartEpochDay = start,
                sets = inWeek.sumOf { it.loggedSets },
                daysKept = inWeek.distinctBy { it.epochDay }.size,
            )
        }
    }
}

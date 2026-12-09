package app.forma.domain.plan

import app.forma.domain.model.Experience
import app.forma.domain.model.Goal
import app.forma.domain.model.UserProfile
import java.time.DayOfWeek
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanGeneratorTest {

    private val generator = PlanGenerator()

    private fun profile(
        days: Int = 3,
        minutes: Int = 25,
        experience: Experience = Experience.NEW,
        goal: Goal = Goal.STRENGTH,
    ) = UserProfile(
        name = "Test",
        goal = goal,
        experience = experience,
        daysPerWeek = days,
        minutesPerSession = minutes,
    )

    @Test
    fun `workout count matches days per week`() {
        for (days in 2..6) {
            val plan = generator.generate(profile(days = days))
            assertEquals(days, plan.workouts.size)
            assertEquals(days, plan.workouts.map { it.day }.distinct().size)
        }
    }

    @Test
    fun `session length controls exercise count`() {
        val expected = mapOf(15 to 3, 25 to 4, 40 to 5, 60 to 6)
        expected.forEach { (minutes, count) ->
            val plan = generator.generate(profile(minutes = minutes))
            assertTrue(
                "Expected $count exercises for $minutes minutes",
                plan.workouts.all { it.exercises.size == count },
            )
        }
    }

    @Test
    fun `every workout has unique exercises and a cue`() {
        val plan = generator.generate(profile(days = 6, minutes = 60))
        plan.workouts.forEach { workout ->
            assertEquals(
                workout.exercises.size,
                workout.exercises.map { it.id }.distinct().size,
            )
            assertTrue(workout.exercises.all { it.cue.isNotBlank() })
            assertTrue(workout.exercises.all { it.sets > 0 })
        }
    }

    @Test
    fun `advanced training adds volume`() {
        val beginner = generator.generate(profile(experience = Experience.NEW))
        val advanced = generator.generate(profile(experience = Experience.ADVANCED))
        val beginnerSets = beginner.workouts.flatMap { it.exercises }.sumOf { it.sets }
        val advancedSets = advanced.workouts.flatMap { it.exercises }.sumOf { it.sets }
        assertTrue(advancedSets > beginnerSets)
    }

    @Test
    fun `plan keeps weekday order`() {
        val plan = generator.generate(profile(days = 4))
        assertEquals(
            listOf(
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.SATURDAY,
            ),
            plan.workouts.map { it.day },
        )
    }
}

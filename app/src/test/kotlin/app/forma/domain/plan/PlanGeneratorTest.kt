package app.forma.domain.plan

import app.forma.domain.model.Equipment
import app.forma.domain.model.Experience
import app.forma.domain.model.Goal
import app.forma.domain.model.Movement
import app.forma.domain.model.NoiseTolerance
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

    @Test
    fun `week one is the default baseline`() {
        assertEquals(generator.generate(profile()), generator.generate(profile(), 1))
    }

    @Test
    fun `later weeks add sets to the front of the session`() {
        val week1 = generator.generate(profile(), 1).workouts.first().exercises
        val week2 = generator.generate(profile(), 2).workouts.first().exercises
        val week3 = generator.generate(profile(), 3).workouts.first().exercises
        val week4 = generator.generate(profile(), 4).workouts.first().exercises

        assertEquals(week1[0].sets + 1, week2[0].sets)
        assertEquals(week1[1].sets, week2[1].sets)

        assertEquals(week1[0].sets + 1, week3[0].sets)
        assertEquals(week1[1].sets + 1, week3[1].sets)
        assertEquals(week1[2].sets, week3[2].sets)

        assertEquals(week1[2].sets + 1, week4[2].sets)
    }

    @Test
    fun `volume grows every week`() {
        val totals = (1..4).map { week ->
            generator.generate(profile(days = 4), week)
                .workouts.flatMap { it.exercises }.sumOf { it.sets }
        }
        totals.zipWithNext().forEach { (earlier, later) ->
            assertTrue("$later should be greater than $earlier", later > earlier)
        }
    }

    @Test
    fun `progressed sets stay within five`() {
        val plan = generator.generate(
            profile(experience = Experience.ADVANCED),
            weekIndex = 4,
        )
        assertTrue(plan.workouts.flatMap { it.exercises }.all { it.sets <= 5 })
    }

    @Test
    fun `every workout opens with a warm up`() {
        val plan = generator.generate(profile(days = 6))

        plan.workouts.forEach { workout ->
            assertTrue(workout.warmUp.isNotEmpty())
            assertTrue(workout.warmUp.size <= 3)
            assertTrue(workout.warmUp.all { it.sets == 1 })
            assertTrue(workout.warmUp.all { it.movement == Movement.MOBILITY })
            assertEquals(
                workout.warmUp.size,
                workout.warmUp.distinctBy { it.id }.size,
            )
        }
    }

    @Test
    fun `lower body days open the hips`() {
        val plan = generator.generate(profile(days = 6))
        val lower = plan.workouts.first { workout ->
            workout.movements.any { it == Movement.SQUAT || it == Movement.LUNGE }
        }
        assertTrue(lower.warmUp.any { it.id == ExerciseCatalog.deepSquatHold.id })
    }

    @Test
    fun `quiet plans never schedule noisy movements`() {
        val noisyIds = ExerciseCatalog.all.filter { it.noisy }.map { it.id }.toSet()
        Goal.entries.forEach { goal ->
            Experience.entries.forEach { experience ->
                (2..6).forEach { days ->
                    listOf(15, 25, 40, 60).forEach { minutes ->
                        val quiet = profile(
                            days = days,
                            minutes = minutes,
                            experience = experience,
                            goal = goal,
                        ).copy(noise = NoiseTolerance.QUIET)
                        val plan = generator.generate(quiet, weekIndex = 4)
                        val scheduled = plan.workouts.flatMap { it.exercises + it.warmUp }
                        assertTrue(
                            "$goal/$experience/$days/$minutes used a noisy movement",
                            scheduled.none { it.id in noisyIds },
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `bodyweight plans never schedule kit movements`() {
        val kitIds = ExerciseCatalog.all
            .filter { it.requires.isNotEmpty() }
            .map { it.id }
            .toSet()
        Goal.entries.forEach { goal ->
            (2..6).forEach { days ->
                val plan = generator.generate(profile(days = days, minutes = 60, goal = goal))
                val scheduled = plan.workouts.flatMap { it.exercises + it.warmUp }
                assertTrue(
                    "$goal/$days used equipment without permission",
                    scheduled.none { it.id in kitIds },
                )
            }
        }
    }

    @Test
    fun `equipment in the room makes it into the plan`() {
        val dumbbellIds = ExerciseCatalog.all
            .filter { Equipment.DUMBBELLS in it.requires }
            .map { it.id }
            .toSet()
        val plan = generator.generate(
            profile(days = 4, minutes = 40).copy(equipment = setOf(Equipment.DUMBBELLS)),
        )
        assertTrue(
            plan.workouts.flatMap { it.exercises }.any { it.id in dumbbellIds },
        )
    }

    @Test
    fun `quiet fat loss plans still include quiet cardio`() {
        val quietCardio = setOf(
            ExerciseCatalog.marchInPlace.id,
            ExerciseCatalog.stepJack.id,
        )
        val plan = generator.generate(
            profile(goal = Goal.FAT_LOSS, days = 4, minutes = 25)
                .copy(noise = NoiseTolerance.QUIET),
            weekIndex = 1,
        )
        assertTrue(
            plan.workouts.flatMap { it.exercises }.any { it.id in quietCardio },
        )
    }

    @Test
    fun `equipment shapes every training goal`() {
        val dumbbellIds = ExerciseCatalog.all
            .filter { Equipment.DUMBBELLS in it.requires }
            .map { it.id }
            .toSet()
        listOf(Goal.STRENGTH, Goal.FAT_LOSS, Goal.ENERGY).forEach { goal ->
            val plan = generator.generate(
                profile(days = 4, minutes = 40, goal = goal)
                    .copy(equipment = setOf(Equipment.DUMBBELLS)),
            )
            assertTrue(
                "$goal ignored the dumbbells",
                plan.workouts.flatMap { it.exercises }.any { it.id in dumbbellIds },
            )
        }
    }

    @Test
    fun `a gym-only room never schedules dumbbell work`() {
        val dumbbellIds = ExerciseCatalog.all
            .filter { Equipment.DUMBBELLS in it.requires }
            .map { it.id }
            .toSet()
        // A gym without dumbbells selected still gets its own cable and machine work.
        val plan = generator.generate(
            profile(days = 4, minutes = 40, goal = Goal.STRENGTH)
                .copy(equipment = setOf(Equipment.GYM)),
        )
        val scheduled = plan.workouts.flatMap { it.exercises }
        assertTrue(
            scheduled.any { ExerciseCatalog.cablePullThrough.id == it.id },
        )
        assertTrue(scheduled.none { it.id in dumbbellIds })
    }

    @Test
    fun `warm ups never repeat a working movement`() {
        Goal.entries.forEach { goal ->
            Experience.entries.forEach { experience ->
                (2..6).forEach { days ->
                    listOf(15, 25, 40, 60).forEach { minutes ->
                        val plan = generator.generate(
                            profile(
                                days = days,
                                minutes = minutes,
                                experience = experience,
                                goal = goal,
                            ),
                            weekIndex = 4,
                        )
                        plan.workouts.forEach { workout ->
                            val working = workout.exercises.map { it.id }.toSet()
                            assertTrue(
                                "$goal/$experience/${workout.day} repeats a working movement",
                                workout.warmUp.none { it.id in working },
                            )
                        }
                    }
                }
            }
        }
    }
}

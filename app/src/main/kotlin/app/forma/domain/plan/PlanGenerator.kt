package app.forma.domain.plan

import app.forma.domain.model.Equipment
import app.forma.domain.model.Exercise
import app.forma.domain.model.Experience
import app.forma.domain.model.Goal
import app.forma.domain.model.Movement
import app.forma.domain.model.NoiseTolerance
import app.forma.domain.model.TrainingPlan
import app.forma.domain.model.UserProfile
import app.forma.domain.model.Workout
import java.time.DayOfWeek

class PlanGenerator {

    fun generate(profile: UserProfile, weekIndex: Int = 1): TrainingPlan {
        val pool = ExerciseCatalog.all.filter { it.isAvailableFor(profile) }
        val templates = templatesFor(profile)
        val days = dayPattern(profile.daysPerWeek)
        val exerciseCount = exerciseCount(profile.minutesPerSession)
        val letter = listOf("A", "B", "C", "D", "E", "F")

        val workouts = days.mapIndexed { index, day ->
            val template = templates[index % templates.size]
            val seeds = selectSeeds(template, pool, index, exerciseCount)
            Workout(
                id = "week1-${day.name.lowercase()}",
                day = day,
                title = "${focusTitle(profile.goal)} / ${letter[index % letter.size]}",
                movements = seeds.map { it.movement }.distinct(),
                exercises = progress(
                    exercises = seeds.map { it.toExercise(profile.experience) },
                    weekIndex = weekIndex,
                ),
                estimatedMinutes = profile.minutesPerSession,
                warmUp = warmUpFor(seeds, profile.experience),
            )
        }

        return TrainingPlan(
            title = planTitle(profile.experience),
            subtitle = subtitleFor(profile),
            weeks = 4,
            workouts = workouts,
        )
    }

    /**
     * The template supplies the shape of the session. Anything the equipment
     * or noise answer rules out is skipped, and the pool tops the session back
     * up so a short list never leaves a gap in the week.
     */
    private fun selectSeeds(
        template: List<ExerciseSeed>,
        pool: List<ExerciseSeed>,
        index: Int,
        count: Int,
    ): List<ExerciseSeed> {
        val preferred = (template + finishers)
            .filter { candidate -> pool.any { it.id == candidate.id } }
        val offset = if (pool.isEmpty()) 0 else (index * 3) % pool.size
        val rotated = pool.drop(offset) + pool.take(offset)
        val selected = (preferred + rotated)
            .distinctBy { it.id }
            .take(count)
        return if (selected.size == count) selected else pool.take(count)
    }

    /**
     * Each week adds one more set to the front of the session, up to three
     * movements and five sets. Week one is the baseline.
     */
    private fun progress(exercises: List<Exercise>, weekIndex: Int): List<Exercise> {
        if (weekIndex <= 1) return exercises
        val boosted = (weekIndex - 1).coerceIn(0, 3)
        return exercises.mapIndexed { index, exercise ->
            if (index < boosted && exercise.sets < 5) {
                exercise.copy(sets = exercise.sets + 1)
            } else {
                exercise
            }
        }
    }

    /**
     * Two or three mobility seeds chosen from the day's patterns. They open the
     * session in the player but are never counted as working sets, and never
     * repeat a movement already in the working block.
     */
    private fun warmUpFor(
        seeds: List<ExerciseSeed>,
        experience: Experience,
    ): List<Exercise> {
        val movements = seeds.map { it.movement }.toSet()
        val workingIds = seeds.map { it.id }.toSet()
        val lowerBody = movements.any {
            it == Movement.SQUAT || it == Movement.LUNGE
        }
        val pushes = Movement.PUSH in movements
        val candidates = buildList {
            add(ExerciseCatalog.catCow)
            add(ExerciseCatalog.worldsGreatestStretch)
            if (lowerBody) add(ExerciseCatalog.deepSquatHold)
            if (pushes) add(ExerciseCatalog.shoulderOpener)
            add(ExerciseCatalog.ninetyNinety)
            add(ExerciseCatalog.deepSquatHold)
            add(ExerciseCatalog.hipFlexorStretch)
            add(ExerciseCatalog.ankleRock)
        }
        return candidates
            .distinctBy { it.id }
            .filterNot { it.id in workingIds }
            .take(3)
            .map { seed ->
                seed.toExercise(experience).copy(
                    sets = 1,
                    reps = warmUpReps(seed),
                )
            }
    }

    private fun warmUpReps(seed: ExerciseSeed): String = when (seed.id) {
        ExerciseCatalog.catCow.id -> "8 slow breaths"
        ExerciseCatalog.deepSquatHold.id -> "45 sec"
        else -> "30 sec / side"
    }

    /**
     * Templates name the movement pattern first and the implement second, so
     * the same week shape works for a bodyweight room, a room with bands or
     * dumbbells, and a full gym.
     */
    private fun templatesFor(profile: UserProfile): List<List<ExerciseSeed>> {
        val squat = squatSeed(profile)
        val push = pushSeed(profile)
        val pull = pullSeed(profile)
        val hinge = hingeSeed(profile)
        val cardio = cardioSeed(profile)
        val burst = burstSeed(profile)
        return when (profile.goal) {
            Goal.STRENGTH -> listOf(
                listOf(
                    squat,
                    push,
                    pull,
                    hinge,
                    ExerciseCatalog.reverseSnowAngel,
                    ExerciseCatalog.plank,
                    ExerciseCatalog.deepSquatHold,
                ),
                listOf(
                    ExerciseCatalog.reverseLunge,
                    ExerciseCatalog.inclinePushUp,
                    pull,
                    ExerciseCatalog.singleLegHinge,
                    ExerciseCatalog.deadBug,
                    ExerciseCatalog.sidePlank,
                    ExerciseCatalog.ninetyNinety,
                ),
                listOf(
                    ExerciseCatalog.calfRaise,
                    ExerciseCatalog.pikePushUp,
                    pull,
                    ExerciseCatalog.goodMorning,
                    ExerciseCatalog.bearPlank,
                    cardio,
                    ExerciseCatalog.shoulderOpener,
                ),
            )

            Goal.MOBILITY -> listOf(
                listOf(
                    ExerciseCatalog.worldsGreatestStretch,
                    ExerciseCatalog.catCow,
                    ExerciseCatalog.ninetyNinety,
                    ExerciseCatalog.shoulderOpener,
                    ExerciseCatalog.deepSquatHold,
                    ExerciseCatalog.deadBug,
                ),
                listOf(
                    ExerciseCatalog.catCow,
                    ExerciseCatalog.shoulderOpener,
                    ExerciseCatalog.ninetyNinety,
                    ExerciseCatalog.gluteBridge,
                    ExerciseCatalog.worldsGreatestStretch,
                    ExerciseCatalog.sidePlank,
                ),
                listOf(
                    ExerciseCatalog.deepSquatHold,
                    ExerciseCatalog.worldsGreatestStretch,
                    ExerciseCatalog.catCow,
                    ExerciseCatalog.bearPlank,
                    ExerciseCatalog.shoulderOpener,
                    ExerciseCatalog.goodMorning,
                ),
            )

            Goal.FAT_LOSS -> listOf(
                listOf(
                    ExerciseCatalog.bodyweightSquat,
                    ExerciseCatalog.pushUp,
                    ExerciseCatalog.reverseLunge,
                    cardio,
                    ExerciseCatalog.plank,
                    burst,
                ),
                listOf(
                    burst,
                    ExerciseCatalog.inclinePushUp,
                    pull,
                    ExerciseCatalog.gluteBridge,
                    cardio,
                    ExerciseCatalog.deadBug,
                ),
                listOf(
                    ExerciseCatalog.reverseLunge,
                    ExerciseCatalog.pushUp,
                    ExerciseCatalog.calfRaise,
                    ExerciseCatalog.bearPlank,
                    burst,
                    ExerciseCatalog.catCow,
                ),
            )

            Goal.ENERGY -> listOf(
                listOf(
                    ExerciseCatalog.bodyweightSquat,
                    ExerciseCatalog.inclinePushUp,
                    pull,
                    ExerciseCatalog.gluteBridge,
                    ExerciseCatalog.deadBug,
                    burst,
                ),
                listOf(
                    ExerciseCatalog.reverseLunge,
                    ExerciseCatalog.pushUp,
                    ExerciseCatalog.singleLegHinge,
                    ExerciseCatalog.plank,
                    cardio,
                    ExerciseCatalog.catCow,
                ),
                listOf(
                    ExerciseCatalog.calfRaise,
                    ExerciseCatalog.pikePushUp,
                    ExerciseCatalog.goodMorning,
                    ExerciseCatalog.bearPlank,
                    burst,
                    ExerciseCatalog.deepSquatHold,
                ),
            )
        }
    }

    private fun squatSeed(profile: UserProfile): ExerciseSeed = when {
        Equipment.GYM in profile.equipment -> ExerciseCatalog.legPress
        Equipment.DUMBBELLS in profile.equipment -> ExerciseCatalog.gobletSquat
        else -> ExerciseCatalog.bodyweightSquat
    }

    private fun pushSeed(profile: UserProfile): ExerciseSeed = when {
        Equipment.GYM in profile.equipment -> ExerciseCatalog.chestPress
        Equipment.DUMBBELLS in profile.equipment -> ExerciseCatalog.dumbbellPress
        else -> ExerciseCatalog.pushUp
    }

    private fun hingeSeed(profile: UserProfile): ExerciseSeed = when {
        Equipment.GYM in profile.equipment -> ExerciseCatalog.dumbbellRdl
        Equipment.DUMBBELLS in profile.equipment -> ExerciseCatalog.dumbbellRdl
        else -> ExerciseCatalog.gluteBridge
    }

    private fun pullSeed(profile: UserProfile): ExerciseSeed = when {
        Equipment.GYM in profile.equipment -> ExerciseCatalog.cableRow
        Equipment.DUMBBELLS in profile.equipment -> ExerciseCatalog.dumbbellRow
        Equipment.BANDS in profile.equipment -> ExerciseCatalog.bandRow
        else -> ExerciseCatalog.proneYTW
    }

    /** Quiet rooms get the stepping cardio instead of the jumping kind. */
    private fun cardioSeed(profile: UserProfile): ExerciseSeed = when {
        profile.noise == NoiseTolerance.QUIET -> ExerciseCatalog.marchInPlace
        else -> ExerciseCatalog.mountainClimber
    }

    private fun burstSeed(profile: UserProfile): ExerciseSeed = when {
        profile.noise == NoiseTolerance.QUIET -> ExerciseCatalog.stepJack
        else -> ExerciseCatalog.highKnees
    }

    private fun dayPattern(days: Int): List<DayOfWeek> = when (days.coerceIn(2, 6)) {
        2 -> listOf(DayOfWeek.TUESDAY, DayOfWeek.FRIDAY)
        3 -> listOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)
        4 -> listOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.THURSDAY, DayOfWeek.SATURDAY)
        5 -> listOf(
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY,
        )
        else -> listOf(
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY,
            DayOfWeek.SATURDAY,
        )
    }

    private fun exerciseCount(minutes: Int): Int = when {
        minutes <= 15 -> 3
        minutes <= 25 -> 4
        minutes <= 40 -> 5
        else -> 6
    }

    private fun ExerciseSeed.toExercise(experience: Experience): Exercise {
        val sets = when (movement) {
            Movement.MOBILITY -> if (experience == Experience.NEW) 2 else 3
            Movement.CORE, Movement.PLANK -> if (experience == Experience.NEW) 2 else 3
            Movement.CARDIO -> 3
            else -> when (experience) {
                Experience.NEW -> 2
                Experience.RETURNING -> 3
                Experience.CONSISTENT -> 3
                Experience.ADVANCED -> 4
            }
        }

        val reps = when (movement) {
            Movement.MOBILITY -> "5 slow breaths"
            Movement.PLANK -> when (experience) {
                Experience.NEW -> "20–30 sec"
                Experience.RETURNING -> "30–40 sec"
                Experience.CONSISTENT -> "40–50 sec"
                Experience.ADVANCED -> "45–60 sec"
            }
            Movement.CORE -> when (experience) {
                Experience.NEW -> "8–10 slow reps"
                Experience.RETURNING -> "10–12 slow reps"
                Experience.CONSISTENT -> "12–15 slow reps"
                Experience.ADVANCED -> "15–20 slow reps"
            }
            Movement.CARDIO -> "40 sec"
            Movement.PULL -> when (experience) {
                Experience.NEW -> "8–10 reps"
                Experience.RETURNING -> "10–12 reps"
                Experience.CONSISTENT -> "12–15 reps"
                Experience.ADVANCED -> "15–20 reps"
            }
            else -> when (experience) {
                Experience.NEW -> "8–10 reps"
                Experience.RETURNING -> "10–12 reps"
                Experience.CONSISTENT -> "12–15 reps"
                Experience.ADVANCED -> "15–20 reps"
            }
        }

        return Exercise(
            id = id,
            name = name,
            movement = movement,
            sets = sets,
            reps = reps,
            cue = cue,
        )
    }

    private fun planTitle(experience: Experience): String = when (experience) {
        Experience.NEW -> "FOUNDATION"
        Experience.RETURNING -> "RETURN"
        Experience.CONSISTENT -> "MOMENTUM"
        Experience.ADVANCED -> "EDGE"
    }

    private fun focusTitle(goal: Goal): String = when (goal) {
        Goal.STRENGTH -> "Full body"
        Goal.MOBILITY -> "Open"
        Goal.FAT_LOSS -> "Engine"
        Goal.ENERGY -> "Daily dose"
    }

    private fun goalTitle(goal: Goal): String = when (goal) {
        Goal.STRENGTH -> "build strength"
        Goal.MOBILITY -> "move better"
        Goal.FAT_LOSS -> "lose fat"
        Goal.ENERGY -> "feel energised"
    }

    private fun subtitleFor(profile: UserProfile): String {
        val base = "4 weeks · ${goalTitle(profile.goal)}"
        val quiet = profile.noise == NoiseTolerance.QUIET
        val kit = when {
            Equipment.GYM in profile.equipment -> "gym kit"
            Equipment.DUMBBELLS in profile.equipment -> "dumbbells"
            Equipment.BANDS in profile.equipment -> "bands"
            else -> "bodyweight"
        }
        return if (quiet) "$base · quiet · $kit" else "$base · $kit"
    }

    private val finishers = listOf(
        ExerciseCatalog.deepSquatHold,
        ExerciseCatalog.shoulderOpener,
        ExerciseCatalog.catCow,
        ExerciseCatalog.deadBug,
    )
}

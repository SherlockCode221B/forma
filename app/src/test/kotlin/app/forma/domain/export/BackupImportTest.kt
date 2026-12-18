package app.forma.domain.export

import app.forma.data.SessionLogCodec
import app.forma.domain.model.BiologicalSex
import app.forma.domain.model.BodyStats
import app.forma.domain.model.DayLog
import app.forma.domain.model.Equipment
import app.forma.domain.model.Experience
import app.forma.domain.model.Goal
import app.forma.domain.model.MealEntry
import app.forma.domain.model.NoiseTolerance
import app.forma.domain.model.SessionExercise
import app.forma.domain.model.SessionLog
import app.forma.domain.model.UserProfile
import app.forma.domain.model.WeightEntry
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupImportTest {

    private val profile = UserProfile(
        name = "Ada",
        goal = Goal.STRENGTH,
        experience = Experience.RETURNING,
        daysPerWeek = 4,
        minutesPerSession = 40,
        createdAtEpochDay = LocalDate.of(2026, 11, 1).toEpochDay(),
    )

    private val body = BodyStats(
        heightCm = 170,
        weightKg = 64,
        age = 33,
        sex = BiologicalSex.FEMALE,
    )

    private val sessions = listOf(
        SessionLog("week1-monday", LocalDate.of(2026, 12, 9).toEpochDay(), 9),
        SessionLog("week1-tuesday", LocalDate.of(2026, 12, 1).toEpochDay(), 12),
        SessionLog("week1-monday", LocalDate.of(2026, 12, 7).toEpochDay(), 10),
    )

    @Test
    fun `round trips an export`() {
        val json = ProfileExport.encode(
            profile = profile,
            body = body,
            sessions = sessions,
            today = LocalDate.of(2026, 12, 10),
        )

        val restored = BackupImport.parse(json)

        assertNotNull(restored)
        assertEquals(profile, restored?.profile)
        assertEquals(body, restored?.body)
        assertEquals(
            sessions.sortedByDescending { it.epochDay },
            restored?.sessions,
        )
    }

    @Test
    fun `round trips escaped names and an empty body`() {
        val tricky = profile.copy(name = "A\"B\\C\nD")
        val restored = BackupImport.parse(
            ProfileExport.encode(tricky, null, emptyList(), LocalDate.of(2026, 12, 10)),
        )

        assertEquals(tricky.name, restored?.profile?.name)
        assertNull(restored?.body)
        assertTrue(restored?.sessions?.isEmpty() == true)
    }

    @Test
    fun `rejects a file that is not a Forma backup`() {
        assertNull(BackupImport.parse("""{"app":"Something else","format":1}"""))
    }

    @Test
    fun `rejects malformed json`() {
        assertNull(BackupImport.parse("""{"app":"Forma","""))
    }

    @Test
    fun `rejects a future format`() {
        val json = ProfileExport.encode(profile, body, sessions)
            .replace("\"format\": 1", "\"format\": 2")
        assertNull(BackupImport.parse(json))
    }

    @Test
    fun `missing start keeps the plan moving from the oldest session`() {
        val json = """
            {
              "app": "Forma",
              "format": 1,
              "profile": {
                "name": "Ada",
                "goal": "STRENGTH",
                "experience": "NEW",
                "daysPerWeek": 3,
                "minutesPerSession": 25
              },
              "sessions": [
                {"date": "2026-11-20", "workoutId": "week1-monday", "sets": 9},
                {"date": "2026-11-01", "workoutId": "week1-tuesday", "sets": 12}
              ]
            }
        """.trimIndent()
        val restored = BackupImport.parse(json)
        val today = LocalDate.of(2026, 12, 11)

        assertEquals(
            LocalDate.of(2026, 11, 1).toEpochDay(),
            restored?.planStartEpochDay(today),
        )
    }

    @Test
    fun `missing start with an empty log starts today`() {
        val json = """
            {
              "app": "Forma",
              "format": 1,
              "profile": {
                "name": "Ada",
                "goal": "STRENGTH",
                "experience": "NEW",
                "daysPerWeek": 3,
                "minutesPerSession": 25
              }
            }
        """.trimIndent()
        val restored = BackupImport.parse(json)
        val today = LocalDate.of(2026, 12, 11)

        assertEquals(today.toEpochDay(), restored?.planStartEpochDay(today))
    }

    @Test
    fun `a future session cannot start the plan in the future`() {
        val json = """
            {
              "app": "Forma",
              "format": 1,
              "profile": {
                "name": "Ada",
                "goal": "STRENGTH",
                "experience": "NEW",
                "daysPerWeek": 3,
                "minutesPerSession": 25
              },
              "sessions": [
                {"date": "2027-06-01", "workoutId": "week1-monday", "sets": 9}
              ]
            }
        """.trimIndent()
        val restored = BackupImport.parse(json)
        val today = LocalDate.of(2026, 12, 11)

        assertEquals(today.toEpochDay(), restored?.planStartEpochDay(today))
    }

    @Test
    fun `a future stored start falls back to the oldest kept session`() {
        val json = """
            {
              "app": "Forma",
              "format": 1,
              "profile": {
                "name": "Ada",
                "goal": "STRENGTH",
                "experience": "NEW",
                "daysPerWeek": 3,
                "minutesPerSession": 25,
                "startedOn": "2027-06-01"
              },
              "sessions": [
                {"date": "2026-11-20", "workoutId": "week1-monday", "sets": 9},
                {"date": "2026-11-01", "workoutId": "week1-tuesday", "sets": 12}
              ]
            }
        """.trimIndent()
        val restored = BackupImport.parse(json)
        val today = LocalDate.of(2026, 12, 11)

        assertEquals(
            LocalDate.of(2026, 11, 1).toEpochDay(),
            restored?.planStartEpochDay(today),
        )
    }

    @Test
    fun `a future stored start with no past sessions starts today`() {
        val json = """
            {
              "app": "Forma",
              "format": 1,
              "profile": {
                "name": "Ada",
                "goal": "STRENGTH",
                "experience": "NEW",
                "daysPerWeek": 3,
                "minutesPerSession": 25,
                "startedOn": "2027-06-01"
              }
            }
        """.trimIndent()
        val restored = BackupImport.parse(json)
        val today = LocalDate.of(2026, 12, 11)

        assertEquals(today.toEpochDay(), restored?.planStartEpochDay(today))
    }

    @Test
    fun `a stored start is kept when one exists`() {
        val restored = BackupImport.parse(
            ProfileExport.encode(profile, body, sessions, LocalDate.of(2026, 12, 10)),
        )

        assertEquals(
            profile.createdAtEpochDay,
            restored?.planStartEpochDay(LocalDate.of(2027, 3, 1)),
        )
    }

    @Test
    fun `rejects an unknown goal`() {
        val json = """
            {
              "app": "Forma",
              "format": 1,
              "profile": {
                "name": "Ada",
                "goal": "FLYING",
                "experience": "NEW",
                "daysPerWeek": 3,
                "minutesPerSession": 25
              }
            }
        """.trimIndent()
        assertNull(BackupImport.parse(json))
    }

    @Test
    fun `rejects a plan the interview could not have produced`() {
        val base = """
            {
              "app": "Forma",
              "format": 1,
              "profile": {
                "name": "Ada",
                "goal": "STRENGTH",
                "experience": "NEW",
                "daysPerWeek": %d,
                "minutesPerSession": %d
              }
            }
        """.trimIndent()
        assertNull(BackupImport.parse(base.format(7, 25)))
        assertNull(BackupImport.parse(base.format(1, 25)))
        assertNull(BackupImport.parse(base.format(3, 35)))
        assertNotNull(BackupImport.parse(base.format(3, 25)))
    }

    @Test
    fun `skips damaged session rows`() {
        val json = """
            {
              "app": "Forma",
              "format": 1,
              "profile": {
                "name": "Ada",
                "goal": "STRENGTH",
                "experience": "NEW",
                "daysPerWeek": 3,
                "minutesPerSession": 25
              },
              "sessions": [
                {"date": "2026-12-01", "workoutId": "w", "sets": 5},
                {"date": "not-a-date", "workoutId": "w", "sets": 5},
                {"workoutId": "w", "sets": 5},
                {"date": "2026-12-02", "workoutId": "", "sets": 5},
                {"date": "2026-12-03", "workoutId": "w", "sets": 0},
                {"date": "2026-12-04", "workoutId": "w", "sets": 1000000000}
              ]
            }
        """.trimIndent()

        val restored = BackupImport.parse(json)

        assertEquals(1, restored?.sessions?.size ?: 0)
    }

    @Test
    fun `round trips session snapshots`() {
        val snapshot = SessionLog(
            workoutId = "week1-wednesday",
            epochDay = LocalDate.of(2026, 12, 9).toEpochDay(),
            loggedSets = 7,
            workoutTitle = "Full body / B",
            exercises = listOf(
                SessionExercise("Push-up", 3, "8–10 reps"),
                SessionExercise("Row | hinge; 50%", 2, "30 sec / side"),
            ),
        )
        val restored = BackupImport.parse(
            ProfileExport.encode(profile, body, listOf(snapshot)),
        )
        assertEquals(listOf(snapshot), restored?.sessions)
    }

    @Test
    fun `round trips a backup with no name`() {
        val unnamed = profile.copy(name = "")
        val restored = BackupImport.parse(
            ProfileExport.encode(unnamed, body, sessions),
        )
        assertEquals(unnamed, restored?.profile)
    }

    @Test
    fun `drops a body outside the editable range but keeps the profile`() {
        val json = ProfileExport.encode(
            profile,
            body.copy(heightCm = 40),
            sessions,
        )
        val restored = BackupImport.parse(json)
        assertEquals(profile, restored?.profile)
        assertNull(restored?.body)
    }

    @Test
    fun `accepts body values at the edge of the editable range`() {
        val edge = BodyStats(
            heightCm = BodyStats.HeightCm.first,
            weightKg = BodyStats.WeightKg.last,
            age = BodyStats.Age.first,
            sex = BiologicalSex.MALE,
        )
        val restored = BackupImport.parse(
            ProfileExport.encode(profile, edge, emptyList()),
        )
        assertEquals(edge, restored?.body)
    }

    @Test
    fun `round trips a two-year log with snapshots`() {
        val long = (0 until SessionLogCodec.MaxEntries).map { index ->
            SessionLog(
                workoutId = "week1-monday",
                epochDay = LocalDate.of(2025, 1, 1).toEpochDay() + index,
                loggedSets = 9,
                workoutTitle = "Full body / A",
                exercises = listOf(
                    SessionExercise("Push-up", 3, "8–10 reps"),
                    SessionExercise("Bodyweight squat", 3, "10–12 reps"),
                ),
            )
        }
        val restored = BackupImport.parse(ProfileExport.encode(profile, body, long))
        assertEquals(long.sortedByDescending { it.epochDay }, restored?.sessions)
    }

    @Test
    fun `round trips the largest log the app can hold`() {
        val name = "x".repeat(60)
        val reps = "y".repeat(40)
        val largest = (0 until SessionLogCodec.MaxEntries).map { index ->
            SessionLog(
                workoutId = "week1-monday",
                epochDay = LocalDate.of(2025, 1, 1).toEpochDay() + index,
                loggedSets = 99,
                workoutTitle = "T".repeat(60),
                exercises = List(SessionLogCodec.MaxExercises) {
                    SessionExercise(name, 99, reps)
                },
            )
        }
        val json = ProfileExport.encode(profile, body, largest)
        assertTrue(json.length <= BackupImport.MaxChars)
        assertEquals(
            largest.sortedByDescending { it.epochDay },
            BackupImport.parse(json)?.sessions,
        )
    }

    @Test
    fun `round trips equipment, noise, and fuel days`() {
        val kitted = profile.copy(
            equipment = setOf(Equipment.BANDS, Equipment.DUMBBELLS),
            noise = NoiseTolerance.QUIET,
        )
        val days = listOf(
            DayLog(
                epochDay = LocalDate.of(2026, 12, 9).toEpochDay(),
                meals = listOf(
                    MealEntry(11L, "Oats; berries", 420, 18, 62, 10),
                    MealEntry(12L, "Rice | bowl", 680, 44, 78, 18),
                ),
                waterMl = 1_500,
            ),
            DayLog(
                epochDay = LocalDate.of(2026, 12, 8).toEpochDay(),
                waterMl = 500,
            ),
        )
        val restored = BackupImport.parse(
            ProfileExport.encode(kitted, body, sessions, LocalDate.of(2026, 12, 10), days),
        )

        assertEquals(kitted, restored?.profile)
        assertEquals(days, restored?.days)
    }

    @Test
    fun `older backups without kit or fuel days still restore`() {
        val json = """
            {
              "app": "Forma",
              "format": 1,
              "profile": {
                "name": "Ada",
                "goal": "STRENGTH",
                "experience": "NEW",
                "daysPerWeek": 3,
                "minutesPerSession": 25,
                "startedOn": "2026-11-01"
              }
            }
        """.trimIndent()
        val restored = BackupImport.parse(json)

        assertNotNull(restored)
        assertTrue(restored?.profile?.equipment?.isEmpty() == true)
        assertEquals(NoiseTolerance.SOME, restored?.profile?.noise)
        assertTrue(restored?.days?.isEmpty() == true)
    }

    @Test
    fun `drops damaged fuel rows but keeps the rest`() {
        val json = """
            {
              "app": "Forma",
              "format": 1,
              "profile": {
                "name": "Ada",
                "goal": "STRENGTH",
                "experience": "NEW",
                "daysPerWeek": 3,
                "minutesPerSession": 25
              },
              "days": [
                {"date": "2026-12-09", "waterMl": 500, "meals": [
                  {"id": 1, "name": "Oats", "kcal": 420, "protein": 18, "carbs": 62, "fat": 10},
                  {"id": 0, "name": "Bad id", "kcal": 200},
                  {"id": 2, "name": "", "kcal": 200},
                  {"id": 3, "name": "Huge", "kcal": 999999}
                ]},
                {"date": "not-a-date", "waterMl": 500, "meals": []},
                {"date": "2026-12-08", "waterMl": -1, "meals": []},
                {"date": "2026-12-07", "waterMl": 0, "meals": []}
              ]
            }
        """.trimIndent()
        val restored = BackupImport.parse(json)

        assertEquals(1, restored?.days?.size)
        val day = restored?.days?.single()
        assertEquals(500, day?.waterMl)
        assertEquals(listOf("Oats"), day?.meals?.map { it.name })
    }

    @Test
    fun `rejects unknown kit values instead of failing the whole backup`() {
        val json = """
            {
              "app": "Forma",
              "format": 1,
              "profile": {
                "name": "Ada",
                "goal": "STRENGTH",
                "experience": "NEW",
                "daysPerWeek": 3,
                "minutesPerSession": 25,
                "equipment": ["BANDS", "KETTLEBELL"],
                "noise": "SILENT"
              }
            }
        """.trimIndent()
        val restored = BackupImport.parse(json)

        assertEquals(setOf(Equipment.BANDS), restored?.profile?.equipment)
        assertEquals(NoiseTolerance.SOME, restored?.profile?.noise)
    }

    @Test
    fun `round trips two years of typical fuel logs under the size cap`() {
        val days = (0 until 730).map { index ->
            DayLog(
                epochDay = LocalDate.of(2025, 1, 1).toEpochDay() + index,
                meals = listOf(
                    MealEntry(index * 3L + 1, "Oats and berries", 420, 18, 62, 10),
                    MealEntry(index * 3L + 2, "Chicken rice bowl", 680, 44, 78, 18),
                    MealEntry(index * 3L + 3, "Greek yoghurt", 150, 12, 8, 6),
                ),
                waterMl = 2_000,
            )
        }
        val json = ProfileExport.encode(profile, body, sessions, days = days)
        assertTrue(json.length <= BackupImport.MaxChars)
        assertEquals(days.reversed(), BackupImport.parse(json)?.days)
    }

    @Test
    fun `duplicate meal ids in a day are collapsed so delete removes one meal`() {
        val json = """
            {
              "app": "Forma",
              "format": 1,
              "profile": {
                "name": "Ada",
                "goal": "STRENGTH",
                "experience": "NEW",
                "daysPerWeek": 3,
                "minutesPerSession": 25
              },
              "days": [
                {"date": "2026-12-09", "waterMl": 0, "meals": [
                  {"id": 7, "name": "Oats", "kcal": 420},
                  {"id": 7, "name": "Copy of oats", "kcal": 100},
                  {"id": 8, "name": "Toast", "kcal": 180}
                ]}
              ]
            }
        """.trimIndent()
        val restored = BackupImport.parse(json)
        val day = restored?.days?.single()

        assertEquals(listOf("Oats", "Toast"), day?.meals?.map { it.name })
        assertEquals(2, day?.meals?.map { it.id }?.distinct()?.size)
        assertEquals(1, day?.withoutMeal(7)?.meals?.size)
    }

    @Test
    fun `rejects oversized input`() {
        assertNull(BackupImport.parse("x".repeat(BackupImport.MaxChars + 1)))
    }

    @Test
    fun `rejects deeply nested json instead of exhausting the stack`() {
        val nested = "[".repeat(5_000) + "]".repeat(5_000)
        val json = """
            {
              "app": "Forma",
              "format": 1,
              "profile": {
                "name": "Ada",
                "goal": "STRENGTH",
                "experience": "NEW",
                "daysPerWeek": 3,
                "minutesPerSession": 25
              },
              "ignored": $nested
            }
        """.trimIndent()
        assertNull(BackupImport.parse(json))
    }

    @Test
    fun `round trips weights and session durations`() {
        val timed = sessions
            .sortedByDescending { it.epochDay }
            .mapIndexed { index, session ->
                session.copy(durationSec = 600 + index * 15)
            }
        val weights = listOf(
            WeightEntry(LocalDate.of(2026, 11, 15).toEpochDay(), 71),
            WeightEntry(LocalDate.of(2026, 11, 20).toEpochDay(), 69),
        )
        val json = ProfileExport.encode(
            profile = profile,
            body = body,
            sessions = timed,
            today = LocalDate.of(2026, 12, 10),
            weights = weights,
        )
        val restored = BackupImport.parse(json)

        assertEquals(timed, restored?.sessions)
        assertEquals(weights, restored?.weightHistory)
    }

    @Test
    fun `backups without durations or weights keep defaults`() {
        val json = """
            {
              "app": "Forma",
              "format": 1,
              "profile": {
                "name": "Ada",
                "goal": "STRENGTH",
                "experience": "NEW",
                "daysPerWeek": 3,
                "minutesPerSession": 25
              },
              "sessions": [
                {"date": "2026-12-09", "workoutId": "week1-monday", "sets": 9}
              ]
            }
        """.trimIndent()
        val restored = BackupImport.parse(json)

        assertEquals(0, restored?.sessions?.single()?.durationSec)
        assertTrue(restored?.weightHistory?.isEmpty() == true)
    }

    @Test
    fun `bad weight rows are skipped and repeated days keep the last value`() {
        val json = """
            {
              "app": "Forma",
              "format": 1,
              "profile": {
                "name": "Ada",
                "goal": "STRENGTH",
                "experience": "NEW",
                "daysPerWeek": 3,
                "minutesPerSession": 25
              },
              "sessions": [
                {"date": "2026-12-09", "workoutId": "week1-monday", "sets": 9, "durationSec": -5},
                {"date": "2026-12-08", "workoutId": "week1-monday", "sets": 8, "durationSec": 999999},
                {"date": "2026-12-07", "workoutId": "week1-monday", "sets": 7, "durationSec": 1800}
              ],
              "weights": [
                {"date": "2026-11-15", "weightKg": 71},
                {"date": "2026-11-15", "weightKg": 70},
                {"date": "2026-11-16", "weightKg": 999},
                {"date": "bad", "weightKg": 70},
                {"weightKg": 70}
              ]
            }
        """.trimIndent()
        val restored = BackupImport.parse(json)

        assertEquals(
            listOf(WeightEntry(LocalDate.of(2026, 11, 15).toEpochDay(), 70)),
            restored?.weightHistory,
        )
        val durations = restored?.sessions?.associate { it.epochDay to it.durationSec }
        assertEquals(0, durations?.get(LocalDate.of(2026, 12, 9).toEpochDay()))
        assertEquals(0, durations?.get(LocalDate.of(2026, 12, 8).toEpochDay()))
        assertEquals(1800, durations?.get(LocalDate.of(2026, 12, 7).toEpochDay()))
    }
}
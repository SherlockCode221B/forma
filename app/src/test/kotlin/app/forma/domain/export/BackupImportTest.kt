package app.forma.domain.export

import app.forma.domain.model.BiologicalSex
import app.forma.domain.model.BodyStats
import app.forma.domain.model.Experience
import app.forma.domain.model.Goal
import app.forma.domain.model.SessionExercise
import app.forma.domain.model.SessionLog
import app.forma.domain.model.UserProfile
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
        minutesPerSession = 35,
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
                {"date": "2026-12-03", "workoutId": "w", "sets": 0}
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
}
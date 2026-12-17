package app.forma.domain.export

import app.forma.domain.model.BiologicalSex
import app.forma.domain.model.BodyStats
import app.forma.domain.model.Experience
import app.forma.domain.model.Goal
import app.forma.domain.model.SessionExercise
import app.forma.domain.model.SessionLog
import app.forma.domain.model.UserProfile
import app.forma.domain.model.WeightEntry
import java.time.LocalDate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileExportTest {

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

    private fun encode(
        profile: UserProfile = this.profile,
        body: BodyStats? = this.body,
        sessions: List<SessionLog> = this.sessions,
    ): String = ProfileExport.encode(
        profile = profile,
        body = body,
        sessions = sessions,
        today = LocalDate.of(2026, 12, 10),
    )

    @Test
    fun `writes identity, preferences, and dates`() {
        val text = encode()
        assertTrue(text.contains("\"name\": \"Ada\""))
        assertTrue(text.contains("\"goal\": \"STRENGTH\""))
        assertTrue(text.contains("\"experience\": \"RETURNING\""))
        assertTrue(text.contains("\"daysPerWeek\": 4"))
        assertTrue(text.contains("\"minutesPerSession\": 40"))
        assertTrue(text.contains("\"startedOn\": \"2026-11-01\""))
        assertTrue(text.contains("\"exportedOn\": \"2026-12-10\""))
    }

    @Test
    fun `writes body stats`() {
        val text = encode()
        assertTrue(text.contains("\"heightCm\": 170"))
        assertTrue(text.contains("\"weightKg\": 64"))
        assertTrue(text.contains("\"age\": 33"))
        assertTrue(text.contains("\"sex\": \"FEMALE\""))
    }

    @Test
    fun `omits body stats that were never entered`() {
        val text = encode(body = null)
        assertTrue(text.contains("\"body\": null"))
        assertTrue(text.contains("\"sessions\": ["))
    }

    @Test
    fun `orders sessions newest first`() {
        val text = encode()
        val newest = text.indexOf("2026-12-09")
        val middle = text.indexOf("2026-12-07")
        val oldest = text.indexOf("2026-12-01")
        assertTrue(newest in 0..<middle)
        assertTrue(middle in 0..<oldest)
        assertTrue(text.contains("\"sets\": 9"))
    }

    @Test
    fun `writes the session snapshot and escapes it`() {
        val snapshot = SessionLog(
            workoutId = "week1-monday",
            epochDay = LocalDate.of(2026, 12, 9).toEpochDay(),
            loggedSets = 9,
            workoutTitle = "Full \"body\" / A",
            exercises = listOf(
                SessionExercise("Push-up", 3, "8–10 reps"),
                SessionExercise("Row\\hinge", 2, "30 sec / side"),
            ),
        )
        val text = encode(sessions = listOf(snapshot))
        assertTrue(text.contains("\"title\": \"Full \\\"body\\\" / A\""))
        assertTrue(text.contains("\"name\": \"Row\\\\hinge\""))
        assertTrue(text.contains("\"exercises\": ["))
    }

    @Test
    fun `encodes an empty log`() {
        val text = encode(sessions = emptyList())
        assertTrue(text.contains("\"sessions\": []"))
    }

    @Test
    fun `escapes quotes, slashes, and control characters`() {
        val text = encode(profile = profile.copy(name = "A\"B\\C\nD"))
        assertTrue(text.contains("\"name\": \"A\\\"B\\\\C\\nD\""))
    }

    @Test
    fun `skips the start date when it is unknown`() {
        val text = encode(profile = profile.copy(createdAtEpochDay = 0L))
        assertFalse(text.contains("startedOn"))
    }

    @Test
    fun `writes a session duration only when it was recorded`() {
        val timed = SessionLog(
            workoutId = "week1-monday",
            epochDay = LocalDate.of(2026, 12, 9).toEpochDay(),
            loggedSets = 9,
            durationSec = 1_545,
        )
        assertTrue(encode(sessions = listOf(timed)).contains("\"durationSec\": 1545"))
        assertFalse(encode().contains("durationSec"))
    }

    @Test
    fun `writes body weight history oldest first`() {
        val text = ProfileExport.encode(
            profile = profile,
            body = body,
            sessions = sessions,
            today = LocalDate.of(2026, 12, 10),
            weights = listOf(
                WeightEntry(LocalDate.of(2026, 11, 20).toEpochDay(), 69),
                WeightEntry(LocalDate.of(2026, 11, 15).toEpochDay(), 71),
            ),
        )
        assertTrue(text.contains("\"weights\": ["))
        assertTrue(text.contains("{\"date\": \"2026-11-15\", \"weightKg\": 71}"))
        val older = text.indexOf("2026-11-15")
        val newer = text.indexOf("2026-11-20")
        assertTrue(older in 0..<newer)
    }

    @Test
    fun `writes an empty weights list when there is no history`() {
        assertTrue(encode().contains("\"weights\": []"))
    }
}

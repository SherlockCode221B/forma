package app.forma.data

import app.forma.domain.model.SessionExercise
import app.forma.domain.model.SessionLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionLogCodecTest {

    @Test
    fun roundTripsSessions() {
        val sessions = listOf(
            SessionLog(workoutId = "week1-monday", epochDay = 20_700, loggedSets = 9),
            SessionLog(workoutId = "week1-wednesday", epochDay = 20_695, loggedSets = 12),
        )
        assertEquals(sessions, SessionLogCodec.decode(SessionLogCodec.encode(sessions)))
    }

    @Test
    fun `round trips ids containing delimiters`() {
        val sessions = listOf(
            SessionLog(workoutId = "week1|monday;night%2", epochDay = 20_700, loggedSets = 9),
            SessionLog(workoutId = "100% effort", epochDay = 20_695, loggedSets = 12),
        )
        assertEquals(sessions, SessionLogCodec.decode(SessionLogCodec.encode(sessions)))
    }

    @Test
    fun `decodes rows written before escaping existed`() {
        val raw = "week1-monday|20700|9;week1-wednesday|20695|12"
        assertEquals(
            listOf(
                SessionLog(workoutId = "week1-monday", epochDay = 20_700, loggedSets = 9),
                SessionLog(workoutId = "week1-wednesday", epochDay = 20_695, loggedSets = 12),
            ),
            SessionLogCodec.decode(raw),
        )
    }

    @Test
    fun `keeps literal percent signs from older rows`() {
        val raw = "100% effort|20700|9;week%ZZ|20695|9"
        assertEquals(
            listOf(
                SessionLog(workoutId = "100% effort", epochDay = 20_700, loggedSets = 9),
                SessionLog(workoutId = "week%ZZ", epochDay = 20_695, loggedSets = 9),
            ),
            SessionLogCodec.decode(raw),
        )
    }

    @Test
    fun `round trips the workout snapshot`() {
        val sessions = listOf(
            SessionLog(
                workoutId = "week1-monday",
                epochDay = 20_700,
                loggedSets = 9,
                workoutTitle = "Full body / A",
                exercises = listOf(
                    SessionExercise("Push-up", 3, "8–10 reps"),
                    SessionExercise("Row | hinge; 50%", 2, "30 sec / side^~"),
                ),
            ),
        )
        assertEquals(sessions, SessionLogCodec.decode(SessionLogCodec.encode(sessions)))
    }

    @Test
    fun `drops unreadable snapshot exercises but keeps the session`() {
        val raw = "week1-monday|20700|9|Full body / A|Push-up~3~8 reps~broken^Row~2~10 reps"
        val decoded = SessionLogCodec.decode(raw)
        assertEquals(1, decoded.size)
        assertEquals("Full body / A", decoded.first().workoutTitle)
        assertEquals(listOf(SessionExercise("Row", 2, "10 reps")), decoded.first().exercises)
    }

    @Test
    fun `keeps a two-year log intact`() {
        val sessions = (0 until SessionLogCodec.MaxEntries).map { index ->
            SessionLog(
                workoutId = "week1-monday",
                epochDay = 20_000L + index,
                loggedSets = 9,
                workoutTitle = "Full body / A",
                exercises = listOf(SessionExercise("Push-up", 3, "8–10 reps")),
            )
        }
        assertEquals(sessions, SessionLogCodec.decode(SessionLogCodec.encode(sessions)))
    }

    @Test
    fun emptyInputDecodesToEmptyList() {
        assertTrue(SessionLogCodec.decode(null).isEmpty())
        assertTrue(SessionLogCodec.decode("").isEmpty())
    }

    @Test
    fun skipsMalformedEntriesButKeepsGoodOnes() {
        val raw = "week1-monday|20700|9;broken;week1-friday|x|7;week1-wednesday|20695|12"
        assertEquals(
            listOf(
                SessionLog(workoutId = "week1-monday", epochDay = 20_700, loggedSets = 9),
                SessionLog(workoutId = "week1-wednesday", epochDay = 20_695, loggedSets = 12),
            ),
            SessionLogCodec.decode(raw),
        )
    }

    @Test
    fun encodeKeepsNewestFirst() {
        val newest = SessionLog(workoutId = "week1-monday", epochDay = 20_700, loggedSets = 9)
        val older = SessionLog(workoutId = "week1-friday", epochDay = 20_690, loggedSets = 4)
        val encoded = SessionLogCodec.encode(listOf(newest, older))
        assertTrue(encoded.startsWith("week1-monday"))
        assertEquals(listOf(newest, older), SessionLogCodec.decode(encoded))
    }

    @Test
    fun `round trips the stopwatch duration`() {
        val sessions = listOf(
            SessionLog(
                workoutId = "week1-monday",
                epochDay = 20_700,
                loggedSets = 9,
                workoutTitle = "Full body / A",
                exercises = listOf(SessionExercise("Push-up", 3, "8–10 reps")),
                durationSec = 1_545,
            ),
            SessionLog(workoutId = "week1-wednesday", epochDay = 20_695, loggedSets = 12, durationSec = 3_600),
        )
        assertEquals(sessions, SessionLogCodec.decode(SessionLogCodec.encode(sessions)))
    }

    @Test
    fun `rows without a duration decode as zero`() {
        val raw = "week1-monday|20700|9|Full body / A|Push-up~3~8 reps"
        val decoded = SessionLogCodec.decode(raw).single()
        assertEquals(0, decoded.durationSec)
        assertEquals("Full body / A", decoded.workoutTitle)
    }

    @Test
    fun `malformed or out-of-range durations fall back to zero and encode clamps`() {
        assertEquals(0, SessionLogCodec.decode("week1-monday|20700|9|||oops").single().durationSec)
        assertEquals(0, SessionLogCodec.decode("week1-monday|20700|9|||-5").single().durationSec)
        assertEquals(0, SessionLogCodec.decode("week1-monday|20700|9|||90000").single().durationSec)
        val tooLong = SessionLog("week1-monday", 20_700, 9, durationSec = 999_999)
        assertEquals(
            SessionLog.MaxDurationSec,
            SessionLogCodec.decode(SessionLogCodec.encode(listOf(tooLong))).single().durationSec,
        )
    }
}

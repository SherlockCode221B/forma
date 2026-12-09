package app.forma.data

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
}

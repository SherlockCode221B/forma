package app.forma.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class SessionClockTest {

    @Test
    fun `elapsed is zero before the session starts`() {
        assertEquals(0, SessionClock.elapsedSeconds(1_000L, 1_000L))
        assertEquals(0, SessionClock.elapsedSeconds(1_000L, 900L))
        assertEquals(0, SessionClock.elapsedSeconds(0L, 5_000L))
    }

    @Test
    fun `elapsed counts whole seconds and caps at a day`() {
        assertEquals(25, SessionClock.elapsedSeconds(10_000L, 35_900L))
        assertEquals(
            SessionLog.MaxDurationSec,
            SessionClock.elapsedSeconds(1_000L, 1_000L + 200_000_000L),
        )
    }

    @Test
    fun `formats minutes and hours`() {
        assertEquals("00:00", SessionClock.format(0))
        assertEquals("00:59", SessionClock.format(59))
        assertEquals("01:00", SessionClock.format(60))
        assertEquals("25:45", SessionClock.format(1_545))
        assertEquals("59:59", SessionClock.format(3_599))
        assertEquals("1:00:00", SessionClock.format(3_600))
        assertEquals("1:00:01", SessionClock.format(3_601))
        assertEquals("24:00:00", SessionClock.format(86_400))
        assertEquals("00:00", SessionClock.format(-5))
        assertEquals("24:00:00", SessionClock.format(90_000))
    }

    @Test
    fun `minutes round to the nearest whole minute`() {
        assertEquals(0, SessionClock.minutes(0))
        assertEquals(1, SessionClock.minutes(10))
        assertEquals(1, SessionClock.minutes(29))
        assertEquals(1, SessionClock.minutes(30))
        assertEquals(25, SessionClock.minutes(1_500))
        assertEquals(26, SessionClock.minutes(1_545))
        assertEquals(1440, SessionClock.minutes(86_400))
    }

    @Test
    fun `summary is compact for the diary`() {
        assertEquals("", SessionClock.summary(0))
        assertEquals("1 MIN", SessionClock.summary(20))
        assertEquals("26 MIN", SessionClock.summary(1_545))
        assertEquals("1H 00M", SessionClock.summary(3_590))
        assertEquals("1H 05M", SessionClock.summary(3_900))
        assertEquals("2H 03M", SessionClock.summary(7_400))
        assertEquals("24H 00M", SessionClock.summary(99_999))
    }
}

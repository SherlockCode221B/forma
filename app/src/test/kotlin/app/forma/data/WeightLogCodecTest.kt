package app.forma.data

import app.forma.domain.model.WeightEntry
import app.forma.domain.model.WeightTrend
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeightLogCodecTest {

    @Test
    fun roundTripsWeightsOldestFirst() {
        val entries = listOf(
            WeightEntry(20_010, 68),
            WeightEntry(20_000, 72),
            WeightEntry(20_005, 70),
        )
        assertEquals(
            listOf(WeightEntry(20_000, 72), WeightEntry(20_005, 70), WeightEntry(20_010, 68)),
            WeightLogCodec.decode(WeightLogCodec.encode(entries)),
        )
    }

    @Test
    fun `skips malformed rows and out-of-range weights`() {
        val raw = "20000|70;broken;20001|999;20002|68|extra;0|70;20003|x;20004|66"
        assertEquals(
            listOf(WeightEntry(20_000, 70), WeightEntry(20_004, 66)),
            WeightLogCodec.decode(raw),
        )
    }

    @Test
    fun `newest entry wins for a repeated day`() {
        val raw = "20000|70;20000|69"
        assertEquals(listOf(WeightEntry(20_000, 69)), WeightLogCodec.decode(raw))
    }

    @Test
    fun `caps a long history`() {
        val entries = (1..(WeightTrend.MaxEntries + 10)).map { index ->
            WeightEntry(20_000L + index, 70)
        }
        val decoded = WeightLogCodec.decode(WeightLogCodec.encode(entries))
        assertEquals(WeightTrend.MaxEntries, decoded.size)
        assertEquals(20_000L + WeightTrend.MaxEntries + 10, decoded.last().epochDay)
    }

    @Test
    fun emptyInputDecodesToEmptyList() {
        assertTrue(WeightLogCodec.decode(null).isEmpty())
        assertTrue(WeightLogCodec.decode("").isEmpty())
    }
}

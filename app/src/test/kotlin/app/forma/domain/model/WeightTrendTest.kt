package app.forma.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WeightTrendTest {

    @Test
    fun `record replaces the same day and keeps entries oldest first`() {
        val entries = listOf(
            WeightEntry(epochDay = 20_010, weightKg = 70),
            WeightEntry(epochDay = 20_000, weightKg = 72),
        )
        val updated = WeightTrend.record(entries, WeightEntry(epochDay = 20_010, weightKg = 69))
        assertEquals(
            listOf(
                WeightEntry(20_000, 72),
                WeightEntry(20_010, 69),
            ),
            updated,
        )
    }

    @Test
    fun `record clamps weight into the body range and ignores bad days`() {
        val low = WeightTrend.record(emptyList(), WeightEntry(20_000, 5))
        assertEquals(BodyStats.WeightKg.first, low.single().weightKg)
        val high = WeightTrend.record(emptyList(), WeightEntry(20_000, 999))
        assertEquals(BodyStats.WeightKg.last, high.single().weightKg)
        assertEquals(
            listOf(WeightEntry(20_000, 70)),
            WeightTrend.record(listOf(WeightEntry(20_000, 70)), WeightEntry(0, 65)),
        )
    }

    @Test
    fun `normalize drops invalid rows, newest wins per day, and caps the list`() {
        val entries = listOf(
            WeightEntry(0, 70),
            WeightEntry(20_002, 10),
            WeightEntry(20_003, 68),
            WeightEntry(20_003, 67),
            WeightEntry(20_001, 72),
            WeightEntry(20_001, 71),
        )
        assertEquals(
            listOf(
                WeightEntry(20_001, 71),
                WeightEntry(20_003, 67),
            ),
            WeightTrend.normalize(entries),
        )

        val long = (1..(WeightTrend.MaxEntries + 20)).map { index ->
            WeightEntry(epochDay = 20_000L + index, weightKg = 70)
        }
        val trimmed = WeightTrend.normalize(long)
        assertEquals(WeightTrend.MaxEntries, trimmed.size)
        assertEquals(20_000L + WeightTrend.MaxEntries + 20, trimmed.last().epochDay)
    }

    @Test
    fun `change needs two check-ins and reports direction`() {
        assertNull(WeightTrend.change(emptyList()))
        assertNull(WeightTrend.change(listOf(WeightEntry(20_000, 70))))
        assertEquals(-2, WeightTrend.change(listOf(WeightEntry(20_000, 70), WeightEntry(20_010, 68))))
        assertEquals(3, WeightTrend.change(listOf(WeightEntry(20_010, 73), WeightEntry(20_000, 70))))
        assertEquals(0, WeightTrend.change(listOf(WeightEntry(20_000, 70), WeightEntry(20_010, 70))))
    }
}

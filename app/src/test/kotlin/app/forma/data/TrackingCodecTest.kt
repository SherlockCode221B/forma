package app.forma.data

import app.forma.domain.model.DayLog
import app.forma.domain.model.MealEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrackingCodecTest {

    private val breakfast = MealEntry(
        id = 1_700_000_000_001L,
        name = "Oats and berries",
        calories = 420,
        proteinG = 18,
        carbsG = 62,
        fatG = 10,
    )

    private val dinner = MealEntry(
        id = 1_700_000_000_002L,
        name = "Chicken rice bowl",
        calories = 680,
        proteinG = 44,
        carbsG = 78,
        fatG = 18,
    )

    @Test
    fun roundTripsDaysAndMeals() {
        val days = listOf(
            DayLog(epochDay = 20_700, meals = listOf(breakfast, dinner), waterMl = 1_500),
            DayLog(epochDay = 20_699, meals = emptyList(), waterMl = 750),
        )
        assertEquals(days, TrackingCodec.decode(TrackingCodec.encode(days)))
    }

    @Test
    fun `round trips names containing delimiters`() {
        val awkward = listOf(
            breakfast.copy(name = "Pasta; salad | garlic^~50%"),
            dinner.copy(name = "Rice~bowl"),
        )
        val day = DayLog(epochDay = 20_700, meals = awkward, waterMl = 250)
        assertEquals(
            listOf(day),
            TrackingCodec.decode(TrackingCodec.encode(listOf(day))),
        )
    }

    @Test
    fun `keeps literal percent signs from older rows`() {
        val raw = "20700|250|1~100% effort~420~18~62~10"
        assertEquals(
            listOf(
                DayLog(
                    epochDay = 20_700,
                    meals = listOf(breakfast.copy(id = 1L, name = "100% effort")),
                    waterMl = 250,
                ),
            ),
            TrackingCodec.decode(raw),
        )
    }

    @Test
    fun `empty input decodes to nothing`() {
        assertTrue(TrackingCodec.decode(null).isEmpty())
        assertTrue(TrackingCodec.decode("").isEmpty())
    }

    @Test
    fun `days with no meals and no water are not written`() {
        val days = listOf(
            DayLog(epochDay = 20_700),
            DayLog(epochDay = 20_699, waterMl = 500),
        )
        assertEquals("20699|500|", TrackingCodec.encode(days))
    }

    @Test
    fun `drops a broken meal but keeps the rest of the day`() {
        val raw = "20700|500|1~Oats~420~18~62~10^broken^2~Rice~680~44~78~18"
        assertEquals(
            listOf(
                DayLog(
                    epochDay = 20_700,
                    meals = listOf(
                        breakfast.copy(id = 1L, name = "Oats"),
                        dinner.copy(id = 2L, name = "Rice"),
                    ),
                    waterMl = 500,
                ),
            ),
            TrackingCodec.decode(raw),
        )
    }

    @Test
    fun `skips malformed days but keeps good ones`() {
        val raw = "nope|500|;20700|x|;20699|250|"
        assertEquals(
            listOf(DayLog(epochDay = 20_699, waterMl = 250)),
            TrackingCodec.decode(raw),
        )
    }

    @Test
    fun `refuses values outside the allowed ranges`() {
        val raw = "20700|${DayLog.MaxWaterMl + 1}|;20699|-1|;20698|500|1~Oats~${DayLog.MaxMealCalories + 1}~0~0~0"
        assertEquals(
            listOf(DayLog(epochDay = 20_698, waterMl = 500)),
            TrackingCodec.decode(raw),
        )
    }

    @Test
    fun `clamps oversized values on encode`() {
        val day = DayLog(
            epochDay = 20_700,
            meals = listOf(
                breakfast.copy(
                    name = "x".repeat(DayLog.MaxNameLength + 40),
                    calories = DayLog.MaxMealCalories + 500,
                    proteinG = DayLog.MaxMacroGrams + 5,
                ),
            ),
            waterMl = DayLog.MaxWaterMl + 1_000,
        )
        val decoded = TrackingCodec.decode(TrackingCodec.encode(listOf(day))).single()
        assertEquals(DayLog.MaxWaterMl, decoded.waterMl)
        assertEquals(DayLog.MaxNameLength, decoded.meals.single().name.length)
        assertEquals(DayLog.MaxMealCalories, decoded.meals.single().calories)
        assertEquals(DayLog.MaxMacroGrams, decoded.meals.single().proteinG)
    }

    @Test
    fun `keeps only the newest two years of days`() {
        val days = (0 until TrackingCodec.MaxDays + 5).map { index ->
            DayLog(epochDay = 20_000L + index, waterMl = 250)
        }
        assertEquals(
            TrackingCodec.MaxDays,
            TrackingCodec.decode(TrackingCodec.encode(days)).size,
        )
    }
}

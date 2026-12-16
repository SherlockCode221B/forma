package app.forma.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class DayLogTest {

    private val breakfast = MealEntry(1L, "Oats", 420, 18, 62, 10)
    private val lunch = MealEntry(2L, "Rice bowl", 680, 44, 78, 18)

    @Test
    fun `withMeal replaces a meal in place without changing its position`() {
        val day = DayLog(epochDay = 20_700, meals = listOf(breakfast, lunch))
        val updated = day.withMeal(breakfast.copy(name = "Oats and berries", calories = 500))

        assertEquals(2, updated.meals.size)
        assertEquals("Oats and berries", updated.meals[0].name)
        assertEquals(500, updated.calories - lunch.calories)
        assertEquals(lunch, updated.meals[1])
    }

    @Test
    fun `withMeal appends a new meal`() {
        val day = DayLog(epochDay = 20_700, meals = listOf(breakfast))
        val updated = day.withMeal(lunch)

        assertEquals(listOf(breakfast, lunch), updated.meals)
        assertEquals(1_100, updated.calories)
    }

    @Test
    fun `recent meals picks newest days first and collapses repeats`() {
        val older = DayLog(
            epochDay = 20_700,
            meals = listOf(MealEntry(1L, "Oats", 420, 18, 62, 10)),
        )
        val newer = DayLog(
            epochDay = 20_701,
            meals = listOf(
                MealEntry(2L, "Rice bowl", 680, 44, 78, 18),
                MealEntry(3L, "Oats", 420, 18, 62, 10),
            ),
        )

        val recent = recentMeals(listOf(older, newer))

        assertEquals(listOf("Oats", "Rice bowl"), recent.map { it.name })
        assertEquals(listOf(3L, 2L), recent.map { it.id })
    }

    @Test
    fun `recent meals respects the limit and skips empty meals`() {
        val day = DayLog(
            epochDay = 20_700,
            meals = listOf(
                MealEntry(1L, "", 100),
                MealEntry(2L, "Zero", 0),
                MealEntry(3L, "A", 100),
                MealEntry(4L, "B", 200),
                MealEntry(5L, "C", 300),
            ),
        )

        assertEquals(listOf("C", "B"), recentMeals(listOf(day), limit = 2).map { it.name })
        assertEquals(emptyList<MealEntry>(), recentMeals(listOf(day), limit = 0))
    }

    @Test
    fun `withMeal keeps the meal cap when appending`() {
        val meals = (1..DayLog.MaxMeals).map { id ->
            MealEntry(id.toLong(), "Meal $id", 100)
        }
        val day = DayLog(epochDay = 20_700, meals = meals)
        val updated = day.withMeal(MealEntry(999L, "Extra", 200))

        assertEquals(DayLog.MaxMeals, updated.meals.size)
        assertEquals(999L, updated.meals.last().id)
        assertEquals(2L, updated.meals.first().id)
    }
}

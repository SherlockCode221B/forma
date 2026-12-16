package app.forma.domain.model

/** One food entry on a day. Macros are optional; calories are the headline. */
data class MealEntry(
    val id: Long,
    val name: String,
    val calories: Int,
    val proteinG: Int = 0,
    val carbsG: Int = 0,
    val fatG: Int = 0,
)

/**
 * Everything tracked on one calendar day: the meals eaten and the water
 * drunk. Finished sessions live in [SessionLog] so the training diary and the
 * daily totals stay independent.
 */
data class DayLog(
    val epochDay: Long,
    val meals: List<MealEntry> = emptyList(),
    val waterMl: Int = 0,
) {
    val calories: Int get() = meals.sumOf { it.calories }
    val proteinG: Int get() = meals.sumOf { it.proteinG }
    val carbsG: Int get() = meals.sumOf { it.carbsG }
    val fatG: Int get() = meals.sumOf { it.fatG }
    val glasses: Int get() = waterMl / WaterStepMl

    fun withoutMeal(id: Long): DayLog =
        copy(meals = meals.filterNot { it.id == id })

    companion object {
        const val WaterStepMl: Int = 250
        const val WaterGoalMl: Int = 2_000
        const val MaxWaterMl: Int = 10_000
        const val MaxMeals: Int = 40
        const val MaxMealCalories: Int = 5_000
        const val MaxMacroGrams: Int = 500
        const val MaxNameLength: Int = 40
    }
}

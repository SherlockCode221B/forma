package app.forma.data

import app.forma.domain.model.DayLog
import app.forma.domain.model.MealEntry

/**
 * On-device encoding for daily fuel and water. Rows are separated by `;`,
 * fields by `|`, meals by `^`, and meal parts by `~`.
 *
 * Layout: `epochDay|waterMl|id~name~kcal~protein~carbs~fat^...`
 *
 * Malformed meals are skipped so one bad row cannot lose a day. A day with no
 * meals and no water is not written.
 */
object TrackingCodec {

    /** Two years of days; enough to outlive any block without unbounded growth. */
    const val MaxDays: Int = 730

    private const val DAY = ';'
    private const val FIELD = '|'
    private const val MEAL = '^'
    private const val PART = '~'

    fun encode(days: List<DayLog>): String =
        days.asSequence()
            .filter { it.meals.isNotEmpty() || it.waterMl > 0 }
            .take(MaxDays)
            .joinToString(DAY.toString()) { day ->
                buildString {
                    append(day.epochDay)
                    append(FIELD)
                    append(day.waterMl.coerceIn(0, DayLog.MaxWaterMl))
                    append(FIELD)
                    append(
                        day.meals.take(DayLog.MaxMeals).joinToString(MEAL.toString()) { meal ->
                            buildString {
                                append(meal.id)
                                append(PART)
                                append(
                                    FieldCodec.escape(
                                        meal.name.take(DayLog.MaxNameLength),
                                        DAY,
                                        FIELD,
                                        MEAL,
                                        PART,
                                    ),
                                )
                                append(PART)
                                append(meal.calories.coerceIn(0, DayLog.MaxMealCalories))
                                append(PART)
                                append(meal.proteinG.coerceIn(0, DayLog.MaxMacroGrams))
                                append(PART)
                                append(meal.carbsG.coerceIn(0, DayLog.MaxMacroGrams))
                                append(PART)
                                append(meal.fatG.coerceIn(0, DayLog.MaxMacroGrams))
                            }
                        },
                    )
                }
            }

    fun decode(raw: String?): List<DayLog> =
        raw.orEmpty()
            .split(DAY)
            .mapNotNull(::decodeDay)

    private fun decodeDay(entry: String): DayLog? {
        val parts = entry.split(FIELD)
        if (parts.size < 3) return null
        val epochDay = parts[0].toLongOrNull()?.takeIf { it > 0L } ?: return null
        val water = parts[1].toIntOrNull()?.takeIf { it in 0..DayLog.MaxWaterMl }
            ?: return null
        val meals = parts[2]
            .split(MEAL)
            .mapNotNull(::decodeMeal)
            .take(DayLog.MaxMeals)
        if (meals.isEmpty() && water == 0) return null
        return DayLog(epochDay = epochDay, meals = meals, waterMl = water)
    }

    private fun decodeMeal(encoded: String): MealEntry? {
        if (encoded.isBlank()) return null
        val parts = encoded.split(PART)
        if (parts.size != 6) return null
        val id = parts[0].toLongOrNull()?.takeIf { it > 0L } ?: return null
        val name = FieldCodec.unescape(parts[1]).take(DayLog.MaxNameLength)
        val calories = parts[2].toIntOrNull()
            ?.takeIf { it in 0..DayLog.MaxMealCalories } ?: return null
        val protein = parts[3].toIntOrNull()
            ?.takeIf { it in 0..DayLog.MaxMacroGrams } ?: return null
        val carbs = parts[4].toIntOrNull()
            ?.takeIf { it in 0..DayLog.MaxMacroGrams } ?: return null
        val fat = parts[5].toIntOrNull()
            ?.takeIf { it in 0..DayLog.MaxMacroGrams } ?: return null
        if (name.isBlank()) return null
        return MealEntry(
            id = id,
            name = name,
            calories = calories,
            proteinG = protein,
            carbsG = carbs,
            fatG = fat,
        )
    }
}

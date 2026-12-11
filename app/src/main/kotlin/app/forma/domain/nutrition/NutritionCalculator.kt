package app.forma.domain.nutrition

import app.forma.domain.model.BiologicalSex
import app.forma.domain.model.BodyStats
import app.forma.domain.model.Goal
import app.forma.domain.model.MacroTargets
import app.forma.domain.model.UserProfile
import kotlin.math.roundToInt

/**
 * Mifflin-St Jeor for resting burn, an activity factor from training days,
 * and a gentle goal adjustment. Protein is bodyweight-driven, fat gets a
 * floor, and carbohydrate fills what is left. No food database, no syncing.
 *
 * Extremes are clamped so the reported macros always fit inside the calorie
 * target: an aggressive cut is never allowed below a safe floor, and no
 * single macro can crowd the others out.
 */
object NutritionCalculator {

    private const val FemaleCalorieFloor = 1200
    private const val MaleCalorieFloor = 1500

    fun targets(profile: UserProfile, stats: BodyStats): MacroTargets {
        val bmr = 10.0 * stats.weightKg +
            6.25 * stats.heightCm -
            5.0 * stats.age +
            if (stats.sex == BiologicalSex.MALE) 5.0 else -161.0

        val activity = when {
            profile.daysPerWeek <= 2 -> 1.35
            profile.daysPerWeek == 3 -> 1.45
            profile.daysPerWeek == 4 -> 1.55
            profile.daysPerWeek == 5 -> 1.65
            else -> 1.75
        }

        val goalFactor = when (profile.goal) {
            Goal.FAT_LOSS -> 0.85
            Goal.STRENGTH -> 1.05
            Goal.ENERGY, Goal.MOBILITY -> 1.0
        }

        val floor = if (stats.sex == BiologicalSex.MALE) {
            MaleCalorieFloor
        } else {
            FemaleCalorieFloor
        }
        val estimate = ((bmr * activity * goalFactor) / 10.0).roundToInt() * 10
        val calories = maxOf(floor, estimate)

        val proteinPerKg = when (profile.goal) {
            Goal.FAT_LOSS -> 2.0
            Goal.STRENGTH -> 1.8
            else -> 1.6
        }
        val proteinCap = calories * 0.35 / 4.0
        val fatCap = calories * 0.35 / 9.0
        val protein = roundToFive(minOf(stats.weightKg * proteinPerKg, proteinCap))
        val fat = roundToFive(
            minOf(maxOf(45.0, stats.weightKg * 0.8), fatCap),
        )
        val carbCalories = calories - protein * 4 - fat * 9
        val carbs = maxOf(50, roundToFive(carbCalories / 4.0))

        return MacroTargets(
            calories = calories,
            proteinG = protein,
            carbsG = carbs,
            fatG = fat,
        )
    }

    private fun roundToFive(value: Double): Int = ((value / 5.0).roundToInt() * 5)
}

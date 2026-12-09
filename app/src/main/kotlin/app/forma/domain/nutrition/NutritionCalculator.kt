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
 */
object NutritionCalculator {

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

        val calories = ((bmr * activity * goalFactor) / 10.0).roundToInt() * 10

        val proteinPerKg = when (profile.goal) {
            Goal.FAT_LOSS -> 2.0
            Goal.STRENGTH -> 1.8
            else -> 1.6
        }
        val protein = roundToFive(stats.weightKg * proteinPerKg)
        val fat = maxOf(45, roundToFive(stats.weightKg * 0.8))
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

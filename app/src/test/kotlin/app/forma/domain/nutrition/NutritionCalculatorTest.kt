package app.forma.domain.nutrition

import app.forma.domain.model.BiologicalSex
import app.forma.domain.model.BodyStats
import app.forma.domain.model.Experience
import app.forma.domain.model.Goal
import app.forma.domain.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionCalculatorTest {

    private val femaleProfile = UserProfile(
        goal = Goal.STRENGTH,
        experience = Experience.RETURNING,
        daysPerWeek = 3,
        minutesPerSession = 25,
    )

    @Test
    fun mifflinStJeorForFemale() {
        val targets = NutritionCalculator.targets(
            femaleProfile,
            BodyStats(heightCm = 165, weightKg = 65, age = 30, sex = BiologicalSex.FEMALE),
        )
        // BMR 1370.25 * 1.45 activity * 1.05 strength = 2086 -> 2090
        assertEquals(2090, targets.calories)
        assertEquals(115, targets.proteinG)
        assertEquals(50, targets.fatG)
    }

    @Test
    fun mifflinStJeorForMale() {
        val targets = NutritionCalculator.targets(
            femaleProfile.copy(goal = Goal.FAT_LOSS, daysPerWeek = 4),
            BodyStats(heightCm = 180, weightKg = 80, age = 30, sex = BiologicalSex.MALE),
        )
        // BMR 1780 * 1.55 activity * 0.85 deficit = 2345 -> 2350
        assertEquals(2350, targets.calories)
        assertEquals(160, targets.proteinG)
        assertEquals(65, targets.fatG)
    }

    @Test
    fun maleBurnsMoreThanFemaleAtSameSize() {
        val body = BodyStats(heightCm = 175, weightKg = 75, age = 32, sex = BiologicalSex.FEMALE)
        val female = NutritionCalculator.targets(femaleProfile, body)
        val male = NutritionCalculator.targets(femaleProfile, body.copy(sex = BiologicalSex.MALE))
        assertTrue(male.calories > female.calories)
    }

    @Test
    fun fatLossCutsBelowMaintenance() {
        val body = BodyStats(heightCm = 170, weightKg = 70, age = 28, sex = BiologicalSex.FEMALE)
        val maintain = NutritionCalculator.targets(femaleProfile.copy(goal = Goal.ENERGY), body)
        val cut = NutritionCalculator.targets(femaleProfile.copy(goal = Goal.FAT_LOSS), body)
        assertTrue(cut.calories < maintain.calories)
        assertTrue(cut.proteinG > maintain.proteinG)
    }

    @Test
    fun macrosNeverGoNegative() {
        val tiny = BodyStats(heightCm = 140, weightKg = 40, age = 80, sex = BiologicalSex.FEMALE)
        val targets = NutritionCalculator.targets(
            femaleProfile.copy(goal = Goal.FAT_LOSS, daysPerWeek = 2),
            tiny,
        )
        assertTrue(targets.calories > 0)
        assertTrue(targets.proteinG > 0)
        assertTrue(targets.carbsG >= 50)
        assertTrue(targets.fatG >= 45)
    }

    @Test
    fun aggressiveCutsStayAboveTheCalorieFloor() {
        val tiny = BodyStats(heightCm = 140, weightKg = 40, age = 80, sex = BiologicalSex.FEMALE)
        val targets = NutritionCalculator.targets(
            femaleProfile.copy(goal = Goal.FAT_LOSS, daysPerWeek = 2),
            tiny,
        )
        assertEquals(1200, targets.calories)
    }

    @Test
    fun extremeMacrosStayNearTheCalorieTarget() {
        val bodies = listOf(
            BodyStats(heightCm = 140, weightKg = 40, age = 80, sex = BiologicalSex.FEMALE),
            BodyStats(heightCm = 140, weightKg = 160, age = 80, sex = BiologicalSex.FEMALE),
            BodyStats(heightCm = 210, weightKg = 160, age = 16, sex = BiologicalSex.MALE),
        )
        for (body in bodies) {
            for (goal in listOf(Goal.FAT_LOSS, Goal.STRENGTH)) {
                val targets = NutritionCalculator.targets(
                    femaleProfile.copy(goal = goal, daysPerWeek = 2),
                    body,
                )
                val macroCalories =
                    targets.proteinG * 4 + targets.carbsG * 4 + targets.fatG * 9
                assertTrue(
                    "$body / $goal: $macroCalories kcal against ${targets.calories}",
                    macroCalories <= targets.calories + 100,
                )
            }
        }
    }
}

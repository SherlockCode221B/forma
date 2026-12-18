package app.forma.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.forma.domain.export.RestoredBackup
import app.forma.domain.model.BiologicalSex
import app.forma.domain.model.BodyStats
import app.forma.domain.model.DayLog
import app.forma.domain.model.Experience
import app.forma.domain.model.Goal
import app.forma.domain.model.MealEntry
import app.forma.domain.model.Movement
import app.forma.domain.model.SessionExercise
import app.forma.domain.model.SessionLog
import app.forma.domain.model.UserProfile
import app.forma.domain.model.WeightEntry
import app.forma.domain.nutrition.NutritionCalculator
import app.forma.domain.plan.PlanGenerator
import app.forma.ui.body.BodyScreen
import app.forma.ui.diary.DiaryScreen
import app.forma.ui.erase.EraseScreen
import app.forma.ui.fuel.FuelScreen
import app.forma.ui.fuel.LogMealScreen
import app.forma.ui.home.HomeScreen
import app.forma.ui.onboarding.OnboardingScreen
import app.forma.ui.plan.PlanScreen
import app.forma.ui.theme.FormaTheme
import app.forma.ui.welcome.WelcomeScreen
import app.forma.ui.workout.ExerciseDetailScreen
import app.forma.ui.workout.SessionCompleteScreen
import app.forma.ui.workout.WorkoutScreen
import app.forma.ui.you.RestoreConfirmScreen
import app.forma.ui.you.YouScreen
import com.github.takahirom.roborazzi.captureRoboImage
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w393dp-h851dp-xxhdpi")
class ScreenScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val profile = UserProfile(
        name = "Alex",
        goal = Goal.STRENGTH,
        experience = Experience.RETURNING,
        daysPerWeek = 4,
        minutesPerSession = 25,
        createdAtEpochDay = LocalDate.now().toEpochDay(),
    )
    private val sampleBody = BodyStats(
        heightCm = 172,
        weightKg = 68,
        age = 31,
        sex = BiologicalSex.FEMALE,
    )

    private val plan = PlanGenerator().generate(profile)

    @Test
    fun welcomeLight() {
        capture("welcome-light") { WelcomeScreen(onStart = {}) }
    }

    @Test
    fun welcomeDark() {
        capture("welcome-dark", dark = true) { WelcomeScreen(onStart = {}) }
    }

    @Test
    fun onboardingGoal() {
        capture("onboarding-goal") {
            OnboardingScreen(onComplete = { _, _ -> }, onBack = {})
        }
    }

    @Test
    fun onboardingPrefilled() {
        capture("onboarding-prefilled") {
            OnboardingScreen(onComplete = { _, _ -> }, onBack = {}, initial = profile)
        }
    }

    @Test
    fun onboardingExperience() {
        capture(
            "onboarding-experience",
            prepare = {
                reachExperience()
                choose("Getting back")
            },
        ) {
            OnboardingScreen(onComplete = { _, _ -> }, onBack = {})
        }
    }

    @Test
    fun onboardingDays() {
        capture(
            "onboarding-days",
            prepare = {
                reachDays()
                choose("4")
            },
        ) {
            OnboardingScreen(onComplete = { _, _ -> }, onBack = {})
        }
    }

    @Test
    fun onboardingMinutes() {
        capture(
            "onboarding-minutes",
            prepare = {
                reachMinutes()
                choose("25")
            },
        ) {
            OnboardingScreen(onComplete = { _, _ -> }, onBack = {})
        }
    }

    @Test
    fun onboardingEquipment() {
        capture(
            "onboarding-equipment",
            prepare = { reachEquipment() },
        ) {
            OnboardingScreen(onComplete = { _, _ -> }, onBack = {})
        }
    }

    @Test
    fun onboardingNoise() {
        capture(
            "onboarding-noise",
            prepare = {
                reachNoise()
                choose("Keep it quiet")
            },
        ) {
            OnboardingScreen(onComplete = { _, _ -> }, onBack = {})
        }
    }

    @Test
    fun onboardingBody() {
        capture(
            "onboarding-body",
            prepare = {
                reachBody()
                choose("Male")
            },
        ) {
            OnboardingScreen(onComplete = { _, _ -> }, onBack = {})
        }
    }

    @Test
    fun onboardingName() {
        capture(
            "onboarding-name",
            prepare = {
                reachName()
                composeRule.onNode(hasSetTextAction()).performTextReplacement("Alex")
                composeRule.waitForIdle()
            },
        ) {
            OnboardingScreen(onComplete = { _, _ -> }, onBack = {})
        }
    }

    @Test
    fun home() {
        capture("home") {
            HomeScreen(profile = profile, plan = plan, onStartWorkout = {})
        }
    }

    @Test
    fun homeDark() {
        capture("home-dark", dark = true) {
            HomeScreen(profile = profile, plan = plan, onStartWorkout = {})
        }
    }

    @Test
    @Config(qualifiers = "w1024dp-h1366dp-mdpi")
    fun homeTablet() {
        capture("home-tablet") {
            HomeScreen(profile = profile, plan = plan, onStartWorkout = {})
        }
    }

    @Test
    fun homeKeptToday() {
        val today = LocalDate.now()
        val current = plan.workouts.firstOrNull { it.day == today.dayOfWeek }
        val next = current
            ?: plan.workouts.firstOrNull { it.day.value > today.dayOfWeek.value }
            ?: plan.workouts.first()
        capture("home-kept") {
            HomeScreen(
                profile = profile,
                plan = plan,
                onStartWorkout = {},
                lastSession = SessionLog(
                    workoutId = next.id,
                    epochDay = today.toEpochDay(),
                    loggedSets = 9,
                ),
            )
        }
    }

    @Test
    fun homeStreak() {
        val today = LocalDate.now()
        val next = plan.workouts.firstOrNull { it.day == today.dayOfWeek }
            ?: plan.workouts.first()
        capture("home-streak") {
            HomeScreen(
                profile = profile,
                plan = plan,
                onStartWorkout = {},
                lastSession = SessionLog(
                    workoutId = next.id,
                    epochDay = today.toEpochDay(),
                    loggedSets = 9,
                ),
                streak = 6,
            )
        }
    }

    @Test
    fun erase() {
        capture("erase") {
            EraseScreen(onCancel = {}, onConfirm = {})
        }
    }

    @Test
    fun eraseDark() {
        capture("erase-dark", dark = true) {
            EraseScreen(onCancel = {}, onConfirm = {})
        }
    }

    @Test
    fun homeWeekTwo() {
        val weekProfile = profile.copy(
            createdAtEpochDay = LocalDate.now().minusDays(8).toEpochDay(),
        )
        capture("home-week-two") {
            HomeScreen(
                profile = weekProfile,
                plan = PlanGenerator().generate(weekProfile, weekIndex = 2),
                onStartWorkout = {},
            )
        }
    }

    @Test
    fun homePlanComplete() {
        val finishedProfile = profile.copy(
            createdAtEpochDay = LocalDate.now().minusDays(29).toEpochDay(),
        )
        capture("home-plan-complete") {
            HomeScreen(
                profile = finishedProfile,
                plan = PlanGenerator().generate(finishedProfile, weekIndex = 4),
                onStartWorkout = {},
                onRenewPlan = {},
            )
        }
    }

    @Test
    fun homeFuel() {
        val stats = BodyStats(
            heightCm = 172,
            weightKg = 68,
            age = 31,
            sex = BiologicalSex.FEMALE,
        )
        capture(
            "home-fuel",
            prepare = {
                composeRule.onNodeWithText("The week").performScrollTo()
                composeRule.waitForIdle()
            },
        ) {
            HomeScreen(
                profile = profile,
                plan = plan,
                onStartWorkout = {},
                targets = NutritionCalculator.targets(profile, stats),
            )
        }
    }

    @Test
    fun fuel() {
        capture("fuel") {
            FuelScreen(
                profile = profile,
                body = sampleBody,
                targets = NutritionCalculator.targets(profile, sampleBody),
                todayLog = DayLog(epochDay = LocalDate.now().toEpochDay()),
                sessionDone = false,
                onAddMeal = {},
                onRemoveMeal = {},
                onAddWater = {},
                onOpenBody = {},
            )
        }
    }

    @Test
    fun fuelLogged() {
        capture(
            "fuel-logged",
            prepare = {
                composeRule.onNodeWithText("Today's meals").performScrollTo()
                composeRule.waitForIdle()
            },
        ) {
            FuelScreen(
                profile = profile,
                body = sampleBody,
                targets = NutritionCalculator.targets(profile, sampleBody),
                todayLog = DayLog(
                    epochDay = LocalDate.now().toEpochDay(),
                    meals = listOf(
                        MealEntry(
                            id = 1L,
                            name = "Oats and berries",
                            calories = 420,
                            proteinG = 18,
                            carbsG = 62,
                            fatG = 10,
                        ),
                        MealEntry(
                            id = 2L,
                            name = "Chicken rice bowl",
                            calories = 680,
                            proteinG = 44,
                            carbsG = 78,
                            fatG = 18,
                        ),
                    ),
                    waterMl = 1500,
                ),
                sessionDone = true,
                onAddMeal = {},
                onRemoveMeal = {},
                onAddWater = {},
                onOpenBody = {},
            )
        }
    }

    @Test
    fun fuelSetup() {
        capture("fuel-setup") {
            FuelScreen(
                profile = profile,
                body = null,
                targets = null,
                todayLog = DayLog(epochDay = LocalDate.now().toEpochDay()),
                sessionDone = false,
                onAddMeal = {},
                onRemoveMeal = {},
                onAddWater = {},
                onOpenBody = {},
            )
        }
    }

    @Test
    fun logMeal() {
        capture("log-meal") {
            LogMealScreen(onSave = {}, onClose = {})
        }
    }

    @Test
    fun bodyScreen() {
        val today = LocalDate.now().toEpochDay()
        capture("body") {
            BodyScreen(
                profile = profile,
                saved = sampleBody,
                weightHistory = listOf(
                    WeightEntry(today - 28, 71),
                    WeightEntry(today - 18, 70),
                    WeightEntry(today - 9, 69),
                    WeightEntry(today, sampleBody.weightKg),
                ),
                onSave = {},
                onClose = {},
            )
        }
    }

    @Test
    fun plan() {
        capture("plan") {
            PlanScreen(
                profile = profile,
                plan = plan,
                sessions = sampleSessions(),
                onStartWorkout = {},
                onRenewPlan = {},
                onEditProfile = {},
            )
        }
    }

    @Test
    fun planDark() {
        capture("plan-dark", dark = true) {
            PlanScreen(
                profile = profile,
                plan = plan,
                sessions = sampleSessions(),
                onStartWorkout = {},
                onRenewPlan = {},
                onEditProfile = {},
            )
        }
    }

    @Test
    fun restoreConfirmScreen() {
        val today = LocalDate.now().toEpochDay()
        capture("restore-confirm") {
            RestoreConfirmScreen(
                backup = RestoredBackup(
                    profile = profile.copy(name = "Sam", equipment = setOf(app.forma.domain.model.Equipment.DUMBBELLS)),
                    body = sampleBody,
                    sessions = sampleSessions(),
                    days = listOf(
                        DayLog(
                            epochDay = today,
                            meals = listOf(MealEntry(1L, "Porridge", 380, 14, 58, 9)),
                            waterMl = 1_000,
                        ),
                    ),
                ),
                onCancel = {},
                onConfirm = {},
            )
        }
    }

    @Test
    fun you() {
        capture(
            "you",
            prepare = {
                composeRule.onNodeWithText("Backup & privacy").performScrollTo()
                composeRule.waitForIdle()
            },
        ) {
            YouScreen(
                profile = profile,
                plan = plan,
                sessions = sampleSessions(),
                body = sampleBody,
                streak = 4,
                onEditProfile = {},
                onOpenBody = {},
                onExport = {},
                onRestore = {},
                onErase = {},
            )
        }
    }

    @Test
    fun youDark() {
        capture("you-dark", dark = true) {
            YouScreen(
                profile = profile,
                plan = plan,
                sessions = sampleSessions(),
                body = sampleBody,
                streak = 4,
                onEditProfile = {},
                onOpenBody = {},
                onExport = {},
                onRestore = {},
                onErase = {},
            )
        }
    }

    @Test
    fun diary() {
        capture("diary") {
            DiaryScreen(
                plan = plan,
                sessions = sampleSessions(),
                onExport = {},
                onClose = {},
            )
        }
    }

    @Test
    fun diaryDark() {
        capture("diary-dark", dark = true) {
            DiaryScreen(
                plan = plan,
                sessions = sampleSessions(),
                onExport = {},
                onClose = {},
            )
        }
    }

    @Test
    fun diaryEmpty() {
        capture("diary-empty") {
            DiaryScreen(plan = plan, sessions = emptyList(), onExport = {}, onClose = {})
        }
    }

    @Test
    @Config(qualifiers = "w1024dp-h1366dp-mdpi")
    fun diaryTablet() {
        capture("diary-tablet") {
            DiaryScreen(
                plan = plan,
                sessions = sampleSessions(),
                onExport = {},
                onClose = {},
            )
        }
    }

    @Test
    fun diaryExpanded() {
        capture(
            name = "diary-expanded",
            prepare = {
                composeRule.onAllNodesWithTag("diary-entry")[0].performClick()
                composeRule.waitForIdle()
            },
        ) {
            DiaryScreen(
                plan = plan,
                sessions = sampleSessions(),
                onExport = {},
                onClose = {},
            )
        }
    }

    @Test
    fun homeMarksEveryWorkoutFinishedToday() {
        val today = LocalDate.now().toEpochDay()
        val first = plan.workouts[0]
        val second = plan.workouts[1]
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                HomeScreen(
                    profile = profile,
                    plan = plan,
                    sessions = listOf(
                        SessionLog(first.id, today, 9),
                        SessionLog(second.id, today, 8),
                    ),
                    lastSession = SessionLog(second.id, today, 8),
                    onStartWorkout = {},
                )
            }
        }
        composeRule.waitForIdle()
        // Today's TRAIN cell plus both kept rows in the week list.
        assertEquals(3, composeRule.onAllNodesWithText("Kept").fetchSemanticsNodes().size)
    }

    @Test
    fun restoreConfirmReplacesOnlyOnce() {
        var confirms = 0
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                RestoreConfirmScreen(
                    backup = RestoredBackup(
                        profile = profile,
                        body = sampleBody,
                        sessions = emptyList(),
                    ),
                    onCancel = {},
                    onConfirm = { confirms += 1 },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Replace with this backup").performClick()
        composeRule.waitForIdle()
        assertEquals(1, confirms)
        composeRule.onNodeWithText("Replace with this backup").assertIsNotEnabled()
    }

    @Test
    fun youKeepsEarliestTrainingMonthAcrossRenewal() {
        val monthsAgo = LocalDate.now().minusMonths(3)
        val expected = monthsAgo.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH))
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                YouScreen(
                    profile = profile,
                    plan = plan,
                    sessions = listOf(
                        SessionLog(plan.workouts.first().id, monthsAgo.toEpochDay(), 9),
                    ),
                    body = sampleBody,
                    streak = 1,
                    onEditProfile = {},
                    onOpenBody = {},
                    onExport = {},
                    onRestore = {},
                    onErase = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Training since $expected · everything on this phone")
            .assertExists()
    }

    @Test
    fun historyLabelsWeekdaysOnEveryMonth() {
        val today = LocalDate.now()
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                DiaryScreen(
                    plan = plan,
                    sessions = listOf(
                        SessionLog(plan.workouts[0].id, today.toEpochDay(), 9),
                        SessionLog(plan.workouts[0].id, today.minusMonths(2).toEpochDay(), 8),
                    ),
                    onExport = {},
                    onClose = {},
                )
            }
        }
        composeRule.waitForIdle()
        assertEquals(2, composeRule.onAllNodesWithText("M").fetchSemanticsNodes().size)
    }

    @Test
    fun onboardingEditUsesSaveChangesLabel() {
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                OnboardingScreen(
                    onComplete = { _, _ -> },
                    onBack = {},
                    initial = profile,
                    initialBody = sampleBody,
                )
            }
        }
        composeRule.waitForIdle()
        repeat(7) { continueStep() }
        composeRule.onNodeWithText("Save changes").assertExists()
        composeRule.onNodeWithText("Create my plan").assertDoesNotExist()
    }

    @Test
    fun onboardingEditAsksBeforeDiscardingChanges() {
        var backs = 0
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                OnboardingScreen(
                    onComplete = { _, _ -> },
                    onBack = { backs += 1 },
                    initial = profile,
                    initialBody = sampleBody,
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Move better").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Discard your changes?").assertExists()
        composeRule.onNodeWithText("Keep editing").performClick()
        composeRule.waitForIdle()
        assertEquals(0, backs)
        composeRule.onNodeWithText("Back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Discard").performClick()
        composeRule.waitForIdle()
        assertEquals(1, backs)
    }

    @Test
    fun logMealAsksBeforeDiscardingTypedMeal() {
        var closes = 0
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                LogMealScreen(onSave = {}, onClose = { closes += 1 })
            }
        }
        composeRule.waitForIdle()
        composeRule.onAllNodes(hasSetTextAction())[0].performTextReplacement("Toast")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Close").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Discard this meal?").assertExists()
        composeRule.onNodeWithText("Keep editing").performClick()
        composeRule.waitForIdle()
        assertEquals(0, closes)
        composeRule.onNodeWithText("Close").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Discard").performClick()
        composeRule.waitForIdle()
        assertEquals(1, closes)
    }

    @Test
    fun tappingAMealOpensTheEditorAndWaterGoalIsAcknowledged() {
        val meal = MealEntry(7L, "Porridge", 380, 14, 58, 9)
        var edited: MealEntry? = null
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                FuelScreen(
                    profile = profile,
                    body = sampleBody,
                    targets = NutritionCalculator.targets(profile, sampleBody),
                    todayLog = DayLog(
                        epochDay = LocalDate.now().toEpochDay(),
                        meals = listOf(meal),
                        waterMl = DayLog.WaterGoalMl,
                    ),
                    sessionDone = false,
                    onAddMeal = {},
                    onRemoveMeal = {},
                    onEditMeal = { edited = it },
                    onAddWater = {},
                    onOpenBody = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Porridge").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(meal, edited)
        composeRule.onNodeWithText("Daily goal reached · 8 glasses")
            .performScrollTo()
            .assertExists()
    }

    @Test
    fun editingAMealPrefillsAndKeepsItsId() {
        val original = MealEntry(42L, "Porridge", 380, 14, 58, 9)
        var saved: MealEntry? = null
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                LogMealScreen(
                    initial = original,
                    onSave = { saved = it },
                    onClose = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Save changes").assertExists()
        composeRule.onNodeWithText("Add to today").assertDoesNotExist()
        // Field order: name, calories, protein, carbs, fat.
        composeRule.onAllNodes(hasSetTextAction())[1].performTextReplacement("500")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Save changes").performClick()
        composeRule.waitForIdle()
        val result = saved
        assertEquals(42L, result?.id)
        assertEquals("Porridge", result?.name)
        assertEquals(500, result?.calories)
        assertEquals(14, result?.proteinG)
        assertEquals(58, result?.carbsG)
        assertEquals(9, result?.fatG)
    }

    @Test
    fun recentMealQuickPickFillsTheFormAndSavesAsANewMeal() {
        val previous = MealEntry(9L, "Porridge", 380, 14, 58, 9)
        var saved: MealEntry? = null
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                LogMealScreen(
                    onSave = { saved = it },
                    onClose = {},
                    suggestions = listOf(previous),
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Porridge · 380 kcal").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Add to today").performClick()
        composeRule.waitForIdle()
        val result = saved
        assertEquals("Porridge", result?.name)
        assertEquals(380, result?.calories)
        assertEquals(14, result?.proteinG)
        assertEquals(58, result?.carbsG)
        assertEquals(9, result?.fatG)
        assert(result?.id != previous.id)
    }

    @Test
    fun closingAnUntouchedMealEditorDoesNotAskToDiscard() {
        var closes = 0
        val original = MealEntry(42L, "Porridge", 380, 14, 58, 9)
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                LogMealScreen(
                    initial = original,
                    onSave = {},
                    onClose = { closes += 1 },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Close").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Discard this meal?").assertDoesNotExist()
        assertEquals(1, closes)
    }

    @Test
    fun bodyAsksBeforeDiscardingChanges() {
        var closes = 0
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                BodyScreen(
                    profile = profile,
                    saved = sampleBody,
                    onSave = {},
                    onClose = { closes += 1 },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Male").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Close").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Discard your changes?").assertExists()
        composeRule.onNodeWithText("Keep editing").performClick()
        composeRule.waitForIdle()
        assertEquals(0, closes)
        composeRule.onNodeWithText("Close").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Discard").performClick()
        composeRule.waitForIdle()
        assertEquals(1, closes)
    }

    @Test
    fun diaryKeepsItsOwnSnapshotWhenThePlanChanges() {
        val past = SessionLog(
            workoutId = plan.workouts.first().id,
            epochDay = LocalDate.now().minusDays(3).toEpochDay(),
            loggedSets = 7,
            workoutTitle = "Full body / B",
            exercises = listOf(SessionExercise("Push-up", 3, "8–10 reps")),
        )
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                DiaryScreen(
                    plan = plan,
                    sessions = listOf(past),
                    onExport = {},
                    onClose = {},
                )
            }
        }
        composeRule.onAllNodesWithTag("diary-entry")[0].performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Full body / B").assertExists()
        composeRule.onNodeWithText("Push-up").assertExists()
        composeRule.onNodeWithText("3 × 8–10 reps").assertExists()
        composeRule.onNodeWithText(plan.workouts.first().title).assertDoesNotExist()
    }

    @Test
    fun advancingAMovementResetsTheWorkoutScroll() {
        val workout = plan.workouts.first().copy(warmUp = emptyList())
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                WorkoutScreen(workout = workout, onExit = {}, onFinished = { _, _ -> })
            }
        }
        composeRule.waitForIdle()
        val scroll = composeRule.onNodeWithTag("workout-scroll")
        scroll.performTouchInput { swipeUp() }
        composeRule.waitForIdle()
        assertTrue(scrollOffset() > 0f)

        composeRule.onNodeWithText("Next movement").performClick()
        composeRule.waitForIdle()
        assertEquals(0f, scrollOffset(), 0.5f)
    }

    @Test
    fun finishingAMovementUsesTheLiveClock() {
        val firstExercise = plan.workouts.first().exercises.first()
        val workout = plan.workouts.first().copy(
            id = "single-movement-clock-test",
            exercises = listOf(firstExercise.copy(sets = 1)),
            warmUp = emptyList(),
        )
        var now = 1_000_000L
        var finishedDuration = -1
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                WorkoutScreen(
                    workout = workout,
                    onExit = {},
                    onFinished = { _, durationSec -> finishedDuration = durationSec },
                    nowMs = { now },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Set 1").performClick()
        composeRule.waitForIdle()
        // The ticker has not run its next second yet; finishing must still count it.
        now = 1_001_500L
        composeRule.onNodeWithText("Finish session").performClick()
        composeRule.waitForIdle()
        assertEquals(1, finishedDuration)
    }

    @Test
    fun diaryExpansionStaysOnItsSessionWhenTheLogChanges() {
        val today = LocalDate.now()
        val old = SessionLog(
            workoutId = plan.workouts.first().id,
            epochDay = today.minusDays(1).toEpochDay(),
            loggedSets = 5,
            workoutTitle = "Older block / A",
            exercises = listOf(SessionExercise("Old push-up", 3, "8 reps")),
        )
        val fresh = SessionLog(
            workoutId = plan.workouts.last().id,
            epochDay = today.toEpochDay(),
            loggedSets = 7,
            workoutTitle = "Fresh block / B",
            exercises = listOf(SessionExercise("New squat", 4, "10 reps")),
        )
        val sessions = mutableStateOf(listOf(old))
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                DiaryScreen(
                    plan = plan,
                    sessions = sessions.value,
                    onExport = {},
                    onClose = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag("diary-entry")[0].performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Old push-up").assertExists()

        sessions.value = listOf(fresh, old)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Old push-up").assertExists()
        composeRule.onNodeWithText("New squat").assertDoesNotExist()
    }

    private fun scrollOffset(): Float {
        val config = composeRule.onNodeWithTag("workout-scroll").fetchSemanticsNode().config
        return config[SemanticsProperties.VerticalScrollAxisRange].value()
    }

    @Test
    fun workoutShowsStopwatchFromWarmUp() {
        val workout = plan.workouts.first()
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                WorkoutScreen(workout = workout, onExit = {}, onFinished = { _, _ -> })
            }
        }
        composeRule.waitForIdle()
        val prefix = "${workout.day.name.take(3)} · "
        composeRule.onNodeWithText(prefix, substring = true).assertExists()
        composeRule.onNodeWithText("Start set one").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(prefix, substring = true).assertExists()
    }

    @Test
    fun finishedSessionShowsRecordedMinutes() {
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                SessionCompleteScreen(
                    workout = plan.workouts.first(),
                    loggedSets = 9,
                    durationSec = 1_545,
                    onDone = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("26").assertExists()
        composeRule.onNodeWithText("Minutes taken").assertExists()
    }

    @Test
    fun diaryShowsWeeklyVolumeAndDuration() {
        val day = LocalDate.now().minusDays(1)
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                DiaryScreen(
                    plan = plan,
                    sessions = listOf(
                        SessionLog(
                            workoutId = plan.workouts.first().id,
                            epochDay = day.toEpochDay(),
                            loggedSets = 9,
                            durationSec = 1_545,
                        ),
                    ),
                    onExport = {},
                    onClose = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Last 8 weeks").assertExists()
        composeRule.onNodeWithText("26 min").assertExists()
    }

    @Test
    fun emptyDiaryHasNoWeeklyChart() {
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                DiaryScreen(plan = plan, sessions = emptyList(), onExport = {}, onClose = {})
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Last 8 weeks").assertDoesNotExist()
    }

    @Test
    fun bodyShowsWeightTrendAndChange() {
        val today = LocalDate.now()
        val first = today.minusDays(21)
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                BodyScreen(
                    profile = profile,
                    saved = sampleBody,
                    onSave = {},
                    onClose = {},
                    weightHistory = listOf(
                        WeightEntry(first.toEpochDay(), 71),
                        WeightEntry(today.toEpochDay(), 68),
                    ),
                )
            }
        }
        composeRule.waitForIdle()
        val firstDate = first.format(DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH))
        composeRule.onNodeWithText("−3 kg since $firstDate").assertExists()
        composeRule.onNodeWithText("2 check-ins").assertExists()
    }

    @Test
    fun bodyShowsFirstCheckInHint() {
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                BodyScreen(
                    profile = profile,
                    saved = sampleBody,
                    onSave = {},
                    onClose = {},
                    weightHistory = listOf(
                        WeightEntry(LocalDate.now().toEpochDay(), sampleBody.weightKg),
                    ),
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("First check-in").assertExists()
        composeRule.onNodeWithText("Save a new weight to start the trend.").assertExists()
    }

    private fun sampleSessions(): List<SessionLog> {
        val today = LocalDate.now()
        return listOf(
            SessionLog(plan.workouts[0].id, today.toEpochDay(), 9, durationSec = 1_545),
            SessionLog(plan.workouts[1 % plan.workouts.size].id, today.minusDays(2).toEpochDay(), 12, durationSec = 2_190),
            SessionLog(plan.workouts[2 % plan.workouts.size].id, today.minusDays(4).toEpochDay(), 8, durationSec = 1_320),
            SessionLog(plan.workouts[0].id, today.minusDays(9).toEpochDay(), 10, durationSec = 1_680),
            SessionLog(plan.workouts[1 % plan.workouts.size].id, today.minusDays(12).toEpochDay(), 7, durationSec = 1_110),
        )
    }

    @Test
    fun workout() {
        capture(
            name = "workout",
            prepare = { startWarmUp() },
        ) {
            WorkoutScreen(workout = plan.workouts.first(), onExit = {}, onFinished = { _, _ -> })
        }
    }

    @Test
    fun workoutWarmUp() {
        capture("workout-warm-up") {
            WorkoutScreen(workout = plan.workouts.first(), onExit = {}, onFinished = { _, _ -> })
        }
    }

    @Test
    fun workoutSetLogged() {
        capture(
            "workout-set-logged",
            prepare = {
                startWarmUp()
                composeRule.onNodeWithText("Set 2").performClick()
                composeRule.waitForIdle()
            },
        ) {
            WorkoutScreen(workout = plan.workouts.first(), onExit = {}, onFinished = { _, _ -> })
        }
    }

    @Test
    fun workoutRest() {
        capture(
            "workout-rest",
            prepare = {
                startWarmUp()
                composeRule.onNodeWithText("Set 1").performClick()
                composeRule.waitForIdle()
                composeRule.onNodeWithText("Skip").performScrollTo()
                composeRule.waitForIdle()
            },
        ) {
            WorkoutScreen(workout = plan.workouts.first(), onExit = {}, onFinished = { _, _ -> })
        }
    }

    @Test
    fun finishNeedsAtLeastOneLoggedSet() {
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                WorkoutScreen(
                    workout = plan.workouts.first(),
                    onExit = {},
                    onFinished = { _, _ -> },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Start set one").performClick()
        composeRule.waitForIdle()
        repeat(plan.workouts.first().exercises.size - 1) {
            composeRule.onNodeWithText("Next movement").performClick()
            composeRule.waitForIdle()
        }
        composeRule.onNodeWithText("Finish session").assertIsNotEnabled()
        composeRule.onNodeWithText("Set 1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Finish session").assertIsEnabled()
    }

    @Test
    fun exitDuringSessionAsksBeforeDiscarding() {
        var exits = 0
        composeRule.setContent {
            FormaTheme(motionEnabled = false) {
                WorkoutScreen(
                    workout = plan.workouts.first(),
                    onExit = { exits += 1 },
                    onFinished = { _, _ -> },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Start set one").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Set 1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Exit").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Leave this session?").assertExists()
        composeRule.onNodeWithText("Keep going").performClick()
        composeRule.waitForIdle()
        assertEquals(0, exits)
        composeRule.onNodeWithText("Exit").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Discard session").performClick()
        composeRule.waitForIdle()
        assertEquals(1, exits)
    }

    @Test
    fun workoutDark() {
        capture(
            name = "workout-dark",
            dark = true,
            prepare = { startWarmUp() },
        ) {
            WorkoutScreen(workout = plan.workouts.first(), onExit = {}, onFinished = { _, _ -> })
        }
    }

    @Test
    fun sessionComplete() {
        capture("session-complete") {
            SessionCompleteScreen(
                workout = plan.workouts.first(),
                loggedSets = 9,
                durationSec = 1_545,
                onDone = {},
            )
        }
    }

    @Test
    fun exerciseDetail() {
        val workout = plan.workouts.first()
        val exercise = workout.exercises.firstOrNull { it.movement == Movement.PUSH }
            ?: workout.exercises.first()
        capture("exercise-detail") {
            ExerciseDetailScreen(
                exercise = exercise,
                index = workout.exercises.indexOf(exercise),
                total = workout.exercises.size,
                onBack = {},
            )
        }
    }

    @Test
    fun exerciseDetailDark() {
        val workout = plan.workouts.first()
        val exercise = workout.exercises.firstOrNull { it.movement == Movement.HINGE }
            ?: workout.exercises.first()
        capture("exercise-detail-dark", dark = true) {
            ExerciseDetailScreen(
                exercise = exercise,
                index = workout.exercises.indexOf(exercise),
                total = workout.exercises.size,
                onBack = {},
            )
        }
    }

    @Test
    fun exerciseDetailBridge() {
        val workout = plan.workouts.first { it.exercises.any { e -> e.id == "glute_bridge" } }
        val exercise = workout.exercises.first { it.id == "glute_bridge" }
        capture("exercise-detail-bridge") {
            ExerciseDetailScreen(
                exercise = exercise,
                index = workout.exercises.indexOf(exercise),
                total = workout.exercises.size,
                onBack = {},
            )
        }
    }

    @Test
    fun exerciseDetailHighKnees() {
        val fatPlan = PlanGenerator().generate(profile.copy(goal = Goal.FAT_LOSS))
        val workout = fatPlan.workouts.first { it.exercises.any { e -> e.id == "high_knees" } }
        val exercise = workout.exercises.first { it.id == "high_knees" }
        capture("exercise-detail-high-knees") {
            ExerciseDetailScreen(
                exercise = exercise,
                index = workout.exercises.indexOf(exercise),
                total = workout.exercises.size,
                onBack = {},
            )
        }
    }

    private fun reachExperience() {
        choose("Build strength")
        continueStep()
    }

    private fun reachDays() {
        reachExperience()
        choose("Getting back")
        continueStep()
    }

    private fun reachMinutes() {
        reachDays()
        choose("4")
        continueStep()
    }

    private fun reachEquipment() {
        reachMinutes()
        choose("25")
        continueStep()
    }

    private fun reachNoise() {
        reachEquipment()
        continueStep()
    }

    private fun reachBody() {
        reachNoise()
        choose("Some noise is fine")
        continueStep()
    }

    private fun reachName() {
        reachBody()
        choose("Female")
        continueStep()
    }

    private fun startWarmUp() {
        composeRule.onNodeWithText("Start set one").performClick()
        composeRule.waitForIdle()
    }

    private fun choose(text: String) {
        composeRule.onNodeWithText(text).performClick()
        composeRule.waitForIdle()
    }

    private fun continueStep() {
        composeRule.onNodeWithText("Continue").performClick()
        composeRule.waitForIdle()
    }

    private fun capture(
        name: String,
        dark: Boolean = false,
        prepare: () -> Unit = {},
        content: @Composable () -> Unit,
    ) {
        composeRule.setContent {
            FormaTheme(darkTheme = dark, motionEnabled = false) {
                content()
            }
        }
        composeRule.waitForIdle()
        prepare()
        composeRule.onRoot().captureRoboImage("build/outputs/roborazzi/$name.png")
    }
}

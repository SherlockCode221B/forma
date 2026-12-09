package app.forma.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.forma.domain.model.Experience
import app.forma.domain.model.Goal
import app.forma.domain.model.UserProfile
import app.forma.domain.plan.PlanGenerator
import app.forma.ui.home.HomeScreen
import app.forma.ui.onboarding.OnboardingScreen
import app.forma.ui.theme.FormaTheme
import app.forma.ui.welcome.WelcomeScreen
import app.forma.ui.workout.WorkoutScreen
import com.github.takahirom.roborazzi.captureRoboImage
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
        createdAtEpochDay = 20_000,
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
            OnboardingScreen(onComplete = {}, onBack = {})
        }
    }

    @Test
    fun home() {
        capture("home") {
            HomeScreen(profile = profile, plan = plan, onStartWorkout = {})
        }
    }

    @Test
    fun workout() {
        capture("workout") {
            WorkoutScreen(workout = plan.workouts.first(), onExit = {})
        }
    }

    private fun capture(
        name: String,
        dark: Boolean = false,
        content: @Composable () -> Unit,
    ) {
        composeRule.setContent {
            FormaTheme(darkTheme = dark, motionEnabled = false) {
                content()
            }
        }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/outputs/roborazzi/$name.png")
    }
}

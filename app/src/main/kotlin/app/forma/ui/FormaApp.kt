package app.forma.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.forma.domain.history.StreakCalculator
import app.forma.domain.nutrition.NutritionCalculator
import app.forma.domain.plan.PlanGenerator
import app.forma.domain.plan.PlanProgress
import app.forma.ui.diary.DiaryScreen
import app.forma.ui.erase.EraseScreen
import app.forma.ui.fuel.FuelScreen
import app.forma.ui.home.HomeScreen
import app.forma.ui.onboarding.OnboardingScreen
import app.forma.ui.welcome.WelcomeScreen
import app.forma.ui.workout.SessionCompleteScreen
import app.forma.ui.workout.WorkoutScreen
import java.time.LocalDate

@Composable
fun FormaApp(
    viewModel: FormaViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.profileState.collectAsStateWithLifecycle()
    val lastSession by viewModel.lastSession.collectAsStateWithLifecycle()
    val bodyStats by viewModel.bodyStats.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    var activeWorkoutId by rememberSaveable { mutableStateOf<String?>(null) }
    var finishedSets by rememberSaveable { mutableStateOf<Int?>(null) }
    var fuelOpen by rememberSaveable { mutableStateOf(false) }
    var logOpen by rememberSaveable { mutableStateOf(false) }
    var eraseOpen by rememberSaveable { mutableStateOf(false) }

    Box(modifier.fillMaxSize()) {
        when (val current = state) {
            ProfileState.Loading -> LoadingScreen()

            ProfileState.Empty -> {
                if (viewModel.interviewOpen) {
                    OnboardingScreen(
                        onComplete = viewModel::completeInterview,
                        onBack = viewModel::closeInterview,
                    )
                } else {
                    WelcomeScreen(onStart = viewModel::startInterview)
                }
            }

            is ProfileState.Ready -> {
                val weekIndex = remember(current.profile.createdAtEpochDay) {
                    PlanProgress.weekIndex(current.profile.createdAtEpochDay, LocalDate.now())
                }
                val plan = remember(current.profile, weekIndex) {
                    PlanGenerator().generate(current.profile, weekIndex)
                }
                val targets = remember(current.profile, bodyStats) {
                    bodyStats?.let { NutritionCalculator.targets(current.profile, it) }
                }
                val streak = remember(sessions) {
                    StreakCalculator.current(sessions, LocalDate.now())
                }
                val workout = activeWorkoutId?.let { id ->
                    plan.workouts.firstOrNull { it.id == id }
                }
                if (viewModel.interviewOpen) {
                    OnboardingScreen(
                        onComplete = viewModel::completeInterview,
                        onBack = viewModel::closeInterview,
                        initial = current.profile,
                    )
                } else if (workout != null && finishedSets != null) {
                    SessionCompleteScreen(
                        workout = workout,
                        loggedSets = finishedSets ?: 0,
                        onDone = {
                            finishedSets = null
                            activeWorkoutId = null
                        },
                    )
                } else if (workout != null) {
                    WorkoutScreen(
                        workout = workout,
                        onExit = { activeWorkoutId = null },
                        onFinished = { logged ->
                            viewModel.recordSession(workout.id, logged)
                            finishedSets = logged
                        },
                    )
                } else if (logOpen) {
                    DiaryScreen(
                        plan = plan,
                        sessions = sessions,
                        onClose = { logOpen = false },
                    )
                } else if (eraseOpen) {
                    EraseScreen(
                        onCancel = { eraseOpen = false },
                        onConfirm = {
                            eraseOpen = false
                            viewModel.eraseEverything()
                        },
                    )
                } else if (fuelOpen) {
                    FuelScreen(
                        profile = current.profile,
                        saved = bodyStats,
                        onSave = { stats ->
                            viewModel.saveBodyStats(stats)
                            fuelOpen = false
                        },
                        onClose = { fuelOpen = false },
                    )
                } else {
                    HomeScreen(
                        profile = current.profile,
                        plan = plan,
                        lastSession = lastSession,
                        targets = targets,
                        streak = streak,
                        onOpenFuel = { fuelOpen = true },
                        onOpenLog = { logOpen = true },
                        onEditProfile = viewModel::startInterview,
                        onEraseRequest = { eraseOpen = true },
                        onStartWorkout = {
                            finishedSets = null
                            activeWorkoutId = it.id
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "FORMA",
            color = colors.onBackground,
            style = MaterialTheme.typography.displayMedium,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "PREPARING YOUR WEEK",
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

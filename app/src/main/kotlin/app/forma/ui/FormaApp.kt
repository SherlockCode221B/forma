package app.forma.ui

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.forma.domain.export.BackupImport
import app.forma.domain.export.ProfileExport
import app.forma.domain.history.StreakCalculator
import app.forma.domain.model.DayLog
import app.forma.domain.nutrition.NutritionCalculator
import app.forma.domain.plan.PlanGenerator
import app.forma.domain.plan.PlanProgress
import app.forma.ui.body.BodyScreen
import app.forma.ui.components.AppTab
import app.forma.ui.components.FormaDock
import app.forma.ui.components.rememberToday
import app.forma.ui.erase.EraseScreen
import app.forma.ui.fuel.FuelScreen
import app.forma.ui.fuel.LogMealScreen
import app.forma.ui.home.HomeScreen
import app.forma.ui.onboarding.OnboardingScreen
import app.forma.ui.plan.PlanScreen
import app.forma.ui.welcome.WelcomeScreen
import app.forma.ui.workout.SessionCompleteScreen
import app.forma.ui.workout.WorkoutScreen
import app.forma.ui.you.YouScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun FormaApp(
    viewModel: FormaViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.profileState.collectAsStateWithLifecycle()
    val lastSession by viewModel.lastSession.collectAsStateWithLifecycle()
    val bodyStats by viewModel.bodyStats.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val dayLogs by viewModel.dayLogs.collectAsStateWithLifecycle()
    var activeWorkoutId by rememberSaveable { mutableStateOf<String?>(null) }
    var finishedSets by rememberSaveable { mutableStateOf<Int?>(null) }
    var interviewOpen by rememberSaveable { mutableStateOf(false) }
    var eraseOpen by rememberSaveable { mutableStateOf(false) }
    var mealOpen by rememberSaveable { mutableStateOf(false) }
    var bodyOpen by rememberSaveable { mutableStateOf(false) }
    var tabName by rememberSaveable { mutableStateOf(AppTab.TODAY.name) }
    val tab = runCatching { AppTab.valueOf(tabName) }.getOrDefault(AppTab.TODAY)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val pending = viewModel.pendingExport
        viewModel.clearPendingExport()
        if (uri != null) {
            scope.launch {
                val written = pending.isNotEmpty() &&
                    withContext(Dispatchers.IO) { writeExport(context, uri, pending) }
                val message = if (written) "Backup written" else "Could not write backup"
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }
    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) {
                    runCatching { readBounded(context, uri, BackupImport.MaxChars) }.getOrNull()
                }
                if (text == null) {
                    Toast.makeText(context, "Could not read that file", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.restoreBackup(text) { restored ->
                        val message = if (restored) {
                            "Backup restored"
                        } else {
                            "That file is not a Forma backup"
                        }
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    Box(modifier.fillMaxSize()) {
        when (val current = state) {
            ProfileState.Loading -> LoadingScreen()

            ProfileState.Empty -> {
                if (interviewOpen) {
                    OnboardingScreen(
                        onComplete = { profile, body ->
                            interviewOpen = false
                            tabName = AppTab.TODAY.name
                            viewModel.completeInterview(profile, body)
                        },
                        onBack = { interviewOpen = false },
                    )
                } else {
                    WelcomeScreen(
                        onStart = { interviewOpen = true },
                        onRestore = {
                            restoreLauncher.launch(
                                arrayOf(
                                    "application/json",
                                    "application/octet-stream",
                                    "text/plain",
                                ),
                            )
                        },
                    )
                }
            }

            is ProfileState.Ready -> {
                val today = rememberToday()
                val weekIndex = PlanProgress.weekIndex(current.profile.createdAtEpochDay, today)
                val plan = remember(current.profile, weekIndex) {
                    PlanGenerator().generate(current.profile, weekIndex)
                }
                val targets = remember(current.profile, bodyStats) {
                    bodyStats?.let { NutritionCalculator.targets(current.profile, it) }
                }
                val streak = remember(sessions, today) {
                    StreakCalculator.current(sessions, today)
                }
                val todayLog = remember(dayLogs, today) {
                    dayLogs.firstOrNull { it.epochDay == today.toEpochDay() }
                        ?: DayLog(today.toEpochDay())
                }
                val sessionDone = remember(sessions, today) {
                    sessions.any { it.epochDay == today.toEpochDay() }
                }
                val workout = activeWorkoutId?.let { id ->
                    plan.workouts.firstOrNull { it.id == id }
                }

                fun exportNow() {
                    viewModel.prepareExport(
                        ProfileExport.encode(
                            profile = current.profile,
                            body = bodyStats,
                            sessions = sessions,
                            today = today,
                            days = dayLogs,
                        ),
                    )
                    exportLauncher.launch("forma-$today.json")
                }

                if (interviewOpen) {
                    OnboardingScreen(
                        onComplete = { updated, body ->
                            interviewOpen = false
                            tabName = AppTab.TODAY.name
                            viewModel.completeInterview(updated, body)
                        },
                        onBack = { interviewOpen = false },
                        initial = current.profile,
                        initialBody = bodyStats,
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
                            // A fast double tap must not write the session twice.
                            if (finishedSets == null) {
                                viewModel.recordSession(workout, logged)
                                finishedSets = logged
                            }
                        },
                    )
                } else if (eraseOpen) {
                    EraseScreen(
                        onCancel = { eraseOpen = false },
                        onConfirm = {
                            eraseOpen = false
                            tabName = AppTab.TODAY.name
                            viewModel.eraseEverything()
                        },
                    )
                } else if (mealOpen) {
                    LogMealScreen(
                        onSave = { meal ->
                            viewModel.addMeal(today.toEpochDay(), meal)
                            mealOpen = false
                        },
                        onClose = { mealOpen = false },
                    )
                } else if (bodyOpen) {
                    BodyScreen(
                        profile = current.profile,
                        saved = bodyStats,
                        onSave = { stats ->
                            viewModel.saveBodyStats(stats)
                            bodyOpen = false
                        },
                        onClose = { bodyOpen = false },
                    )
                } else {
                    // Back from another room returns to Today before leaving.
                    BackHandler(enabled = tab != AppTab.TODAY) {
                        tabName = AppTab.TODAY.name
                    }
                    Column(Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .consumeWindowInsets(WindowInsets.navigationBars),
                        ) {
                            when (tab) {
                                AppTab.TODAY -> HomeScreen(
                                    profile = current.profile,
                                    plan = plan,
                                    lastSession = lastSession,
                                    targets = targets,
                                    streak = streak,
                                    today = today,
                                    todayLog = todayLog,
                                    onRenewPlan = { viewModel.renewPlan(current.profile) },
                                    onOpenFuel = { tabName = AppTab.FUEL.name },
                                    onOpenPlan = { tabName = AppTab.PLAN.name },
                                    onStartWorkout = {
                                        finishedSets = null
                                        activeWorkoutId = it.id
                                    },
                                )

                                AppTab.PLAN -> PlanScreen(
                                    profile = current.profile,
                                    plan = plan,
                                    sessions = sessions,
                                    today = today,
                                    onStartWorkout = {
                                        finishedSets = null
                                        activeWorkoutId = it.id
                                    },
                                    onRenewPlan = { viewModel.renewPlan(current.profile) },
                                    onEditProfile = { interviewOpen = true },
                                )

                                AppTab.FUEL -> FuelScreen(
                                    profile = current.profile,
                                    body = bodyStats,
                                    targets = targets,
                                    todayLog = todayLog,
                                    sessionDone = sessionDone,
                                    today = today,
                                    onAddMeal = { mealOpen = true },
                                    onRemoveMeal = { id ->
                                        viewModel.removeMeal(today.toEpochDay(), id)
                                    },
                                    onAddWater = { delta ->
                                        viewModel.addWater(today.toEpochDay(), delta)
                                    },
                                    onOpenBody = { bodyOpen = true },
                                )

                                AppTab.YOU -> YouScreen(
                                    profile = current.profile,
                                    plan = plan,
                                    sessions = sessions,
                                    body = bodyStats,
                                    streak = streak,
                                    onEditProfile = { interviewOpen = true },
                                    onOpenBody = { bodyOpen = true },
                                    onExport = ::exportNow,
                                    onRestore = {
                                        restoreLauncher.launch(
                                            arrayOf(
                                                "application/json",
                                                "application/octet-stream",
                                                "text/plain",
                                            ),
                                        )
                                    },
                                    onErase = { eraseOpen = true },
                                )
                            }
                        }
                        FormaDock(
                            selected = tab,
                            onSelect = { tabName = it.name },
                        )
                    }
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

/**
 * Reads at most [maxChars] characters from a picked document, refusing files
 * that would not fit a backup rather than buffering something oversized.
 */
private fun readBounded(context: Context, uri: Uri, maxChars: Int): String? {
    val input = context.contentResolver.openInputStream(uri) ?: return null
    return input.use { stream ->
        val limit = maxChars * 4
        val output = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        while (true) {
            val read = stream.read(buffer)
            if (read < 0) break
            if (output.size() + read > limit) return null
            output.write(buffer, 0, read)
        }
        output.toString("UTF-8")
    }
}

/** Writes the prepared backup to the picked document. Never throws. */
private fun writeExport(context: Context, uri: Uri, json: String): Boolean =
    runCatching {
        val stream = context.contentResolver.openOutputStream(uri)
            ?: error("No output stream")
        stream.use { output -> output.write(json.toByteArray(Charsets.UTF_8)) }
    }.isSuccess

package app.forma.ui.workout

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import app.forma.domain.model.Exercise
import app.forma.domain.model.Movement
import app.forma.domain.model.SessionClock
import app.forma.domain.model.SessionLog
import app.forma.domain.model.Workout
import app.forma.ui.components.EditorialLabel
import app.forma.ui.components.EditorialRule
import app.forma.ui.components.FormaConfirmDialog
import app.forma.ui.components.FormaPrimaryButton
import app.forma.ui.components.FormaTextButton
import app.forma.ui.components.FormaWordmark
import app.forma.ui.components.MovementPlate
import app.forma.ui.components.figurePose
import app.forma.ui.components.formaContentWidth
import app.forma.ui.components.pressDown
import app.forma.ui.label
import app.forma.ui.theme.LocalFormaMotionEnabled
import app.forma.ui.theme.Signal
import kotlinx.coroutines.delay

@Composable
fun WorkoutScreen(
    workout: Workout,
    onExit: () -> Unit,
    onFinished: (loggedSets: Int, durationSec: Int) -> Unit,
    modifier: Modifier = Modifier,
    nowMs: () -> Long = System::currentTimeMillis,
) {
    var index by rememberSaveable(workout.id) { mutableIntStateOf(0) }
    var loggedSets by rememberSaveable(workout.id) {
        mutableStateOf(IntArray(workout.exercises.size))
    }
    var startedAtMs by rememberSaveable(workout.id) { mutableLongStateOf(nowMs()) }
    var elapsedSec by rememberSaveable(workout.id) { mutableIntStateOf(0) }
    var guideIndex by rememberSaveable(workout.id) { mutableStateOf<Int?>(null) }
    var restTotal by rememberSaveable(workout.id) { mutableIntStateOf(0) }
    var restRemaining by rememberSaveable(workout.id) { mutableIntStateOf(0) }
    var restKey by rememberSaveable(workout.id) { mutableIntStateOf(0) }
    var warmUpOpen by rememberSaveable(workout.id) {
        mutableStateOf(workout.warmUp.isNotEmpty())
    }
    var warmUpGuide by rememberSaveable(workout.id) { mutableStateOf<Int?>(null) }
    var confirmExit by rememberSaveable(workout.id) { mutableStateOf(false) }
    val exercise = workout.exercises[index.coerceIn(workout.exercises.indices)]
    val logged = loggedSets.getOrElse(index) { 0 }
    val isLast = index == workout.exercises.lastIndex
    val totalLogged = loggedSets.sum()
    val haptics = LocalHapticFeedback.current
    val view = LocalView.current
    val scrollState = rememberScrollState()

    // Each movement starts at its own heading, not wherever the last one was scrolled.
    LaunchedEffect(workout.id, index) {
        scrollState.scrollTo(0)
    }

    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    // The stopwatch runs from the moment the session opens, through the
    // warm-up and any form guide, and is saved with the finished session.
    LaunchedEffect(workout.id) {
        while (elapsedSec < SessionLog.MaxDurationSec) {
            elapsedSec = SessionClock.elapsedSeconds(startedAtMs, nowMs())
            delay(1_000)
        }
    }

    fun logSet(setIndex: Int) {
        val previous = loggedSets.getOrElse(index) { 0 }
        val next = if (previous == setIndex + 1) setIndex else setIndex + 1
        val updated = loggedSets.copyOf()
        updated[index] = next
        loggedSets = updated
        when {
            next > previous && next < exercise.sets -> {
                restTotal = restSecondsFor(exercise.movement)
                restRemaining = restTotal
                restKey += 1
            }
            next != previous -> {
                restTotal = 0
                restRemaining = 0
            }
        }
    }

    LaunchedEffect(restKey) {
        if (restRemaining == 0) return@LaunchedEffect
        while (restRemaining > 0) {
            delay(1_000)
            // The rest can be skipped or cleared by logging a set mid-delay.
            if (restRemaining > 0) restRemaining -= 1
        }
        if (restRemaining == 0 && restTotal > 0) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    fun requestExit() {
        if (totalLogged > 0) {
            confirmExit = true
        } else {
            onExit()
        }
    }

    BackHandler(enabled = guideIndex == null && warmUpGuide == null, onBack = ::requestExit)

    val guide = guideIndex?.let { workout.exercises.getOrNull(it) }
    if (guide != null) {
        ExerciseDetailScreen(
            exercise = guide,
            index = guideIndex ?: 0,
            total = workout.exercises.size,
            onBack = { guideIndex = null },
        )
        return
    }

    val warmUpExercise = warmUpGuide?.let { workout.warmUp.getOrNull(it) }
    if (warmUpExercise != null) {
        ExerciseDetailScreen(
            exercise = warmUpExercise,
            index = warmUpGuide ?: 0,
            total = workout.warmUp.size,
            onBack = { warmUpGuide = null },
        )
        return
    }

    if (warmUpOpen && workout.warmUp.isNotEmpty()) {
        WarmUpScreen(
            workout = workout,
            elapsedSec = elapsedSec,
            onExit = onExit,
            onOpenGuide = { warmUpGuide = it },
            onStart = { warmUpOpen = false },
            onSkip = { warmUpOpen = false },
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .formaContentWidth()
            .safeDrawingPadding()
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FormaWordmark()
            Text(
                text = "${workout.day.name.take(3)} · ${SessionClock.format(elapsedSec)}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FormaTextButton(text = "Exit", onClick = ::requestExit)
            EditorialLabel("${index + 1} / ${workout.exercises.size} movements")
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .testTag("workout-scroll"),
        ) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = exercise.name,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineLarge,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = exercise.movement.label,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelMedium,
            )

            Spacer(Modifier.height(16.dp))
            MovementPlate(
                exerciseName = exercise.name,
                pose = exercise.figurePose(),
                index = index,
                hint = "TAP FOR FORM",
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    guideIndex = index
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp),
            )

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Stat(value = exercise.sets.toString(), label = "SETS", modifier = Modifier.weight(1f))
                Box(
                    Modifier
                        .height(44.dp)
                        .padding(horizontal = 8.dp)
                        .size(width = 1.dp, height = 44.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                )
                Stat(
                    value = exercise.reps.substringBefore(" "),
                    unit = exercise.reps.substringAfter(" ", ""),
                    label = "REPS",
                    modifier = Modifier.weight(1.3f),
                )
                Box(
                    Modifier
                        .height(44.dp)
                        .padding(horizontal = 8.dp)
                        .size(width = 1.dp, height = 44.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                )
                Stat(
                    value = if (exercise.sets >= 3) "2-1-2" else "3-1-3",
                    label = "TEMPO",
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                repeat(exercise.sets) { setIndex ->
                    SetChip(
                        label = "SET ${setIndex + 1}",
                        done = setIndex < logged,
                        modifier = Modifier.weight(1f),
                        onClick = { logSet(setIndex) },
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = when {
                    logged == exercise.sets -> "All sets logged. Move on when you're ready."
                    isLast && totalLogged == 0 -> "Log at least one set to finish."
                    else -> "Tap each set as you finish it."
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )

            if (restRemaining > 0 && restTotal > 0) {
                Spacer(Modifier.height(12.dp))
                RestPanel(
                    remaining = restRemaining,
                    total = restTotal,
                    onSkip = {
                        restRemaining = 0
                        restTotal = 0
                    },
                )
            }

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(16.dp),
            ) {
                Box(
                    Modifier
                        .size(width = 3.dp, height = 54.dp)
                        .background(Signal),
                )
                Spacer(Modifier.size(14.dp))
                Column {
                    Text(
                        text = "COACH'S CUE",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = exercise.cue,
                        color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            EditorialRule()
            Spacer(Modifier.height(14.dp))
            workout.exercises.forEachIndexed { dotIndex, item ->
                val interactionSource = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressDown(interactionSource, pressedScale = 0.985f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Button,
                        ) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            guideIndex = dotIndex
                        }
                        .padding(vertical = 11.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (dotIndex == index) 9.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (dotIndex == index) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                },
                            ),
                    )
                    Spacer(Modifier.size(12.dp))
                    Text(
                        text = item.name,
                        modifier = Modifier.weight(1f),
                        color = if (dotIndex == index) {
                            MaterialTheme.colorScheme.onBackground
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = "${item.sets} × ${item.reps}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Spacer(Modifier.size(10.dp))
                    Text(
                        text = "›",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        FormaPrimaryButton(
            text = if (isLast) "Finish session" else "Next movement",
            enabled = !isLast || totalLogged > 0,
            onClick = {
                if (isLast) {
                    onFinished(
                        loggedSets.sum(),
                        SessionClock.elapsedSeconds(startedAtMs, nowMs()),
                    )
                } else {
                    restRemaining = 0
                    restTotal = 0
                    index += 1
                }
            },
        )
        Spacer(Modifier.height(14.dp))
    }

    if (confirmExit) {
        FormaConfirmDialog(
            label = "Leave session",
            title = "Leave this session?",
            body = "You have $totalLogged logged set${if (totalLogged == 1) "" else "s"}. " +
                "Leaving now discards them — nothing is saved until you finish.",
            confirmLabel = "Discard session",
            dismissLabel = "Keep going",
            destructive = true,
            onConfirm = {
                confirmExit = false
                onExit()
            },
            onDismiss = { confirmExit = false },
        )
    }
}

@Composable
private fun WarmUpScreen(
    workout: Workout,
    elapsedSec: Int,
    onExit: () -> Unit,
    onOpenGuide: (Int) -> Unit,
    onStart: () -> Unit,
    onSkip: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .formaContentWidth()
            .safeDrawingPadding()
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FormaWordmark()
            Text(
                text = "${workout.day.name.take(3)} · ${SessionClock.format(elapsedSec)}",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FormaTextButton(text = "Exit", onClick = onExit)
            EditorialLabel("Warm up")
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "MEET YOUR\nBODY FIRST.",
                color = colors.onBackground,
                style = MaterialTheme.typography.displayMedium,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Three slow minutes, then the work. Tap any movement for its form notes.",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(22.dp))
            workout.warmUp.forEachIndexed { index, exercise ->
                WarmUpRow(
                    index = index,
                    exercise = exercise,
                    onClick = { onOpenGuide(index) },
                )
                EditorialRule(color = colors.outline.copy(alpha = 0.24f))
            }
            Spacer(Modifier.height(26.dp))
            Text(
                text = "“Arrive before you begin.”",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(24.dp))
        }

        FormaPrimaryButton(text = "Start set one", onClick = onStart)
        Spacer(Modifier.height(4.dp))
        FormaTextButton(
            text = "Skip warm-up",
            onClick = onSkip,
            color = colors.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun WarmUpRow(
    index: Int,
    exercise: Exercise,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressDown(interactionSource, pressedScale = 0.985f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = (index + 1).toString().padStart(2, '0'),
            color = colors.primary,
            style = MaterialTheme.typography.labelSmall,
        )
        Spacer(Modifier.size(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = exercise.name,
                color = colors.onBackground,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = exercise.reps,
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
        }
        Text(
            text = "›",
            color = colors.primary,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun RestPanel(
    remaining: Int,
    total: Int,
    onSkip: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val motion = LocalFormaMotionEnabled.current
    val fraction by animateFloatAsState(
        targetValue = if (total <= 0) 0f else (remaining.toFloat() / total).coerceIn(0f, 1f),
        animationSpec = if (motion) tween(durationMillis = 950, easing = LinearEasing) else snap(),
        label = "restRemaining",
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surfaceVariant.copy(alpha = 0.55f))
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EditorialLabel("Rest")
            FormaTextButton(
                text = "Skip",
                onClick = onSkip,
                color = colors.onSurfaceVariant,
            )
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = restClock(remaining),
                color = colors.onBackground,
                style = MaterialTheme.typography.displaySmall,
            )
            Text(
                text = "UNTIL THE NEXT SET",
                modifier = Modifier.padding(start = 10.dp, bottom = 6.dp),
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape)
                .background(colors.outline.copy(alpha = 0.25f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(3.dp)
                    .background(colors.primary),
            )
        }
    }
}

private fun restClock(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val minutes = (safe / 60).toString().padStart(2, '0')
    val rest = (safe % 60).toString().padStart(2, '0')
    return "$minutes:$rest"
}

private fun restSecondsFor(movement: Movement): Int = when (movement) {
    Movement.MOBILITY -> 30
    Movement.CARDIO, Movement.CORE, Movement.PLANK -> 45
    Movement.SQUAT, Movement.HINGE, Movement.PUSH, Movement.PULL, Movement.LUNGE -> 90
}

@Composable
private fun SetChip(
    label: String,
    done: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .height(48.dp)
            .pressDown(interactionSource, pressedScale = 0.95f)
            .clip(shape)
            .background(if (done) colors.primary else colors.surfaceVariant.copy(alpha = 0.5f))
            .border(
                width = 1.dp,
                color = if (done) colors.primary else colors.outline.copy(alpha = 0.6f),
                shape = shape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .semantics(mergeDescendants = true) {
                role = Role.Button
                stateDescription = if (done) "Logged" else "Not logged"
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (done) colors.onPrimary else colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun Stat(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    unit: String = "",
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium,
            )
            if (unit.isNotBlank()) {
                Text(
                    text = unit,
                    modifier = Modifier.padding(start = 3.dp, bottom = 3.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

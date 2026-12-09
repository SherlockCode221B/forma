package app.forma.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.forma.domain.model.MacroTargets
import app.forma.domain.model.SessionLog
import app.forma.domain.model.TrainingPlan
import app.forma.domain.model.UserProfile
import app.forma.domain.model.Workout
import app.forma.domain.plan.PlanProgress
import app.forma.ui.shortLabel
import app.forma.ui.components.EditorialLabel
import app.forma.ui.components.EditorialRule
import app.forma.ui.components.FigurePose
import app.forma.ui.components.FormaPrimaryButton
import app.forma.ui.components.FormaTextButton
import app.forma.ui.components.FormaWordmark
import app.forma.ui.components.MotionFigure
import app.forma.ui.components.toFigurePose
import app.forma.ui.label
import app.forma.ui.theme.Signal
import app.forma.ui.theme.Volt
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.text.NumberFormat
import java.util.Locale

private val CardInk = Color(0xFF141411)
private val CardBone = Color(0xFFF4EFE2)

@Composable
fun HomeScreen(
    profile: UserProfile,
    plan: TrainingPlan,
    onStartWorkout: (Workout) -> Unit,
    lastSession: SessionLog? = null,
    targets: MacroTargets? = null,
    streak: Int = 0,
    onOpenFuel: () -> Unit = {},
    onOpenLog: () -> Unit = {},
    onEditProfile: () -> Unit = {},
    onEraseData: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val today = remember { LocalDate.now() }
    val weekIndex = PlanProgress.weekIndex(profile.createdAtEpochDay, today)
    var confirmingErase by rememberSaveable { mutableStateOf(false) }
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val currentWorkout = plan.workouts.firstOrNull { it.day == today.dayOfWeek }
    val nextWorkout = currentWorkout
        ?: plan.workouts.firstOrNull { it.day.value > today.dayOfWeek.value }
        ?: plan.workouts.first()
    val keptWorkoutId = lastSession
        ?.takeIf { it.epochDay == today.toEpochDay() }
        ?.workoutId

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val step = 36.dp.toPx()
            var x = step
            while (x < size.width) {
                drawLine(
                    color = colors.outline.copy(alpha = 0.08f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx(),
                )
                x += step
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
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
                    text = today.format(DateTimeFormatter.ofPattern("EEE dd MMM", Locale.ENGLISH))
                        .uppercase(Locale.ENGLISH),
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                )
            }

            Spacer(Modifier.height(34.dp))
            EditorialLabel(greeting(profile.name))
            Spacer(Modifier.height(10.dp))
            Text(
                text = plan.title,
                color = colors.onBackground,
                style = MaterialTheme.typography.displayMedium,
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = plan.subtitle,
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "WEEK $weekIndex / ${PlanProgress.Weeks}",
                    color = colors.primary,
                    style = MaterialTheme.typography.labelSmall,
                )
            }

            Spacer(Modifier.height(24.dp))
            WeekStrip(
                today = today,
                monday = monday,
                plan = plan,
                completedDay = plan.workouts.firstOrNull { it.id == keptWorkoutId }?.day,
            )
            if (streak >= 2) {
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(colors.primary),
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(
                        text = "$streak DAYS KEPT IN A ROW",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }

            Spacer(Modifier.height(28.dp))
            EditorialLabel(
                if (currentWorkout != null) "Today / ${today.dayOfWeek.shortLabel}" else "Next up",
                accent = Signal,
            )
            Spacer(Modifier.height(10.dp))
            WorkoutCard(
                workout = nextWorkout,
                isToday = currentWorkout != null,
                completed = nextWorkout.id == keptWorkoutId,
                onStart = { onStartWorkout(nextWorkout) },
            )

            Spacer(Modifier.height(30.dp))
            EditorialLabel("Fuel", accent = Signal)
            Spacer(Modifier.height(10.dp))
            if (targets != null) {
                FuelTargets(targets = targets, onClick = onOpenFuel)
            } else {
                FuelSetup(onClick = onOpenFuel)
            }

            Spacer(Modifier.height(30.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EditorialLabel("The week")
                Text(
                    text = "${plan.workouts.size} sessions",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Spacer(Modifier.height(6.dp))
            EditorialRule()
            plan.workouts.forEach { workout ->
                WeekRow(
                    workout = workout,
                    isToday = workout.day == today.dayOfWeek,
                    completed = workout.id == keptWorkoutId,
                    onClick = { onStartWorkout(workout) },
                )
                EditorialRule(color = colors.outline.copy(alpha = 0.24f))
            }

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FormaTextButton(text = "Training log", onClick = onOpenLog)
                FormaTextButton(text = "Edit my plan", onClick = onEditProfile)
            }

            Spacer(Modifier.height(20.dp))
            Text(
                text = "“The plan is a promise you keep to yourself.”",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )

            Spacer(Modifier.height(24.dp))
            if (confirmingErase) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.error.copy(alpha = 0.07f))
                        .padding(16.dp),
                ) {
                    Text(
                        text = "ERASE EVERYTHING?",
                        color = colors.error,
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Your profile, targets, and training log will be deleted from this phone. This cannot be undone.",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FormaTextButton(
                            text = "Keep my data",
                            onClick = { confirmingErase = false },
                        )
                        FormaTextButton(
                            text = "Erase",
                            onClick = onEraseData,
                            color = colors.error,
                        )
                    }
                }
            } else {
                FormaTextButton(
                    text = "Erase my data",
                    onClick = { confirmingErase = true },
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun FuelTargets(
    targets: MacroTargets,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val calories = remember(targets.calories) {
        NumberFormat.getIntegerInstance(Locale.US).format(targets.calories)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surfaceVariant.copy(alpha = 0.55f))
            .clickable(onClick = onClick)
            .padding(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = calories,
                    color = colors.onBackground,
                    style = MaterialTheme.typography.headlineLarge,
                )
                Text(
                    text = "KCAL / DAY",
                    modifier = Modifier.padding(start = 7.dp, bottom = 4.dp),
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Text(
                text = "EDIT",
                color = colors.primary,
                style = MaterialTheme.typography.labelSmall,
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
            MacroFigure(letter = "P", grams = targets.proteinG)
            MacroFigure(letter = "C", grams = targets.carbsG)
            MacroFigure(letter = "F", grams = targets.fatG)
        }
    }
}

@Composable
private fun MacroFigure(
    letter: String,
    grams: Int,
) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = letter,
            color = colors.primary,
            style = MaterialTheme.typography.labelSmall,
        )
        Spacer(Modifier.size(5.dp))
        Text(
            text = "$grams g",
            color = colors.onBackground,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

@Composable
private fun FuelSetup(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Find your daily targets",
                color = colors.onBackground,
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Calories and macros from your body stats",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Spacer(Modifier.size(12.dp))
        Text(
            text = "SET UP",
            color = colors.primary,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun WeekStrip(
    today: LocalDate,
    monday: LocalDate,
    plan: TrainingPlan,
    completedDay: DayOfWeek?,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        DayOfWeek.entries.forEach { day ->
            val date = monday.plusDays((day.value - 1).toLong())
            val hasWorkout = plan.workouts.any { it.day == day }
            val isToday = today.dayOfWeek == day
            val isKept = completedDay == day
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Text(
                    text = day.shortLabel,
                    color = if (isToday) colors.onBackground else colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isKept -> colors.primary
                                isToday -> colors.onBackground
                                else -> Color.Transparent
                            },
                        )
                        .then(
                            if (hasWorkout && !isToday && !isKept) {
                                Modifier.border(
                                    width = 1.dp,
                                    color = colors.outline.copy(alpha = 0.55f),
                                    shape = CircleShape,
                                )
                            } else {
                                Modifier
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = date.dayOfMonth.toString(),
                        color = when {
                            isKept -> colors.onPrimary
                            isToday -> colors.background
                            else -> colors.onBackground
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                hasWorkout -> colors.primary
                                else -> Color.Transparent
                            },
                        ),
                )
            }
        }
    }
}

@Composable
private fun WorkoutCard(
    workout: Workout,
    isToday: Boolean,
    completed: Boolean,
    onStart: () -> Unit,
) {
    val firstPose = workout.exercises.firstOrNull()?.movement?.toFigurePose() ?: FigurePose.SQUAT
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val cardColor = if (dark) MaterialTheme.colorScheme.surfaceVariant else CardInk
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(cardColor)
            .padding(20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(Modifier.weight(1f)) {
                EditorialLabel(
                    text = when {
                        completed -> "Kept today"
                        isToday -> "Ready when you are"
                        else -> "Make room for it"
                    },
                    color = CardBone.copy(alpha = if (completed) 0.82f else 0.62f),
                    accent = Volt,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = workout.title,
                    color = CardBone,
                    style = MaterialTheme.typography.headlineLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = workout.movements.joinToString(" · ") { it.label },
                    color = CardBone.copy(alpha = 0.58f),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            MotionFigure(
                pose = firstPose,
                modifier = Modifier
                    .size(width = 104.dp, height = 118.dp)
                    .padding(start = 8.dp),
                lineColor = CardBone,
                jointColor = Signal,
                accentColor = Volt,
                description = "Animated demonstration of ${workout.exercises.firstOrNull()?.name ?: "the first movement"}",
            )
        }

        Spacer(Modifier.height(16.dp))
        EditorialRule(color = CardBone.copy(alpha = 0.16f))
        Spacer(Modifier.height(6.dp))
        workout.exercises.forEachIndexed { index, exercise ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = (index + 1).toString().padStart(2, '0'),
                    color = Signal,
                    style = MaterialTheme.typography.labelSmall,
                )
                Spacer(Modifier.size(12.dp))
                Text(
                    text = exercise.name,
                    modifier = Modifier.weight(1f),
                    color = CardBone,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${exercise.sets} × ${exercise.reps}",
                    color = CardBone.copy(alpha = 0.62f),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        FormaPrimaryButton(
            text = if (completed) {
                "Train again · ${workout.estimatedMinutes} min"
            } else {
                "Start session · ${workout.estimatedMinutes} min"
            },
            onClick = onStart,
            containerColor = Signal,
            contentColor = CardInk,
        )
    }
}

@Composable
private fun WeekRow(
    workout: Workout,
    isToday: Boolean,
    completed: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = workout.day.shortLabel,
            color = if (isToday) colors.primary else colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
        Spacer(Modifier.size(18.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = workout.title,
                color = colors.onBackground,
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = workout.movements.joinToString(" · ") { it.label },
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = if (completed) "KEPT" else "${workout.estimatedMinutes} min",
            color = if (completed) colors.primary else colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

private fun greeting(name: String): String {
    val hour = LocalTime.now().hour
    val part = when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }
    return if (name.isBlank()) part else "$part, $name"
}

private fun Color.luminance(): Float =
    0.2126f * red + 0.7152f * green + 0.0722f * blue

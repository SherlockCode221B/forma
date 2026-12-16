package app.forma.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.forma.domain.model.DayLog
import app.forma.domain.model.MacroTargets
import app.forma.domain.model.SessionLog
import app.forma.domain.model.TrainingPlan
import app.forma.domain.model.UserProfile
import app.forma.domain.model.Workout
import app.forma.domain.plan.PlanProgress
import app.forma.ui.components.EditorialLabel
import app.forma.ui.components.EditorialRule
import app.forma.ui.components.FigurePose
import app.forma.ui.components.FormaPrimaryButton
import app.forma.ui.components.FormaTextButton
import app.forma.ui.components.FormaWordmark
import app.forma.ui.components.MotionFigure
import app.forma.ui.components.TrainingWeekStrip
import app.forma.ui.components.figurePose
import app.forma.ui.components.formaContentWidth
import app.forma.ui.components.pressDown
import app.forma.ui.components.rememberHour
import app.forma.ui.components.rememberToday
import app.forma.ui.label
import app.forma.ui.shortLabel
import app.forma.ui.theme.Signal
import app.forma.ui.theme.Volt
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

private val CardInk = Color(0xFF141411)
private val CardBone = Color(0xFFF4EFE2)

@Composable
fun HomeScreen(
    profile: UserProfile,
    plan: TrainingPlan,
    onStartWorkout: (Workout) -> Unit,
    modifier: Modifier = Modifier,
    lastSession: SessionLog? = null,
    sessions: List<SessionLog> = emptyList(),
    targets: MacroTargets? = null,
    streak: Int = 0,
    onRenewPlan: () -> Unit = {},
    onOpenFuel: () -> Unit = {},
    onOpenPlan: () -> Unit = {},
    todayLog: DayLog? = null,
    today: LocalDate = rememberToday(),
) {
    val colors = MaterialTheme.colorScheme
    val hour = rememberHour()
    val weekIndex = PlanProgress.weekIndex(profile.createdAtEpochDay, today)
    val planComplete = PlanProgress.isComplete(profile.createdAtEpochDay, today)
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val currentWorkout = plan.workouts.firstOrNull { it.day == today.dayOfWeek }
    val nextWorkout = currentWorkout
        ?: plan.workouts.firstOrNull { it.day.value > today.dayOfWeek.value }
        ?: plan.workouts.first()
    val keptTodayIds = remember(sessions, lastSession, today) {
        buildSet {
            sessions
                .filter { it.epochDay == today.toEpochDay() }
                .forEach { add(it.workoutId) }
            lastSession
                ?.takeIf { it.epochDay == today.toEpochDay() }
                ?.let { add(it.workoutId) }
        }
    }
    val keptToday = keptTodayIds.isNotEmpty()
    val day = todayLog ?: DayLog(today.toEpochDay())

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
                .formaContentWidth()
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

            Spacer(Modifier.height(30.dp))
            EditorialLabel(greeting(profile.name, hour))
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
                    modifier = Modifier.weight(1f),
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.size(10.dp))
                Text(
                    text = if (planComplete) {
                        "PLAN COMPLETE"
                    } else {
                        "WEEK $weekIndex / ${PlanProgress.Weeks}"
                    },
                    color = colors.primary,
                    style = MaterialTheme.typography.labelSmall,
                )
            }

            Spacer(Modifier.height(22.dp))
            TrainingWeekStrip(
                today = today,
                monday = monday,
                plan = plan,
                completedDay = plan.workouts.firstOrNull { it.id in keptTodayIds }?.day,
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

            if (planComplete) {
                Spacer(Modifier.height(18.dp))
                NextBlockCard(onRenew = onRenewPlan)
            }

            Spacer(Modifier.height(26.dp))
            EditorialLabel(
                if (currentWorkout != null) "Today / ${today.dayOfWeek.shortLabel}" else "Next up",
                accent = Signal,
            )
            Spacer(Modifier.height(10.dp))
            WorkoutCard(
                workout = nextWorkout,
                isToday = currentWorkout != null,
                completed = nextWorkout.id in keptTodayIds,
                onStart = { onStartWorkout(nextWorkout) },
            )

            Spacer(Modifier.height(26.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EditorialLabel("Today's numbers", accent = Signal)
                FormaTextButton(text = "Open fuel", onClick = onOpenFuel)
            }
            Spacer(Modifier.height(8.dp))
            TodayNumbers(
                targets = targets,
                day = day,
                sessionDone = keptToday,
                onOpenFuel = onOpenFuel,
                onOpenPlan = onOpenPlan,
            )

            Spacer(Modifier.height(26.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EditorialLabel("The week")
                FormaTextButton(text = "Open plan", onClick = onOpenPlan)
            }
            Spacer(Modifier.height(6.dp))
            EditorialRule()
            plan.workouts.forEach { workout ->
                WeekRow(
                    workout = workout,
                    isToday = workout.day == today.dayOfWeek,
                    completed = workout.id in keptTodayIds,
                    onClick = { onStartWorkout(workout) },
                )
                EditorialRule(color = colors.outline.copy(alpha = 0.24f))
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = "“The plan is a promise you keep to yourself.”",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun TodayNumbers(
    targets: MacroTargets?,
    day: DayLog,
    sessionDone: Boolean,
    onOpenFuel: () -> Unit,
    onOpenPlan: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val format = remember { NumberFormat.getIntegerInstance(Locale.US) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surfaceVariant.copy(alpha = 0.5f)),
    ) {
        NumberCell(
            value = format.format(day.calories),
            unit = if (targets == null) "KCAL" else "OF ${format.format(targets.calories)}",
            label = "FUEL",
            onClick = onOpenFuel,
            modifier = Modifier.weight(1f),
        )
        NumberCell(
            value = day.waterMl.toString(),
            unit = "ML",
            label = "WATER",
            onClick = onOpenFuel,
            modifier = Modifier.weight(1f),
        )
        NumberCell(
            value = if (sessionDone) "KEPT" else "—",
            unit = if (sessionDone) "TODAY" else "SESSION",
            label = "TRAIN",
            onClick = onOpenPlan,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun NumberCell(
    value: String,
    unit: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .pressDown(interactionSource, pressedScale = 0.97f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 16.dp),
    ) {
        Text(
            text = value,
            color = colors.onBackground,
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = unit,
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = label,
            color = colors.primary,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun NextBlockCard(onRenew: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(colors.primary)
            .padding(20.dp),
    ) {
        Text(
            text = "FOUR WEEKS KEPT.",
            color = colors.onPrimary.copy(alpha = 0.72f),
            style = MaterialTheme.typography.labelSmall,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Build the next block.",
            color = colors.onPrimary,
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Week one starts lighter on purpose. Your log and fuel targets stay.",
            color = colors.onPrimary.copy(alpha = 0.78f),
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(Modifier.height(12.dp))
        FormaTextButton(
            text = "Start a new block",
            onClick = onRenew,
            color = colors.onPrimary,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun WorkoutCard(
    workout: Workout,
    isToday: Boolean,
    completed: Boolean,
    onStart: () -> Unit,
) {
    val firstPose = workout.exercises.firstOrNull()?.figurePose() ?: FigurePose.SQUAT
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

private fun greeting(name: String, hour: Int): String {
    val part = when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }
    return if (name.isBlank()) part else "$part, $name"
}

private fun Color.luminance(): Float =
    0.2126f * red + 0.7152f * green + 0.0722f * blue

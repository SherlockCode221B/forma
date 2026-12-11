package app.forma.ui.diary

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import app.forma.domain.history.MonthGrid
import app.forma.domain.history.MonthGrids
import app.forma.domain.model.SessionExercise
import app.forma.domain.model.SessionLog
import app.forma.domain.model.TrainingPlan
import app.forma.ui.components.EditorialLabel
import app.forma.ui.components.EditorialRule
import app.forma.ui.components.FormaTextButton
import app.forma.ui.components.FormaWordmark
import app.forma.ui.components.formaContentWidth
import app.forma.ui.label
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DiaryScreen(
    plan: TrainingPlan,
    sessions: List<SessionLog>,
    onExport: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)
    val colors = MaterialTheme.colorScheme
    val workouts = remember(plan) { plan.workouts.associateBy { it.id } }
    val ordered = remember(sessions) {
        sessions.sortedByDescending { it.epochDay }
    }
    val totalSets = ordered.sumOf { it.loggedSets }
    val daysKept = ordered.distinctBy { it.epochDay }.size
    val keptEpochDays = remember(ordered) { ordered.map { it.epochDay }.toSet() }
    var expandedIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    Column(
        modifier = modifier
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                FormaTextButton(
                    text = "Export",
                    onClick = onExport,
                    color = colors.primary,
                )
                Spacer(Modifier.width(12.dp))
                FormaTextButton(text = "Close", onClick = onClose)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(16.dp))
            EditorialLabel("Training log")
            Spacer(Modifier.height(10.dp))
            Text(
                text = buildAnnotatedString {
                    append("WORK\n")
                    withStyle(SpanStyle(color = colors.primary)) {
                        append("KEPT.")
                    }
                },
                color = colors.onBackground,
                style = MaterialTheme.typography.displayLarge,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Every finished session, written down here and nowhere else.",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )

            Spacer(Modifier.height(24.dp))
            EditorialRule()
            Spacer(Modifier.height(18.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                DiaryStat(
                    value = ordered.size.toString(),
                    label = "SESSIONS",
                    modifier = Modifier.weight(1f),
                )
                DiaryStat(
                    value = totalSets.toString(),
                    label = "SETS",
                    modifier = Modifier.weight(1f),
                )
                DiaryStat(
                    value = daysKept.toString(),
                    label = "DAYS KEPT",
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(20.dp))
            EditorialRule()

            if (ordered.isEmpty()) {
                EmptyDiary()
            } else {
                var previousMonth = ""
                ordered.forEachIndexed { index, session ->
                    val date = LocalDate.ofEpochDay(session.epochDay)
                    val month = date.format(MonthFormat).uppercase(Locale.ENGLISH)
                    if (month != previousMonth) {
                        Spacer(Modifier.height(24.dp))
                        MonthHeader(
                            title = month,
                            grid = MonthGrids.build(YearMonth.from(date), keptEpochDays),
                            showWeekdays = previousMonth.isEmpty(),
                        )
                        Spacer(Modifier.height(6.dp))
                        previousMonth = month
                    }
                    val workout = workouts[session.workoutId]
                    val snapshot = session.exercises.takeIf { it.isNotEmpty() }
                    val exercises = snapshot ?: workout?.exercises?.map { exercise ->
                        SessionExercise(
                            name = exercise.name,
                            sets = exercise.sets,
                            reps = exercise.reps,
                        )
                    }.orEmpty()
                    DiaryRow(
                        date = date,
                        session = session,
                        title = session.workoutTitle.takeIf { it.isNotBlank() }
                            ?: workout?.title
                            ?: "Session",
                        movements = if (snapshot != null) {
                            ""
                        } else {
                            workout?.movements
                                ?.joinToString(" · ") { it.label }
                                .orEmpty()
                        },
                        expanded = expandedIndex == index,
                        onToggle = {
                            expandedIndex = if (expandedIndex == index) null else index
                        },
                    )
                    if (expandedIndex == index) {
                        SessionBreakdown(
                            exercises = exercises,
                            loggedSets = session.loggedSets,
                        )
                    }
                    EditorialRule(color = colors.outline.copy(alpha = 0.24f))
                }
                Spacer(Modifier.height(26.dp))
                Text(
                    text = "“The record is the reward.”",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
private fun DiaryStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineLarge,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun DiaryRow(
    date: LocalDate,
    session: SessionLog,
    title: String,
    movements: String,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("diary-entry")
            .clickable(onClick = onToggle)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                stateDescription = if (expanded) "Expanded" else "Collapsed"
            }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.width(58.dp)) {
            Text(
                text = date.dayOfMonth.toString().padStart(2, '0'),
                color = colors.onBackground,
                style = MaterialTheme.typography.displaySmall,
            )
            Text(
                text = date.dayOfWeek.name.take(3),
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = colors.onBackground,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (movements.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = movements,
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = session.loggedSets.toString(),
                color = colors.primary,
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = "SETS",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (expanded) "−" else "+",
                color = colors.primary,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@Composable
private fun SessionBreakdown(
    exercises: List<SessionExercise>,
    loggedSets: Int,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 72.dp, end = 4.dp, bottom = 14.dp),
    ) {
        Text(
            text = "$loggedSets SETS LOGGED",
            color = colors.primary,
            style = MaterialTheme.typography.labelSmall,
        )
        if (exercises.isEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "This session is no longer part of your current plan.",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
            return@Column
        }
        Spacer(Modifier.height(4.dp))
        exercises.forEachIndexed { index, exercise ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = (index + 1).toString().padStart(2, '0'),
                    color = colors.primary,
                    style = MaterialTheme.typography.labelSmall,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = exercise.name,
                    modifier = Modifier.weight(1f),
                    color = colors.onBackground,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${exercise.sets} × ${exercise.reps}",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

@Composable
private fun EmptyDiary() {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 32.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colors.primary),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "NOTHING LOGGED YET",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = "Your first session lands here the moment you finish it.",
            color = colors.onBackground,
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.surfaceVariant.copy(alpha = 0.55f))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Start from the plan. One session is all it takes.",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun MonthHeader(
    title: String,
    grid: MonthGrid,
    showWeekdays: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column {
            EditorialLabel(title)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${grid.keptCount} KEPT",
                color = if (grid.keptCount > 0) colors.primary else colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
        }
        MonthMarks(grid = grid, showWeekdays = showWeekdays)
    }
}

@Composable
private fun MonthMarks(
    grid: MonthGrid,
    showWeekdays: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (showWeekdays) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                WeekdayInitials.forEach { initial ->
                    Box(
                        modifier = Modifier.size(12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = initial,
                            color = colors.onSurfaceVariant.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
        grid.weeks.forEach { week ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { kept ->
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                when (kept) {
                                    true -> colors.primary
                                    false -> colors.onBackground.copy(alpha = 0.10f)
                                    null -> Color.Transparent
                                },
                            ),
                    )
                }
            }
        }
    }
}

private val WeekdayInitials = listOf("M", "T", "W", "T", "F", "S", "S")

private val MonthFormat: DateTimeFormatter =
    DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)

package app.forma.ui.plan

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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.forma.domain.model.NoiseTolerance
import app.forma.domain.model.SessionLog
import app.forma.domain.model.TrainingPlan
import app.forma.domain.model.UserProfile
import app.forma.domain.model.Workout
import app.forma.domain.plan.PlanProgress
import app.forma.ui.components.EditorialLabel
import app.forma.ui.components.EditorialRule
import app.forma.ui.components.FormaTextButton
import app.forma.ui.components.FormaWordmark
import app.forma.ui.components.TrainingWeekStrip
import app.forma.ui.components.formaContentWidth
import app.forma.ui.components.pressDown
import app.forma.ui.components.rememberToday
import app.forma.ui.label
import app.forma.ui.shortLabel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

@Composable
fun PlanScreen(
    profile: UserProfile,
    plan: TrainingPlan,
    sessions: List<SessionLog>,
    onStartWorkout: (Workout) -> Unit,
    onRenewPlan: () -> Unit,
    onEditProfile: () -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = rememberToday(),
) {
    val colors = MaterialTheme.colorScheme
    val weekIndex = PlanProgress.weekIndex(profile.createdAtEpochDay, today)
    val complete = PlanProgress.isComplete(profile.createdAtEpochDay, today)
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val doneToday = sessions
        .filter { it.epochDay == today.toEpochDay() }
        .map { it.workoutId }
        .toSet()
    val weekStart = monday.toEpochDay()
    val weekSessions = sessions.filter { it.epochDay in weekStart..today.toEpochDay() }
    val weekKept = weekSessions.distinctBy { it.epochDay }.size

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
            Text(
                text = "PLAN",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(22.dp))
            EditorialLabel("The block")
            Spacer(Modifier.height(8.dp))
            Text(
                text = plan.title,
                color = colors.onBackground,
                style = MaterialTheme.typography.displayMedium,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = plan.subtitle,
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )

            Spacer(Modifier.height(20.dp))
            WeekProgress(weekIndex = weekIndex, complete = complete)
            Spacer(Modifier.height(18.dp))
            TrainingWeekStrip(
                today = today,
                monday = monday,
                plan = plan,
                completedDay = plan.workouts.firstOrNull { it.id in doneToday }?.day,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = if (complete) {
                    "The four-week block is done. Start a new one whenever you are ready."
                } else {
                    "$weekKept session${if (weekKept == 1) "" else "s"} kept this week · " +
                        "${plan.workouts.size} planned"
                },
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )

            if (complete) {
                Spacer(Modifier.height(18.dp))
                RenewCard(onRenew = onRenewPlan)
            }

            Spacer(Modifier.height(26.dp))
            EditorialLabel("Sessions")
            Spacer(Modifier.height(6.dp))
            EditorialRule()
            plan.workouts.forEach { workout ->
                PlanRow(
                    workout = workout,
                    isToday = workout.day == today.dayOfWeek,
                    kept = workout.id in doneToday,
                    onClick = { onStartWorkout(workout) },
                )
                EditorialRule(color = colors.outline.copy(alpha = 0.24f))
            }

            Spacer(Modifier.height(24.dp))
            EditorialLabel("Built around you")
            Spacer(Modifier.height(8.dp))
            SetupRow("KIT", kitLabel(profile))
            SetupRow("NOISE", if (profile.noise == NoiseTolerance.QUIET) "Quiet floor" else "Some noise fine")
            SetupRow("EXPERIENCE", profile.experience.name.lowercase().replaceFirstChar { it.uppercase() })
            SetupRow("WEEK", "${profile.daysPerWeek} days · ${profile.minutesPerSession} min")
            Spacer(Modifier.height(18.dp))
            Text(
                text = "Each week adds a set to the front of the session. Change any answer and the plan is rebuilt.",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )

            Spacer(Modifier.height(22.dp))
            FormaTextButton(
                text = "Edit my plan",
                onClick = onEditProfile,
                color = colors.primary,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(20.dp))
            Text(
                text = "“Train for the week you can actually keep.”",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
private fun WeekProgress(
    weekIndex: Int,
    complete: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = if (complete) "BLOCK COMPLETE" else "WEEK ${weekIndex.toString().padStart(2, '0')}",
                color = colors.onBackground,
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = "${PlanProgress.Weeks} WEEKS",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(PlanProgress.Weeks) { index ->
                val filled = complete || index < weekIndex
                val current = !complete && index == weekIndex - 1
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(if (current) 8.dp else 5.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                current -> colors.primary
                                filled -> colors.onBackground
                                else -> colors.outline.copy(alpha = 0.25f)
                            },
                        ),
                )
            }
        }
    }
}

@Composable
private fun PlanRow(
    workout: Workout,
    isToday: Boolean,
    kept: Boolean,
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
                onClick = onClick,
            )
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.size(width = 46.dp, height = 46.dp)) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            kept -> colors.primary
                            isToday -> colors.onBackground
                            else -> colors.surfaceVariant.copy(alpha = 0.6f)
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = workout.day.shortLabel,
                    color = when {
                        kept -> colors.onPrimary
                        isToday -> colors.background
                        else -> colors.onBackground
                    },
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
        Spacer(Modifier.size(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = workout.title,
                color = colors.onBackground,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = workout.movements.joinToString(" · ") { it.label },
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "${workout.exercises.size} movements · ${workout.estimatedMinutes} min",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Spacer(Modifier.size(10.dp))
        Text(
            text = when {
                kept -> "AGAIN"
                isToday -> "START"
                else -> "OPEN"
            },
            color = if (kept || isToday) colors.primary else colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun SetupRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

@Composable
private fun RenewCard(onRenew: () -> Unit) {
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

private fun kitLabel(profile: UserProfile): String = when {
    profile.equipment.isEmpty() -> "Bodyweight"
    else -> profile.equipment
        .sortedBy { it.ordinal }
        .joinToString(" + ") { it.name.lowercase().replaceFirstChar { char -> char.uppercase() } }
}

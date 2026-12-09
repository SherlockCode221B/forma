package app.forma.ui.workout

import androidx.activity.compose.BackHandler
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import app.forma.domain.model.Workout
import app.forma.ui.components.EditorialLabel
import app.forma.ui.components.EditorialRule
import app.forma.ui.components.FormaPrimaryButton
import app.forma.ui.components.FormaTextButton
import app.forma.ui.components.FormaWordmark
import app.forma.ui.components.MovementPlate
import app.forma.ui.components.toFigurePose
import app.forma.ui.label
import app.forma.ui.theme.Signal

@Composable
fun WorkoutScreen(
    workout: Workout,
    onExit: () -> Unit,
    onFinished: (loggedSets: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var index by rememberSaveable(workout.id) { mutableIntStateOf(0) }
    var loggedSets by rememberSaveable(workout.id) {
        mutableStateOf(IntArray(workout.exercises.size))
    }
    var guideIndex by rememberSaveable(workout.id) { mutableStateOf<Int?>(null) }
    val exercise = workout.exercises[index.coerceIn(workout.exercises.indices)]
    val logged = loggedSets.getOrElse(index) { 0 }
    val isLast = index == workout.exercises.lastIndex
    val haptics = LocalHapticFeedback.current

    fun logSet(setIndex: Int) {
        val updated = loggedSets.copyOf()
        updated[index] = if (updated[index] == setIndex + 1) setIndex else setIndex + 1
        loggedSets = updated
    }

    BackHandler(enabled = guideIndex == null, onBack = onExit)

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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
                text = workout.day.name.take(3),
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
            FormaTextButton(text = "Exit", onClick = onExit)
            EditorialLabel("${index + 1} / ${workout.exercises.size} movements")
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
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
                pose = exercise.movement.toFigurePose(),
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
                text = if (logged == exercise.sets) {
                    "All sets logged. Move on when you're ready."
                } else {
                    "Tap each set as you finish it."
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )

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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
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
            onClick = {
                if (isLast) {
                    onFinished(loggedSets.sum())
                } else {
                    index += 1
                }
            },
        )
        Spacer(Modifier.height(14.dp))
    }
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
    Box(
        modifier = modifier
            .height(46.dp)
            .clip(shape)
            .background(if (done) colors.primary else colors.surfaceVariant.copy(alpha = 0.5f))
            .border(
                width = 1.dp,
                color = if (done) colors.primary else colors.outline.copy(alpha = 0.6f),
                shape = shape,
            )
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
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

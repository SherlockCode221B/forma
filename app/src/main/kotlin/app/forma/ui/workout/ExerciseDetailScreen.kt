package app.forma.ui.workout

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.forma.domain.model.Exercise
import app.forma.ui.components.EditorialLabel
import app.forma.ui.components.EditorialRule
import app.forma.ui.components.FormaPrimaryButton
import app.forma.ui.components.FormaTextButton
import app.forma.ui.components.FormaWordmark
import app.forma.ui.components.MovementPlate
import app.forma.ui.components.figurePose
import app.forma.ui.components.formaContentWidth

@Composable
fun ExerciseDetailScreen(
    exercise: Exercise,
    index: Int,
    total: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val colors = MaterialTheme.colorScheme
    val notes = exercise.movement.formNotes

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
            FormaTextButton(text = "Close", onClick = onBack)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(18.dp))
            EditorialLabel(
                text = "Movement ${index + 1} of $total · ${exercise.movement.patternLabel}",
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = exercise.name,
                color = colors.onBackground,
                style = MaterialTheme.typography.displayMedium,
            )

            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(30.dp)) {
                DetailStat(value = exercise.sets.toString(), label = "SETS")
                DetailStat(value = exercise.reps, label = "REPS")
                DetailStat(value = exercise.movement.patternLabel, label = "PATTERN")
            }

            Spacer(Modifier.height(18.dp))
            MovementPlate(
                exerciseName = exercise.name,
                pose = exercise.figurePose(),
                index = index,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(264.dp),
            )

            Spacer(Modifier.height(20.dp))
            EditorialRule()
            Spacer(Modifier.height(16.dp))
            Text(
                text = "THE CUE",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = exercise.cue,
                color = colors.onBackground,
                style = MaterialTheme.typography.headlineMedium,
            )

            Spacer(Modifier.height(22.dp))
            EditorialRule()
            Spacer(Modifier.height(16.dp))
            Text(
                text = "FORM NOTES",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.height(10.dp))
            notes.forEachIndexed { noteIndex, note ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 7.dp),
                ) {
                    Text(
                        text = (noteIndex + 1).toString().padStart(2, '0'),
                        color = colors.primary,
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = note,
                        color = colors.onBackground,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
        }

        FormaPrimaryButton(
            text = "Back to session",
            onClick = onBack,
        )
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun DetailStat(
    value: String,
    label: String,
) {
    Column {
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

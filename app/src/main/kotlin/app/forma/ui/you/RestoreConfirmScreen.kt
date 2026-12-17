package app.forma.ui.you

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import app.forma.domain.export.RestoredBackup
import app.forma.ui.components.EditorialLabel
import app.forma.ui.components.EditorialRule
import app.forma.ui.components.FormaPrimaryButton
import app.forma.ui.components.FormaTextButton
import app.forma.ui.components.FormaWordmark
import app.forma.ui.components.formaContentWidth
import app.forma.ui.kitLabel
import app.forma.ui.title

/**
 * Shown after the document picker returns a readable backup. Replacing the
 * whole phone's data is worth one clear look at what is inside the file.
 */
@Composable
fun RestoreConfirmScreen(
    backup: RestoredBackup,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // One confirmation per screen instance; a fast double tap cannot restore twice.
    var confirmed by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = !confirmed, onBack = onCancel)
    val colors = MaterialTheme.colorScheme
    val trackedDays = backup.days.count { it.meals.isNotEmpty() || it.waterMl > 0 }
    val meals = backup.days.sumOf { it.meals.size }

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
            FormaTextButton(text = "Keep mine", enabled = !confirmed, onClick = onCancel)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(16.dp))
            EditorialLabel("Restore / backup found")
            Spacer(Modifier.height(10.dp))
            Text(
                text = buildAnnotatedString {
                    append("REPLACE\n")
                    withStyle(SpanStyle(color = colors.primary)) {
                        append("EVERYTHING?")
                    }
                },
                color = colors.onBackground,
                style = MaterialTheme.typography.displayMedium,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = backup.profile.name
                    .takeIf { it.isNotBlank() }
                    ?.let { "This Forma backup is for $it." }
                    ?: "This is a Forma backup with no name set.",
                color = colors.onBackground,
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Restoring replaces the profile, body stats, weight history, log, meals, and water on this phone. It cannot be undone.",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )

            Spacer(Modifier.height(22.dp))
            EditorialRule()
            Spacer(Modifier.height(16.dp))
            Text(
                text = "IN THE FILE",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.height(8.dp))
            RestoreRow("GOAL", backup.profile.goal.title)
            RestoreRow(
                "WEEK",
                "${backup.profile.daysPerWeek} days · ${backup.profile.minutesPerSession} min",
            )
            RestoreRow("KIT", backup.profile.equipment.kitLabel)
            RestoreRow(
                "SESSIONS",
                "${backup.sessions.size} kept",
            )
            RestoreRow(
                "FUEL LOG",
                "$trackedDays day${if (trackedDays == 1) "" else "s"} · " +
                    "$meals meal${if (meals == 1) "" else "s"}",
            )
            RestoreRow(
                "BODY",
                backup.body?.let { "${it.heightCm} cm · ${it.weightKg} kg · ${it.age} yrs" } ?: "Not set",
            )
            if (backup.weightHistory.isNotEmpty()) {
                RestoreRow(
                    "WEIGHTS",
                    "${backup.weightHistory.size} " +
                        "check-in${if (backup.weightHistory.size == 1) "" else "s"}",
                )
            }

            Spacer(Modifier.height(22.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.primary.copy(alpha = 0.08f))
                    .padding(16.dp),
            ) {
                Text(
                    text = "Export your current data first if you might want it back.",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Spacer(Modifier.height(24.dp))
        }

        FormaPrimaryButton(
            text = "Keep my data",
            enabled = !confirmed,
            onClick = onCancel,
        )
        Spacer(Modifier.height(6.dp))
        FormaTextButton(
            text = "Replace with this backup",
            enabled = !confirmed,
            onClick = {
                if (!confirmed) {
                    confirmed = true
                    onConfirm()
                }
            },
            color = colors.primary,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun RestoreRow(label: String, value: String) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = value,
            color = colors.onBackground,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

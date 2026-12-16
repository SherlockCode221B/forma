package app.forma.ui.you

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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.forma.domain.model.BodyStats
import app.forma.domain.model.NoiseTolerance
import app.forma.domain.model.SessionLog
import app.forma.domain.model.TrainingPlan
import app.forma.domain.model.UserProfile
import app.forma.ui.components.EditorialLabel
import app.forma.ui.components.EditorialRule
import app.forma.ui.components.FormaTextButton
import app.forma.ui.components.FormaWordmark
import app.forma.ui.components.formaContentWidth
import app.forma.ui.components.pressDown
import app.forma.ui.diary.HistorySection
import app.forma.ui.kitLabel
import app.forma.ui.title
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun YouScreen(
    profile: UserProfile,
    plan: TrainingPlan,
    sessions: List<SessionLog>,
    body: BodyStats?,
    streak: Int,
    onEditProfile: () -> Unit,
    onOpenBody: () -> Unit,
    onExport: () -> Unit,
    onRestore: () -> Unit,
    onErase: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val ordered = remember(sessions) { sessions.sortedByDescending { it.epochDay } }
    val daysKept = remember(ordered) { ordered.distinctBy { it.epochDay }.size }
    // Renewing a block moves the plan start; the log remembers when training really began.
    val trainingSinceEpochDay = remember(profile.createdAtEpochDay, ordered) {
        val created = profile.createdAtEpochDay.takeIf { it > 0L }
        val firstSession = ordered.lastOrNull()?.epochDay
        when {
            created != null && firstSession != null -> minOf(created, firstSession)
            created != null -> created
            firstSession != null -> firstSession
            else -> null
        }
    }
    val started = remember(trainingSinceEpochDay) {
        trainingSinceEpochDay?.let { epochDay ->
            LocalDate.ofEpochDay(epochDay)
                .format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH))
        } ?: "this block"
    }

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
                text = "YOU",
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
            EditorialLabel("Your corner")
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (profile.name.isBlank()) "THIS IS YOU." else profile.name.uppercase(),
                color = colors.onBackground,
                style = MaterialTheme.typography.displayMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Training since $started · everything on this phone",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )

            Spacer(Modifier.height(20.dp))
            EditorialRule()
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                YouStat(ordered.size.toString(), "SESSIONS", Modifier.weight(1f))
                YouStat(daysKept.toString(), "DAYS KEPT", Modifier.weight(1f))
                YouStat(streak.toString(), "STREAK", Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
            EditorialRule()

            Spacer(Modifier.height(22.dp))
            EditorialLabel("Your setup")
            Spacer(Modifier.height(4.dp))
            SetupRow("GOAL", profile.goal.title)
            SetupRow("EXPERIENCE", profile.experience.title)
            SetupRow("SCHEDULE", "${profile.daysPerWeek} days · ${profile.minutesPerSession} min")
            SetupRow("KIT", profile.equipment.kitLabel)
            SetupRow(
                "NOISE",
                if (profile.noise == NoiseTolerance.QUIET) "Quiet floor" else "Some noise fine",
            )
            SetupRow(
                "BODY",
                body?.let { "${it.heightCm} cm · ${it.weightKg} kg · ${it.age} yrs" } ?: "Not set",
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlineAction(
                    text = "Edit interview",
                    onClick = onEditProfile,
                    modifier = Modifier.weight(1f),
                )
                OutlineAction(
                    text = if (body == null) "Set body" else "Edit body",
                    onClick = onOpenBody,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(32.dp))
            HistorySection(plan = plan, sessions = sessions)

            Spacer(Modifier.height(32.dp))
            EditorialLabel("Backup & privacy")
            Spacer(Modifier.height(6.dp))
            EditorialRule()
            SettingsRow(
                title = "Export a backup",
                detail = "A readable JSON file with your profile, log, meals, and water.",
                onClick = onExport,
            )
            EditorialRule(color = colors.outline.copy(alpha = 0.24f))
            SettingsRow(
                title = "Restore a backup",
                detail = "Replace everything on this phone with a Forma file.",
                onClick = onRestore,
            )
            EditorialRule(color = colors.outline.copy(alpha = 0.24f))
            SettingsRow(
                title = "Erase my data",
                detail = "Delete the profile, training log, meals, and water for good.",
                onClick = onErase,
                destructive = true,
            )
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(colors.primary),
                )
                Spacer(Modifier.size(10.dp))
                Text(
                    text = "Forma has no internet permission and no account. " +
                        "Your profile, log, meals, and water never leave this phone. " +
                        "Backups leave only when you choose to export one.",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Spacer(Modifier.height(22.dp))
            Text(
                text = "FORMA · OFFLINE EDITION · 1.0",
                color = colors.onSurfaceVariant.copy(alpha = 0.7f),
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
private fun YouStat(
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
private fun SetupRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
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
            modifier = Modifier.padding(start = 16.dp),
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun OutlineAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .height(48.dp)
            .pressDown(interactionSource)
            .clip(CircleShape)
            .background(colors.surfaceVariant.copy(alpha = 0.45f))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = colors.onBackground,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun SettingsRow(
    title: String,
    detail: String,
    onClick: () -> Unit,
    destructive: Boolean = false,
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
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (destructive) colors.error else colors.onBackground,
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = detail,
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Spacer(Modifier.size(12.dp))
        Text(
            text = "→",
            color = if (destructive) colors.error else colors.primary,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}


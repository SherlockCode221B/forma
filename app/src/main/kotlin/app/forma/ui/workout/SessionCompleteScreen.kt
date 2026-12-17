package app.forma.ui.workout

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import app.forma.domain.model.SessionClock
import app.forma.domain.model.Workout
import app.forma.ui.components.EditorialLabel
import app.forma.ui.components.EditorialRule
import app.forma.ui.components.FormaPrimaryButton
import app.forma.ui.components.FormaWordmark
import app.forma.ui.components.formaContentWidth
import app.forma.ui.shortLabel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun SessionCompleteScreen(
    workout: Workout,
    loggedSets: Int,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    epochDay: Long = LocalDate.now().toEpochDay(),
    durationSec: Int = 0,
) {
    BackHandler(onBack = onDone)
    val colors = MaterialTheme.colorScheme
    val totalSets = workout.exercises.sumOf { it.sets }
    val keptMinutes = SessionClock.minutes(durationSec)
    val date = remember(epochDay) {
        LocalDate.ofEpochDay(epochDay)
            .format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))
            .uppercase(Locale.ENGLISH)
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
                text = date,
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(38.dp))
            EditorialLabel("Session logged")
            Spacer(Modifier.height(12.dp))
            Text(
                text = buildAnnotatedString {
                    append("WORK\n")
                    withStyle(SpanStyle(color = colors.primary)) {
                        append("LOGGED.")
                    }
                },
                color = colors.onBackground,
                style = MaterialTheme.typography.displayLarge,
            )

            Spacer(Modifier.height(22.dp))
            EditorialRule()
            Spacer(Modifier.height(20.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                DoneStat(
                    value = workout.exercises.size.toString(),
                    label = "MOVEMENTS",
                    modifier = Modifier.weight(1f),
                )
                DoneStat(
                    value = loggedSets.toString(),
                    label = "SETS OF $totalSets",
                    modifier = Modifier.weight(1f),
                )
                DoneStat(
                    value = if (keptMinutes > 0) {
                        keptMinutes.toString()
                    } else {
                        workout.estimatedMinutes.toString()
                    },
                    label = if (keptMinutes > 0) "MIN TAKEN" else "MINUTES",
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(20.dp))
            Text(
                text = "${workout.day.shortLabel} · ${workout.title}",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )

            Spacer(Modifier.height(30.dp))
            EditorialRule()
            Spacer(Modifier.height(18.dp))
            EditorialLabel("Cool down")
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Three slow minutes before you go.",
                color = colors.onBackground,
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.height(10.dp))
            CoolDownRow("World's greatest stretch", "30 sec / side")
            CoolDownRow("Cat-cow", "8 slow breaths")
            CoolDownRow("Deep squat hold", "45 seconds")

            Spacer(Modifier.height(30.dp))
            Text(
                text = "Nothing to post.\nEverything to keep.",
                color = colors.onBackground,
                style = MaterialTheme.typography.headlineMedium,
            )
            Spacer(Modifier.height(24.dp))
        }

        FormaPrimaryButton(
            text = "Back to the plan",
            onClick = onDone,
        )
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun CoolDownRow(name: String, detail: String) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(colors.primary),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = name,
            modifier = Modifier.weight(1f),
            color = colors.onBackground,
            style = MaterialTheme.typography.titleSmall,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = detail,
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun DoneStat(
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

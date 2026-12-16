package app.forma.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.forma.domain.model.TrainingPlan
import app.forma.ui.shortLabel
import java.time.DayOfWeek
import java.time.LocalDate

/** One week of the block: today, planned days, and the day already kept. */
@Composable
fun TrainingWeekStrip(
    today: LocalDate,
    monday: LocalDate,
    plan: TrainingPlan,
    completedDay: DayOfWeek?,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth(),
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
                            if (hasWorkout) colors.primary else Color.Transparent,
                        ),
                )
            }
        }
    }
}

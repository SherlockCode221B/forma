package app.forma.ui.fuel

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import app.forma.domain.model.DayLog
import app.forma.domain.model.MacroTargets
import app.forma.domain.model.MealEntry
import app.forma.domain.model.UserProfile
import app.forma.ui.components.EditorialLabel
import app.forma.ui.components.EditorialRule
import app.forma.ui.components.FormaTextButton
import app.forma.ui.components.FormaWordmark
import app.forma.ui.components.formaContentWidth
import app.forma.ui.components.holdRepeatClickable
import app.forma.ui.components.pressDown
import app.forma.ui.theme.LocalFormaMotionEnabled
import app.forma.ui.theme.Moss
import app.forma.ui.theme.Signal
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun FuelScreen(
    profile: UserProfile,
    body: app.forma.domain.model.BodyStats?,
    targets: MacroTargets?,
    todayLog: DayLog,
    sessionDone: Boolean,
    onAddMeal: () -> Unit,
    onRemoveMeal: (Long) -> Unit,
    onAddWater: (Int) -> Unit,
    onOpenBody: () -> Unit,
    modifier: Modifier = Modifier,
    onEditMeal: (MealEntry) -> Unit = {},
    today: LocalDate = LocalDate.now(),
) {
    val colors = MaterialTheme.colorScheme
    val calories = remember(todayLog.calories) {
        NumberFormat.getIntegerInstance(Locale.US).format(todayLog.calories)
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
                text = today.format(DateTimeFormatter.ofPattern("EEE dd MMM", Locale.ENGLISH))
                    .uppercase(Locale.ENGLISH),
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
            EditorialLabel("Fuel / today")
            Spacer(Modifier.height(8.dp))
            Text(
                text = buildAnnotatedString {
                    append("EAT FOR\n")
                    withStyle(SpanStyle(color = colors.primary)) {
                        append("THE WORK.")
                    }
                },
                color = colors.onBackground,
                style = MaterialTheme.typography.displayLarge,
            )

            Spacer(Modifier.height(22.dp))
            if (targets == null) {
                FuelSetupCard(onOpenBody = onOpenBody)
            } else {
                CalorieCard(
                    consumed = todayLog.calories,
                    target = targets.calories,
                    onClick = onOpenBody,
                )
                Spacer(Modifier.height(20.dp))
                MacroRow("PROTEIN", todayLog.proteinG, targets.proteinG)
                Spacer(Modifier.height(12.dp))
                MacroRow("CARBS", todayLog.carbsG, targets.carbsG)
                Spacer(Modifier.height(12.dp))
                MacroRow("FAT", todayLog.fatG, targets.fatG)
            }

            Spacer(Modifier.height(24.dp))
            WaterCard(
                waterMl = todayLog.waterMl,
                onAddWater = onAddWater,
            )

            Spacer(Modifier.height(26.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EditorialLabel("Today's meals")
                FormaTextButton(
                    text = "Add meal",
                    onClick = onAddMeal,
                    color = colors.primary,
                )
            }
            Spacer(Modifier.height(4.dp))
            if (todayLog.meals.isEmpty()) {
                EmptyMeals(onAddMeal = onAddMeal)
            } else {
                Text(
                    text = "Tap a meal to adjust it.",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(Modifier.height(6.dp))
                EditorialRule()
                todayLog.meals.forEach { meal ->
                    MealRow(
                        meal = meal,
                        onEdit = { onEditMeal(meal) },
                        onRemove = { onRemoveMeal(meal.id) },
                    )
                    EditorialRule(color = colors.outline.copy(alpha = 0.24f))
                }
            }

            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.surfaceVariant.copy(alpha = 0.45f))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (sessionDone) colors.primary else colors.outline),
                )
                Spacer(Modifier.size(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (sessionDone) "Session kept today" else "No session yet today",
                        color = colors.onBackground,
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = if (sessionDone) {
                            "Food and water are recorded separately from training."
                        } else {
                            "Open Plan when you are ready to train."
                        },
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            EditorialLabel("Targets")
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (targets == null) {
                        "No targets yet"
                    } else {
                        "${NumberFormat.getIntegerInstance(Locale.US).format(targets.calories)} kcal · " +
                            "${targets.proteinG}P / ${targets.carbsG}C / ${targets.fatG}F"
                    },
                    modifier = Modifier.weight(1f),
                    color = colors.onBackground,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.size(12.dp))
                FormaTextButton(
                    text = if (body == null) "Set up" else "Adjust",
                    onClick = onOpenBody,
                    color = colors.primary,
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "A gentle estimate from your body stats, not a prescription.",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
private fun CalorieCard(
    consumed: Int,
    target: Int,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val remaining = target - consumed
    val progress = if (target <= 0) 0f else (consumed.toFloat() / target).coerceIn(0f, 1f)
    val format = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .pressDown(interactionSource, pressedScale = 0.985f)
            .clip(RoundedCornerShape(24.dp))
            .background(colors.onBackground)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column {
                Text(
                    text = "EATEN",
                    color = colors.background.copy(alpha = 0.6f),
                    style = MaterialTheme.typography.labelSmall,
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = format.format(consumed),
                        color = colors.background,
                        style = MaterialTheme.typography.displaySmall,
                    )
                    Text(
                        text = " / ${format.format(target)} KCAL",
                        modifier = Modifier.padding(start = 6.dp, bottom = 6.dp),
                        color = colors.background.copy(alpha = 0.6f),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
            Text(
                text = if (remaining >= 0) {
                    "${format.format(remaining)}\nLEFT"
                } else {
                    "${format.format(-remaining)}\nOVER"
                },
                color = Signal,
                style = MaterialTheme.typography.labelMedium,
            )
        }
        Spacer(Modifier.height(16.dp))
        Meter(
            progress = progress,
            track = colors.background.copy(alpha = 0.16f),
            fill = Signal,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Tap to adjust your body stats and targets",
            color = colors.background.copy(alpha = 0.52f),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun FuelSetupCard(onOpenBody: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .pressDown(interactionSource, pressedScale = 0.985f)
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surfaceVariant.copy(alpha = 0.55f))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onOpenBody,
            )
            .padding(20.dp),
    ) {
        Text(
            text = "FIND YOUR TARGETS",
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Four numbers, then a daily calorie and macro estimate.",
            color = colors.onBackground,
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "SET UP →",
            color = colors.primary,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun MacroRow(
    label: String,
    consumed: Int,
    target: Int,
) {
    val colors = MaterialTheme.colorScheme
    val progress = if (target <= 0) 0f else (consumed.toFloat() / target).coerceIn(0f, 1f)
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = label,
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
            Text(
                text = "$consumed / $target G",
                color = colors.onBackground,
                style = MaterialTheme.typography.labelMedium,
            )
        }
        Spacer(Modifier.height(6.dp))
        Meter(progress = progress, track = colors.outline.copy(alpha = 0.2f), fill = colors.primary)
    }
}

@Composable
private fun WaterCard(
    waterMl: Int,
    onAddWater: (Int) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val progress = (waterMl.toFloat() / DayLog.WaterGoalMl).coerceIn(0f, 1f)
    val glasses = waterMl / DayLog.WaterStepMl
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surfaceVariant.copy(alpha = 0.45f))
            .padding(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                EditorialLabel("Water", accent = Moss)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = waterMl.toString(),
                        color = colors.onBackground,
                        style = MaterialTheme.typography.headlineLarge,
                    )
                    Text(
                        text = " ML",
                        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
                Text(
                    text = if (waterMl >= DayLog.WaterGoalMl) {
                        "Daily goal reached · $glasses glasses"
                    } else {
                        "$glasses of ${DayLog.WaterGoalMl / DayLog.WaterStepMl} glasses"
                    },
                    color = if (waterMl >= DayLog.WaterGoalMl) colors.primary else colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                WaterButton(
                    symbol = "−",
                    description = "Remove ${DayLog.WaterStepMl} millilitres of water",
                    enabled = waterMl > 0,
                    onClick = { onAddWater(-DayLog.WaterStepMl) },
                )
                WaterButton(
                    symbol = "+",
                    description = "Add ${DayLog.WaterStepMl} millilitres of water",
                    enabled = waterMl < DayLog.MaxWaterMl,
                    onClick = { onAddWater(DayLog.WaterStepMl) },
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Meter(progress = progress, track = colors.outline.copy(alpha = 0.2f), fill = Moss)
    }
}

@Composable
private fun WaterButton(
    symbol: String,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(48.dp)
            .holdRepeatClickable(
                enabled = enabled,
                interactionSource = interactionSource,
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .clip(CircleShape)
            .border(
                width = 1.dp,
                color = colors.outline.copy(alpha = if (enabled) 0.55f else 0.2f),
                shape = CircleShape,
            )
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = symbol,
            color = if (enabled) colors.onBackground else colors.onSurfaceVariant.copy(alpha = 0.4f),
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@Composable
private fun EmptyMeals(onAddMeal: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .pressDown(interactionSource, pressedScale = 0.985f)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surfaceVariant.copy(alpha = 0.35f))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onAddMeal,
            )
            .padding(16.dp),
    ) {
        Text(
            text = "Nothing logged yet.",
            color = colors.onBackground,
            style = MaterialTheme.typography.titleSmall,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = "Add a meal to see calories and macros build up.",
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun MealRow(
    meal: MealEntry,
    onEdit: () -> Unit,
    onRemove: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val editInteraction = remember { MutableInteractionSource() }
    val removeInteraction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .pressDown(editInteraction, pressedScale = 0.985f)
                .clip(RoundedCornerShape(10.dp))
                .clickable(
                    interactionSource = editInteraction,
                    indication = null,
                    role = Role.Button,
                    onClick = onEdit,
                )
                .semantics { contentDescription = "Edit ${meal.name}" }
                .padding(vertical = 8.dp),
        ) {
            Text(
                text = meal.name,
                color = colors.onBackground,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${meal.calories} kcal · ${meal.proteinG}P / ${meal.carbsG}C / ${meal.fatG}F",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .pressDown(removeInteraction, pressedScale = 0.92f)
                .clip(CircleShape)
                .clickable(
                    interactionSource = removeInteraction,
                    indication = null,
                    role = Role.Button,
                    onClick = onRemove,
                )
                .semantics { contentDescription = "Remove ${meal.name}" },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "×",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.titleLarge,
            )
        }
    }
}

@Composable
private fun Meter(
    progress: Float,
    track: Color,
    fill: Color,
) {
    val motion = LocalFormaMotionEnabled.current
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = if (motion) {
            spring(dampingRatio = 1f, stiffness = 220f)
        } else {
            snap()
        },
        label = "meter",
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(track),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animated)
                .height(6.dp)
                .clip(CircleShape)
                .background(fill),
        )
    }
}

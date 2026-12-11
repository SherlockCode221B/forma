package app.forma.ui.fuel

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
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import app.forma.domain.model.BiologicalSex
import app.forma.domain.model.BodyStats
import app.forma.domain.model.UserProfile
import app.forma.domain.nutrition.NutritionCalculator
import app.forma.ui.components.EditorialLabel
import app.forma.ui.components.EditorialRule
import app.forma.ui.components.FormaPrimaryButton
import app.forma.ui.components.FormaTextButton
import app.forma.ui.components.FormaWordmark
import app.forma.ui.components.formaContentWidth
import java.text.NumberFormat
import java.util.Locale

@Composable
fun FuelScreen(
    profile: UserProfile,
    saved: BodyStats?,
    onSave: (BodyStats) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current

    var height by rememberSaveable {
        mutableIntStateOf((saved?.heightCm ?: 175).coerceIn(BodyStats.HeightCm))
    }
    var weight by rememberSaveable {
        mutableIntStateOf((saved?.weightKg ?: 75).coerceIn(BodyStats.WeightKg))
    }
    var age by rememberSaveable {
        mutableIntStateOf((saved?.age ?: 30).coerceIn(BodyStats.Age))
    }
    var sexName by rememberSaveable { mutableStateOf(saved?.sex?.name) }
    val sex = sexName?.let { value ->
        runCatching { BiologicalSex.valueOf(value) }.getOrNull()
    }
    val targets = sex?.let {
        NutritionCalculator.targets(profile, BodyStats(height, weight, age, it))
    }
    val calorieText = remember(targets) {
        targets?.let { NumberFormat.getIntegerInstance(Locale.US).format(it.calories) }
    }

    fun pick(next: BiologicalSex) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        sexName = next.name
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
            FormaTextButton(text = "Close", onClick = onClose)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(16.dp))
            EditorialLabel("Fuel / daily targets")
            Spacer(Modifier.height(10.dp))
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
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = calorieText ?: "—",
                    color = colors.onBackground,
                    style = MaterialTheme.typography.displayMedium,
                )
                Text(
                    text = "KCAL / DAY",
                    modifier = Modifier.padding(start = 10.dp, bottom = 8.dp),
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "A gentle estimate, not a prescription. Adjust by feel.",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )

            Spacer(Modifier.height(18.dp))
            EditorialRule()
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                MacroStat(
                    value = targets?.proteinG,
                    label = "PROTEIN",
                    modifier = Modifier.weight(1f),
                )
                MacroStat(
                    value = targets?.carbsG,
                    label = "CARBS",
                    modifier = Modifier.weight(1f),
                )
                MacroStat(
                    value = targets?.fatG,
                    label = "FAT",
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(26.dp))
            EditorialLabel("Your body")
            Spacer(Modifier.height(6.dp))
            Stepper(
                label = "HEIGHT",
                value = height,
                unit = "CM",
                range = BodyStats.HeightCm,
                decrementDescription = "Decrease height",
                incrementDescription = "Increase height",
                onChange = { height = it },
            )
            EditorialRule(color = colors.outline.copy(alpha = 0.24f))
            Stepper(
                label = "WEIGHT",
                value = weight,
                unit = "KG",
                range = BodyStats.WeightKg,
                decrementDescription = "Decrease weight",
                incrementDescription = "Increase weight",
                onChange = { weight = it },
            )
            EditorialRule(color = colors.outline.copy(alpha = 0.24f))
            Stepper(
                label = "AGE",
                value = age,
                unit = "YRS",
                range = BodyStats.Age,
                decrementDescription = "Decrease age",
                incrementDescription = "Increase age",
                onChange = { age = it },
            )

            Spacer(Modifier.height(22.dp))
            Text(
                text = "SEX AT BIRTH",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SexChip(
                    text = "Female",
                    selected = sex == BiologicalSex.FEMALE,
                    onClick = { pick(BiologicalSex.FEMALE) },
                    modifier = Modifier.weight(1f),
                )
                SexChip(
                    text = "Male",
                    selected = sex == BiologicalSex.MALE,
                    onClick = { pick(BiologicalSex.MALE) },
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (sex == null) {
                    "Used only for the maths, never shared."
                } else {
                    "Stored on this device. Nothing leaves your phone."
                },
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(28.dp))
        }

        FormaPrimaryButton(
            text = "Save targets",
            enabled = sex != null,
            onClick = {
                if (sex != null) {
                    onSave(
                        BodyStats(
                            heightCm = height,
                            weightKg = weight,
                            age = age,
                            sex = sex,
                        ),
                    )
                }
            },
        )
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun MacroStat(
    value: Int?,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value?.toString() ?: "—",
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineLarge,
            )
            Text(
                text = "G",
                modifier = Modifier.padding(start = 2.dp, bottom = 4.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun Stepper(
    label: String,
    value: Int,
    unit: String,
    range: IntRange,
    decrementDescription: String,
    incrementDescription: String,
    onChange: (Int) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
        StepButton(
            symbol = "−",
            description = decrementDescription,
            enabled = value > range.first,
            onClick = { onChange((value - 1).coerceIn(range)) },
        )
        Row(
            modifier = Modifier.width(96.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = value.toString(),
                color = colors.onBackground,
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = unit,
                modifier = Modifier.padding(start = 4.dp, bottom = 2.dp),
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
        }
        StepButton(
            symbol = "+",
            description = incrementDescription,
            enabled = value < range.last,
            onClick = { onChange((value + 1).coerceIn(range)) },
        )
    }
}

@Composable
private fun StepButton(
    symbol: String,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .size(48.dp)
            .clickable(enabled = enabled) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .border(
                    width = 1.dp,
                    color = colors.outline.copy(alpha = if (enabled) 0.55f else 0.2f),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = symbol,
                color = if (enabled) colors.onBackground else colors.onSurfaceVariant.copy(alpha = 0.4f),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun SexChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(shape)
            .background(if (selected) colors.primary else colors.surfaceVariant.copy(alpha = 0.5f))
            .border(
                width = 1.dp,
                color = if (selected) colors.primary else colors.outline.copy(alpha = 0.55f),
                shape = shape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text.uppercase(Locale.ENGLISH),
            color = if (selected) colors.onPrimary else colors.onBackground,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

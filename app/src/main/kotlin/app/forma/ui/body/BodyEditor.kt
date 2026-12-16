package app.forma.ui.body

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.forma.domain.model.BiologicalSex
import app.forma.domain.model.BodyStats
import app.forma.ui.components.EditorialRule
import app.forma.ui.components.holdRepeatClickable
import app.forma.ui.components.pressDown
import java.util.Locale

/**
 * The four numbers the calorie estimate needs, in one place so the interview
 * and the body editor can never drift apart.
 */
@Composable
fun BodyEditor(
    sex: BiologicalSex?,
    age: Int,
    heightCm: Int,
    weightKg: Int,
    onSex: (BiologicalSex) -> Unit,
    onAge: (Int) -> Unit,
    onHeight: (Int) -> Unit,
    onWeight: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showHint: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxWidth()) {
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
                onClick = { onSex(BiologicalSex.FEMALE) },
                modifier = Modifier.weight(1f),
            )
            SexChip(
                text = "Male",
                selected = sex == BiologicalSex.MALE,
                onClick = { onSex(BiologicalSex.MALE) },
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(18.dp))
        BodyStepper(
            label = "HEIGHT",
            value = heightCm,
            unit = "CM",
            range = BodyStats.HeightCm,
            decrementDescription = "Decrease height",
            incrementDescription = "Increase height",
            onChange = onHeight,
        )
        EditorialRule(color = colors.outline.copy(alpha = 0.24f))
        BodyStepper(
            label = "WEIGHT",
            value = weightKg,
            unit = "KG",
            range = BodyStats.WeightKg,
            decrementDescription = "Decrease weight",
            incrementDescription = "Increase weight",
            onChange = onWeight,
        )
        EditorialRule(color = colors.outline.copy(alpha = 0.24f))
        BodyStepper(
            label = "AGE",
            value = age,
            unit = "YRS",
            range = BodyStats.Age,
            decrementDescription = "Decrease age",
            incrementDescription = "Increase age",
            onChange = onAge,
        )
        if (showHint) {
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
        }
    }
}

@Composable
private fun BodyStepper(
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
            modifier = Modifier.width(110.dp),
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
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .height(52.dp)
            .pressDown(interactionSource)
            .clip(CircleShape)
            .background(if (selected) colors.primary else colors.surfaceVariant.copy(alpha = 0.5f))
            .border(
                width = 1.dp,
                color = if (selected) colors.primary else colors.outline.copy(alpha = 0.55f),
                shape = CircleShape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .semantics {
                role = Role.RadioButton
                this.selected = selected
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text.uppercase(Locale.ENGLISH),
            color = if (selected) colors.onPrimary else colors.onBackground,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

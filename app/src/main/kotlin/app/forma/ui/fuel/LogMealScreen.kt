package app.forma.ui.fuel

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.forma.domain.model.DayLog
import app.forma.domain.model.MealEntry
import app.forma.ui.components.EditorialLabel
import app.forma.ui.components.EditorialRule
import app.forma.ui.components.FormaConfirmDialog
import app.forma.ui.components.FormaPrimaryButton
import app.forma.ui.components.FormaTextButton
import app.forma.ui.components.FormaWordmark
import app.forma.ui.components.formaContentWidth
import app.forma.ui.components.pressDown
import kotlin.random.Random

private val MealKinds = listOf("Breakfast", "Lunch", "Dinner", "Snack")

@Composable
fun LogMealScreen(
    onSave: (MealEntry) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current

    var kind by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    var kcalText by rememberSaveable { mutableStateOf("") }
    var proteinText by rememberSaveable { mutableStateOf("") }
    var carbsText by rememberSaveable { mutableStateOf("") }
    var fatText by rememberSaveable { mutableStateOf("") }
    var saved by rememberSaveable { mutableStateOf(false) }
    var discardOpen by rememberSaveable { mutableStateOf(false) }

    val kcal = kcalText.toIntOrNull()?.coerceIn(0, DayLog.MaxMealCalories) ?: 0
    val canSave = kcal > 0 && !saved
    val dirty = !saved && (
        name.isNotBlank() || kcalText.isNotBlank() || proteinText.isNotBlank() ||
            carbsText.isNotBlank() || fatText.isNotBlank()
        )

    fun requestClose() {
        if (dirty) discardOpen = true else onClose()
    }

    BackHandler(onBack = ::requestClose)

    fun bump(amount: Int) {
        val next = (kcal + amount).coerceIn(0, DayLog.MaxMealCalories)
        kcalText = next.toString()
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
            FormaTextButton(text = "Close", onClick = ::requestClose)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(16.dp))
            EditorialLabel("Fuel / add meal")
            Spacer(Modifier.height(10.dp))
            Text(
                text = "WHAT DID\nYOU EAT?",
                color = colors.onBackground,
                style = MaterialTheme.typography.displayLarge,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "A quick estimate is enough. You can delete it later.",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )

            Spacer(Modifier.height(24.dp))
            Text(
                text = "MEAL",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KindChip("Breakfast", kind == 0, Modifier.weight(1f)) { kind = 0 }
                    KindChip("Lunch", kind == 1, Modifier.weight(1f)) { kind = 1 }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KindChip("Dinner", kind == 2, Modifier.weight(1f)) { kind = 2 }
                    KindChip("Snack", kind == 3, Modifier.weight(1f)) { kind = 3 }
                }
            }

            Spacer(Modifier.height(22.dp))
            Text(
                text = "NAME (OPTIONAL)",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.height(6.dp))
            BasicTextField(
                value = name,
                onValueChange = { name = it.take(DayLog.MaxNameLength) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(color = colors.onBackground),
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) },
                ),
            )
            Spacer(Modifier.height(6.dp))
            EditorialRule()
            Spacer(Modifier.height(4.dp))
            Text(
                text = "e.g. ${MealKinds[kind].lowercase()} bowl",
                color = colors.onSurfaceVariant.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodySmall,
            )

            Spacer(Modifier.height(24.dp))
            Text(
                text = "CALORIES",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.height(4.dp))
            BasicTextField(
                value = kcalText,
                onValueChange = { value ->
                    kcalText = value.filter(Char::isDigit).take(5)
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = MaterialTheme.typography.displayLarge.copy(
                    color = colors.onBackground,
                    fontWeight = FontWeight.Bold,
                ),
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                decorationBox = { inner ->
                    Box {
                        if (kcalText.isEmpty()) {
                            Text(
                                text = "0",
                                color = colors.onSurfaceVariant.copy(alpha = 0.45f),
                                style = MaterialTheme.typography.displayLarge,
                            )
                        }
                        inner()
                    }
                },
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(100, 250, 500).forEach { amount ->
                    QuickChip(
                        text = "+$amount",
                        onClick = { bump(amount) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(Modifier.height(26.dp))
            Text(
                text = "MACROS (OPTIONAL, GRAMS)",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MacroField(
                    label = "PROTEIN",
                    value = proteinText,
                    onValueChange = { proteinText = it },
                    modifier = Modifier.weight(1f),
                )
                MacroField(
                    label = "CARBS",
                    value = carbsText,
                    onValueChange = { carbsText = it },
                    modifier = Modifier.weight(1f),
                )
                MacroField(
                    label = "FAT",
                    value = fatText,
                    onValueChange = { fatText = it },
                    imeAction = ImeAction.Done,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(22.dp))
            Text(
                text = "Meals and water stay on this phone with the rest of your log.",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(26.dp))
        }

        FormaPrimaryButton(
            text = "Add to today",
            enabled = canSave,
            onClick = {
                if (!saved && kcal > 0) {
                    saved = true
                    val finalName = name.trim().take(DayLog.MaxNameLength)
                        .ifBlank { MealKinds[kind] }
                    onSave(
                        MealEntry(
                            id = newMealId(),
                            name = finalName,
                            calories = kcal,
                            proteinG = proteinText.toIntOrNull()
                                ?.coerceIn(0, DayLog.MaxMacroGrams) ?: 0,
                            carbsG = carbsText.toIntOrNull()
                                ?.coerceIn(0, DayLog.MaxMacroGrams) ?: 0,
                            fatG = fatText.toIntOrNull()
                                ?.coerceIn(0, DayLog.MaxMacroGrams) ?: 0,
                        ),
                    )
                }
            },
        )
        Spacer(Modifier.height(14.dp))
    }

    if (discardOpen) {
        FormaConfirmDialog(
            label = "Unsaved meal",
            title = "Discard this meal?",
            body = "The calories and macros you typed will be lost.",
            confirmLabel = "Discard",
            dismissLabel = "Keep editing",
            onConfirm = {
                discardOpen = false
                onClose()
            },
            onDismiss = { discardOpen = false },
            destructive = true,
        )
    }
}

@Composable
private fun KindChip(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .height(48.dp)
            .pressDown(interactionSource)
            .clip(CircleShape)
            .background(if (selected) colors.onBackground else colors.background)
            .border(
                width = 1.dp,
                color = if (selected) colors.onBackground else colors.outline.copy(alpha = 0.5f),
                shape = CircleShape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.RadioButton,
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .semantics { this.selected = selected },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text.uppercase(),
            color = if (selected) colors.primary else colors.onBackground,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun QuickChip(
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
            .border(1.dp, colors.outline.copy(alpha = 0.45f), CircleShape)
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
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun MacroField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Next,
) {
    val colors = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current
    Column(modifier = modifier) {
        Text(
            text = label,
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
        Spacer(Modifier.height(4.dp))
        BasicTextField(
            value = value,
            onValueChange = { text ->
                onValueChange(text.filter(Char::isDigit).take(3))
            },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(colors.surfaceVariant.copy(alpha = 0.45f))
                .padding(horizontal = 12.dp, vertical = 12.dp),
            singleLine = true,
            textStyle = MaterialTheme.typography.titleMedium.copy(
                color = colors.onBackground,
                textAlign = TextAlign.Center,
            ),
            cursorBrush = SolidColor(colors.primary),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = imeAction,
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) },
                onDone = { focusManager.clearFocus() },
            ),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.Center) {
                    if (value.isEmpty()) {
                        Text(
                            text = "0",
                            color = colors.onSurfaceVariant.copy(alpha = 0.5f),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    inner()
                }
            },
        )
    }
}

private fun newMealId(): Long =
    System.currentTimeMillis() * 1_000L + Random.nextInt(1_000)

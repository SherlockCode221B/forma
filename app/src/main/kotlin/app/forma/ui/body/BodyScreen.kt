package app.forma.ui.body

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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import app.forma.domain.model.BiologicalSex
import app.forma.domain.model.BodyStats
import app.forma.domain.model.MacroTargets
import app.forma.domain.model.UserProfile
import app.forma.domain.nutrition.NutritionCalculator
import app.forma.ui.components.EditorialLabel
import app.forma.ui.components.EditorialRule
import app.forma.ui.components.FormaConfirmDialog
import app.forma.ui.components.FormaPrimaryButton
import app.forma.ui.components.FormaTextButton
import app.forma.ui.components.FormaWordmark
import app.forma.ui.components.formaContentWidth
import java.text.NumberFormat
import java.util.Locale

@Composable
fun BodyScreen(
    profile: UserProfile,
    saved: BodyStats?,
    onSave: (BodyStats) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val initialHeight = (saved?.heightCm ?: 175).coerceIn(BodyStats.HeightCm)
    val initialWeight = (saved?.weightKg ?: 75).coerceIn(BodyStats.WeightKg)
    val initialAge = (saved?.age ?: 30).coerceIn(BodyStats.Age)
    val initialSexName = saved?.sex?.name

    var height by rememberSaveable { mutableIntStateOf(initialHeight) }
    var weight by rememberSaveable { mutableIntStateOf(initialWeight) }
    var age by rememberSaveable { mutableIntStateOf(initialAge) }
    var sexName by rememberSaveable { mutableStateOf(initialSexName) }
    var savedOnce by rememberSaveable { mutableStateOf(false) }
    var discardOpen by rememberSaveable { mutableStateOf(false) }
    val dirty = !savedOnce && (
        height != initialHeight || weight != initialWeight || age != initialAge ||
            sexName != initialSexName
        )

    fun requestClose() {
        if (dirty) discardOpen = true else onClose()
    }

    BackHandler(onBack = ::requestClose)
    val sex = sexName?.let { value ->
        runCatching { BiologicalSex.valueOf(value) }.getOrNull()
    }
    val targets: MacroTargets? = sex?.let {
        NutritionCalculator.targets(profile, BodyStats(height, weight, age, it))
    }
    val calorieText = remember(targets) {
        targets?.let { NumberFormat.getIntegerInstance(Locale.US).format(it.calories) }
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
            EditorialLabel("Body / fuel maths")
            Spacer(Modifier.height(10.dp))
            Text(
                text = buildAnnotatedString {
                    append("YOUR\n")
                    withStyle(SpanStyle(color = colors.primary)) {
                        append("NUMBERS.")
                    }
                },
                color = colors.onBackground,
                style = MaterialTheme.typography.displayLarge,
            )
            Spacer(Modifier.height(18.dp))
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
            Spacer(Modifier.height(16.dp))
            EditorialRule()
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                MacroStat(targets?.proteinG, "PROTEIN", Modifier.weight(1f))
                MacroStat(targets?.carbsG, "CARBS", Modifier.weight(1f))
                MacroStat(targets?.fatG, "FAT", Modifier.weight(1f))
            }
            Spacer(Modifier.height(22.dp))
            BodyEditor(
                sex = sex,
                age = age,
                heightCm = height,
                weightKg = weight,
                onSex = { sexName = it.name },
                onAge = { age = it },
                onHeight = { height = it },
                onWeight = { weight = it },
            )
            Spacer(Modifier.height(24.dp))
        }

        FormaPrimaryButton(
            text = "Save targets",
            enabled = sex != null && !savedOnce,
            onClick = {
                val chosen = sex
                if (chosen != null && !savedOnce) {
                    savedOnce = true
                    onSave(BodyStats(heightCm = height, weightKg = weight, age = age, sex = chosen))
                }
            },
        )
        Spacer(Modifier.height(14.dp))
    }

    if (discardOpen) {
        FormaConfirmDialog(
            label = "Unsaved body stats",
            title = "Discard your changes?",
            body = "Your saved body stats and fuel targets stay as they were.",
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

package app.forma.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.forma.domain.model.BiologicalSex
import app.forma.domain.model.BodyStats
import app.forma.domain.model.Equipment
import app.forma.domain.model.Experience
import app.forma.domain.model.Goal
import app.forma.domain.model.NoiseTolerance
import app.forma.domain.model.UserProfile
import app.forma.ui.body.BodyEditor
import app.forma.ui.components.EditorialLabel
import app.forma.ui.components.EditorialRule
import app.forma.ui.components.FormaConfirmDialog
import app.forma.ui.components.FormaPrimaryButton
import app.forma.ui.components.FormaTextButton
import app.forma.ui.components.FormaWordmark
import app.forma.ui.components.formaContentWidth
import app.forma.ui.components.pressDown
import app.forma.ui.subtitle
import app.forma.ui.theme.LocalFormaMotionEnabled
import app.forma.ui.title
import java.time.LocalDate

private const val LastStep = 7

@Composable
fun OnboardingScreen(
    onComplete: (UserProfile, BodyStats) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initial: UserProfile? = null,
    initialBody: BodyStats? = null,
) {
    val initialHeight = (initialBody?.heightCm ?: 175).coerceIn(BodyStats.HeightCm)
    val initialWeight = (initialBody?.weightKg ?: 75).coerceIn(BodyStats.WeightKg)
    val initialAge = (initialBody?.age ?: 30).coerceIn(BodyStats.Age)
    val initialSexName = initialBody?.sex?.name

    var step by rememberSaveable { mutableIntStateOf(0) }
    var direction by remember { mutableIntStateOf(1) }
    var goalName by rememberSaveable { mutableStateOf(initial?.goal?.name) }
    var experienceName by rememberSaveable { mutableStateOf(initial?.experience?.name) }
    var days by rememberSaveable { mutableStateOf(initial?.daysPerWeek) }
    var minutes by rememberSaveable { mutableStateOf(initial?.minutesPerSession) }
    var kitCsv by rememberSaveable {
        mutableStateOf(initial?.equipment?.joinToString(",") { it.name }.orEmpty())
    }
    var noiseName by rememberSaveable { mutableStateOf(initial?.noise?.name) }
    var sexName by rememberSaveable { mutableStateOf(initialSexName) }
    var height by rememberSaveable { mutableIntStateOf(initialHeight) }
    var weight by rememberSaveable { mutableIntStateOf(initialWeight) }
    var age by rememberSaveable { mutableIntStateOf(initialAge) }
    var name by rememberSaveable { mutableStateOf(initial?.name.orEmpty()) }
    var submitting by rememberSaveable { mutableStateOf(false) }
    var advancing by remember { mutableStateOf(false) }
    var discardOpen by rememberSaveable { mutableStateOf(false) }
    // Cleared once the new step has composed, so a double tap cannot skip a question.
    LaunchedEffect(step) { advancing = false }

    val goal = goalName?.let { runCatching { Goal.valueOf(it) }.getOrNull() }
    val experience = experienceName?.let { runCatching { Experience.valueOf(it) }.getOrNull() }
    val kit = remember(kitCsv) {
        kitCsv.split(',')
            .mapNotNull { value -> runCatching { Equipment.valueOf(value.trim()) }.getOrNull() }
            .toSet()
    }
    val noise = noiseName?.let { runCatching { NoiseTolerance.valueOf(it) }.getOrNull() }
    val sex = sexName?.let { runCatching { BiologicalSex.valueOf(it) }.getOrNull() }
    val dirty = initial != null && (
        goal != initial.goal ||
            experience != initial.experience ||
            days != initial.daysPerWeek ||
            minutes != initial.minutesPerSession ||
            kit != initial.equipment ||
            noise != initial.noise ||
            sexName != initialSexName ||
            height != initialHeight ||
            weight != initialWeight ||
            age != initialAge ||
            name.trim() != initial.name
        )

    val canContinue = when (step) {
        0 -> goal != null
        1 -> experience != null
        2 -> days != null
        3 -> minutes != null
        4 -> true
        5 -> noise != null
        6 -> sex != null
        else -> true
    }

    fun goBack() {
        if (step == 0) {
            if (dirty && !submitting) discardOpen = true else onBack()
        } else {
            direction = -1
            step -= 1
        }
    }

    fun toggleKit(equipment: Equipment) {
        val next = if (equipment in kit) kit - equipment else kit + equipment
        kitCsv = next.joinToString(",") { it.name }
    }

    BackHandler(onBack = ::goBack)

    val motion = LocalFormaMotionEnabled.current
    val progress by animateFloatAsState(
        targetValue = (step + 1f) / (LastStep + 1f),
        animationSpec = if (motion) tween(durationMillis = 420) else snap(),
        label = "progress",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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
                text = "${(step + 1).toString().padStart(2, '0')} / 08",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
        }
        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(3.dp)
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FormaTextButton(text = "Back", onClick = ::goBack)
            EditorialLabel("Personalise")
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    if (!motion) {
                        fadeIn(snap()) togetherWith fadeOut(snap())
                    } else if (direction > 0) {
                        (slideInHorizontally { it / 4 } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it / 4 } + fadeOut())
                    } else {
                        (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                            (slideOutHorizontally { it / 4 } + fadeOut())
                    }
                },
                label = "onboardingStep",
            ) { current ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(top = 12.dp, bottom = 16.dp),
                ) {
                    when (current) {
                        0 -> ChoiceStep(
                            index = "01",
                            question = "What are you here to build?",
                            helper = "Pick the outcome that matters most right now.",
                            options = Goal.entries.map { it.title to it.subtitle },
                            selectedIndex = goal?.ordinal,
                            onSelect = { goalName = Goal.entries[it].name },
                        )

                        1 -> ChoiceStep(
                            index = "02",
                            question = "How much training have you done?",
                            helper = "We'll meet you where you are — no proving required.",
                            options = Experience.entries.map { it.title to it.subtitle },
                            selectedIndex = experience?.ordinal,
                            onSelect = { experienceName = Experience.entries[it].name },
                        )

                        2 -> {
                            QuestionHeader(
                                index = "03",
                                question = "How many days can you give?",
                                helper = "Consistency beats intensity. Be honest with yourself.",
                            )
                            Spacer(Modifier.height(22.dp))
                            DayPicker(
                                selected = days,
                                onSelect = { days = it },
                            )
                            Spacer(Modifier.height(18.dp))
                            Text(
                                text = if (days == null) {
                                    "Two days is enough to begin."
                                } else {
                                    "$days days a week. We'll build the week around them."
                                },
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }

                        3 -> {
                            QuestionHeader(
                                index = "04",
                                question = "How long is a good session?",
                                helper = "Pick the length you can protect. You can change it later.",
                            )
                            Spacer(Modifier.height(22.dp))
                            MinutePicker(
                                selected = minutes,
                                onSelect = { minutes = it },
                            )
                        }

                        4 -> {
                            QuestionHeader(
                                index = "05",
                                question = "What do you have to train with?",
                                helper = "Pick everything within reach. Your body is always enough.",
                            )
                            Spacer(Modifier.height(20.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                KitRow(
                                    title = "Nothing but me",
                                    subtitle = "Bodyweight only. The floor and a wall are enough.",
                                    selected = kit.isEmpty(),
                                    onClick = { kitCsv = "" },
                                )
                                Equipment.entries.forEach { equipment ->
                                    KitRow(
                                        title = equipment.title,
                                        subtitle = equipment.subtitle,
                                        selected = equipment in kit,
                                        onClick = { toggleKit(equipment) },
                                    )
                                }
                            }
                            Spacer(Modifier.height(18.dp))
                            Text(
                                text = when {
                                    kit.isEmpty() -> "A bodyweight plan. Simple, quiet, portable."
                                    else -> "The plan will use ${kit.sortedBy { it.ordinal }.joinToString(" + ") { it.title.lowercase() }}."
                                },
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }

                        5 -> ChoiceStep(
                            index = "06",
                            question = "Can your sessions make some noise?",
                            helper = "This is about the room under you, not your effort.",
                            options = NoiseTolerance.entries.map { it.title to it.subtitle },
                            selectedIndex = noise?.ordinal,
                            onSelect = { noiseName = NoiseTolerance.entries[it].name },
                        )

                        6 -> {
                            QuestionHeader(
                                index = "07",
                                question = "A few numbers for the fuel maths.",
                                helper = "Only the calorie estimate uses these. Never shared.",
                            )
                            Spacer(Modifier.height(18.dp))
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
                        }

                        else -> {
                            QuestionHeader(
                                index = "08",
                                question = "What should we call you?",
                                helper = "Optional. It only ever lives on this device.",
                            )
                            Spacer(Modifier.height(18.dp))
                            NameField(
                                name = name,
                                onNameChange = { name = it.take(24) },
                            )
                            Spacer(Modifier.height(26.dp))
                            Text(
                                text = "YOUR STARTING POINT",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelMedium,
                            )
                            Spacer(Modifier.height(10.dp))
                            SummaryRow("GOAL", goal?.title ?: "—")
                            EditorialRule()
                            SummaryRow("EXPERIENCE", experience?.title ?: "—")
                            EditorialRule()
                            SummaryRow("WEEK", "${days ?: "—"} days · ${minutes ?: "—"} min")
                            EditorialRule()
                            SummaryRow(
                                "KIT",
                                if (kit.isEmpty()) {
                                    "Bodyweight"
                                } else {
                                    kit.sortedBy { it.ordinal }.joinToString(" + ") { it.title }
                                },
                            )
                            EditorialRule()
                            SummaryRow("NOISE", noise?.title ?: "—")
                            EditorialRule()
                            SummaryRow(
                                "BODY",
                                "${height} cm · ${weight} kg · ${age} yrs · " +
                                    when (sex) {
                                        BiologicalSex.FEMALE -> "female"
                                        BiologicalSex.MALE -> "male"
                                        null -> "—"
                                    },
                            )
                        }
                    }
                }
            }
        }

        FormaPrimaryButton(
            text = when {
                step != LastStep -> "Continue"
                initial == null -> "Create my plan"
                else -> "Save changes"
            },
            enabled = canContinue && !submitting,
            onClick = {
                if (step == LastStep) {
                    val chosenSex = sex
                    if (chosenSex != null && !submitting) {
                        submitting = true
                        val profile = UserProfile(
                            name = name.trim(),
                            goal = goal ?: Goal.STRENGTH,
                            experience = experience ?: Experience.NEW,
                            daysPerWeek = days ?: 3,
                            minutesPerSession = minutes ?: 25,
                            createdAtEpochDay = initial?.createdAtEpochDay
                                ?: LocalDate.now().toEpochDay(),
                            equipment = kit,
                            noise = noise ?: NoiseTolerance.SOME,
                        )
                        onComplete(
                            profile,
                            BodyStats(
                                heightCm = height,
                                weightKg = weight,
                                age = age,
                                sex = chosenSex,
                            ),
                        )
                    }
                } else if (!advancing) {
                    advancing = true
                    direction = 1
                    step += 1
                }
            },
        )
        Spacer(Modifier.height(14.dp))
    }

    if (discardOpen) {
        FormaConfirmDialog(
            label = "Unsaved answers",
            title = "Discard your changes?",
            body = "Your saved plan stays exactly as it was.",
            confirmLabel = "Discard",
            dismissLabel = "Keep editing",
            onConfirm = {
                discardOpen = false
                onBack()
            },
            onDismiss = { discardOpen = false },
            destructive = true,
        )
    }
}

@Composable
private fun QuestionHeader(
    index: String,
    question: String,
    helper: String,
) {
    EditorialLabel("Question $index")
    Spacer(Modifier.height(12.dp))
    Text(
        text = question,
        color = MaterialTheme.colorScheme.onBackground,
        style = MaterialTheme.typography.headlineLarge,
    )
    Spacer(Modifier.height(10.dp))
    Text(
        text = helper,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
private fun ChoiceStep(
    index: String,
    question: String,
    helper: String,
    options: List<Pair<String, String>>,
    selectedIndex: Int?,
    onSelect: (Int) -> Unit,
) {
    QuestionHeader(index = index, question = question, helper = helper)
    Spacer(Modifier.height(22.dp))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEachIndexed { optionIndex, option ->
            ChoiceRow(
                index = optionIndex + 1,
                title = option.first,
                subtitle = option.second,
                selected = selectedIndex == optionIndex,
                onClick = { onSelect(optionIndex) },
            )
        }
    }
    Spacer(Modifier.height(30.dp))
    EditorialRule(Modifier.fillMaxWidth(0.34f))
    Spacer(Modifier.height(12.dp))
    Text(
        text = "Your answers stay on this phone. No account, no cloud.",
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
        style = MaterialTheme.typography.bodySmall,
    )
}

@Composable
private fun ChoiceRow(
    index: Int,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(18.dp)
    val container = if (selected) colors.onBackground else colors.background
    val content = if (selected) colors.background else colors.onBackground
    val secondary = if (selected) colors.background.copy(alpha = 0.66f) else colors.onSurfaceVariant

    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressDown(interactionSource)
            .clip(shape)
            .background(container)
            .border(
                width = 1.dp,
                color = if (selected) colors.onBackground else colors.outline.copy(alpha = 0.42f),
                shape = shape,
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
            }
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = index.toString().padStart(2, '0'),
            color = if (selected) colors.primary else colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
        )
        Spacer(Modifier.size(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                color = content,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = secondary,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.size(12.dp))
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(if (selected) colors.primary else colors.outline.copy(alpha = 0.24f)),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(colors.onPrimary),
                )
            }
        }
    }
}

@Composable
private fun KitRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(18.dp)
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressDown(interactionSource)
            .clip(shape)
            .background(if (selected) colors.onBackground else colors.background)
            .border(
                width = 1.dp,
                color = if (selected) colors.onBackground else colors.outline.copy(alpha = 0.42f),
                shape = shape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .semantics {
                role = Role.Checkbox
                this.selected = selected
            }
            .padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (selected) colors.background else colors.onBackground,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = if (selected) {
                    colors.background.copy(alpha = 0.66f)
                } else {
                    colors.onSurfaceVariant
                },
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.size(12.dp))
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (selected) colors.primary else colors.outline.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Text(
                    text = "✓",
                    color = colors.onPrimary,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun DayPicker(
    selected: Int?,
    onSelect: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        (2..6).forEach { day ->
            NumberCard(
                value = day.toString(),
                label = "DAYS",
                selected = selected == day,
                modifier = Modifier.weight(1f),
                onClick = { onSelect(day) },
            )
        }
    }
}

@Composable
private fun MinutePicker(
    selected: Int?,
    onSelect: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MinuteCard(15, selected, onSelect, Modifier.weight(1f))
            MinuteCard(25, selected, onSelect, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MinuteCard(40, selected, onSelect, Modifier.weight(1f))
            MinuteCard(60, selected, onSelect, Modifier.weight(1f))
        }
    }
}

@Composable
private fun MinuteCard(
    value: Int,
    selected: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    NumberCard(
        value = value.toString(),
        label = "MIN",
        selected = selected == value,
        modifier = modifier,
        height = 104.dp,
        onClick = { onSelect(value) },
    )
}

@Composable
private fun NumberCard(
    value: String,
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    height: androidx.compose.ui.unit.Dp = 92.dp,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(18.dp)
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .height(height)
            .pressDown(interactionSource)
            .clip(shape)
            .background(if (selected) colors.onBackground else colors.background)
            .border(
                width = 1.dp,
                color = if (selected) colors.onBackground else colors.outline.copy(alpha = 0.42f),
                shape = shape,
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
            }
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = value,
            color = if (selected) colors.primary else colors.onBackground,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = label,
            color = if (selected) colors.background.copy(alpha = 0.64f) else colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun NameField(
    name: String,
    onNameChange: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current
    BasicTextField(
        value = name,
        onValueChange = onNameChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = MaterialTheme.typography.displaySmall.copy(
            color = colors.onBackground,
            fontWeight = FontWeight.Medium,
        ),
        cursorBrush = SolidColor(colors.primary),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        decorationBox = { innerTextField ->
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (name.isEmpty()) {
                        Text(
                            text = "Your name",
                            color = colors.onSurfaceVariant.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.displaySmall,
                        )
                    }
                    innerTextField()
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(colors.primary),
                )
            }
        },
    )
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
        )
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

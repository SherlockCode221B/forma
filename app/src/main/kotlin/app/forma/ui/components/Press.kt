package app.forma.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import app.forma.ui.theme.LocalFormaMotionEnabled
import kotlinx.coroutines.delay

/**
 * Instant press-down response: the touched element dips under the finger the
 * moment it is pressed, before any click commits. Critically damped, so it
 * settles without a wobble, and snaps when reduced motion is on.
 */
@Composable
fun Modifier.pressDown(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.965f,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val motion = LocalFormaMotionEnabled.current
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = if (motion) {
            spring(dampingRatio = 1f, stiffness = 700f)
        } else {
            snap()
        },
        label = "pressScale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * A tap acts once on release; holding keeps stepping after a short delay so
 * long ranges (height, weight, water) do not need dozens of taps. The release
 * click is suppressed once repeating has begun.
 */
@Composable
fun Modifier.holdRepeatClickable(
    enabled: Boolean,
    interactionSource: MutableInteractionSource,
    role: Role = Role.Button,
    onClick: () -> Unit,
): Modifier {
    var repeated by remember { mutableStateOf(false) }
    val pressed by interactionSource.collectIsPressedAsState()
    val currentOnClick by rememberUpdatedState(onClick)

    LaunchedEffect(pressed, enabled) {
        if (pressed && enabled) {
            delay(380L)
            repeated = true
            while (true) {
                currentOnClick()
                delay(70L)
            }
        } else {
            repeated = false
        }
    }

    return this
        .pressDown(interactionSource)
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            role = role,
        ) {
            if (!repeated) currentOnClick()
        }
}

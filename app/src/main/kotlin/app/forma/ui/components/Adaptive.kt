package app.forma.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The widest a phone-designed reading column grows on tablets and foldables. */
val FormaContentWidth: Dp = 680.dp

/**
 * Centres the content at [maxContentWidth] while letting the screen's own
 * background and textures paint edge to edge. On phones narrower than the cap
 * this changes nothing.
 */
fun Modifier.formaContentWidth(maxContentWidth: Dp = FormaContentWidth): Modifier =
    layout { measurable, constraints ->
        val side = ((constraints.maxWidth - maxContentWidth.roundToPx()) / 2)
            .coerceAtLeast(0)
        val placeable = measurable.measure(
            constraints.copy(
                minWidth = 0,
                maxWidth = constraints.maxWidth - side * 2,
            ),
        )
        layout(constraints.maxWidth, placeable.height) {
            placeable.placeRelative(side, 0)
        }
    }
package app.forma.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.forma.ui.theme.Signal

internal val PlateInk = Color(0xFF141411)
internal val PlateBone = Color(0xFFF4EFE2)

fun Color.isDarkBackground(): Boolean =
    0.2126f * red + 0.7152f * green + 0.0722f * blue < 0.5f

/**
 * The dark drawing board the motion figure lives on. Ruled paper, figure,
 * and one small hint.
 */
@Composable
fun MovementPlate(
    exerciseName: String,
    pose: FigurePose,
    modifier: Modifier = Modifier,
    hint: String = "Side view",
    onClick: (() -> Unit)? = null,
) {
    val plate = if (MaterialTheme.colorScheme.background.isDarkBackground()) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        PlateInk
    }
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .pressDown(interactionSource, pressedScale = 0.985f)
            .clip(RoundedCornerShape(26.dp))
            .background(plate)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            ),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val step = 28.dp.toPx()
            var x = step
            while (x < size.width) {
                drawLine(
                    color = PlateBone.copy(alpha = 0.05f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx(),
                )
                x += step
            }
        }
        MotionFigure(
            pose = pose,
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            lineColor = PlateBone,
            jointColor = Signal,
            description = "Animated demonstration of $exerciseName",
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End,
        ) {
            Text(
                text = hint,
                color = PlateBone.copy(alpha = 0.42f),
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

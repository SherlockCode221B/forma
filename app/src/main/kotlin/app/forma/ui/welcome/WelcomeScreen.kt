package app.forma.ui.welcome

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.forma.ui.components.FormaPrimaryButton
import app.forma.ui.components.FormaTextButton
import app.forma.ui.components.FormaWordmark
import app.forma.ui.components.formaContentWidth

@Composable
fun WelcomeScreen(
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
    onRestore: () -> Unit = {},
) {
    val scrollState = rememberScrollState()
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        // A quiet print grid.
        Canvas(Modifier.fillMaxSize()) {
            val step = 36.dp.toPx()
            var x = step
            while (x < size.width) {
                drawLine(
                    color = colors.outline.copy(alpha = 0.10f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx(),
                )
                x += step
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(scrollState)
                .formaContentWidth()
                .padding(horizontal = 24.dp),
        ) {
            Spacer(Modifier.height(12.dp))
            FormaWordmark()

            Spacer(Modifier.height(42.dp))
            Text(
                text = "Strength training\nthat fits your week.",
                color = colors.onBackground,
                style = MaterialTheme.typography.displayLarge,
            )

            Spacer(Modifier.height(22.dp))
            FigurePlate(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(226.dp),
            )

            Spacer(Modifier.height(24.dp))
            Text(
                text = "Answer eight short questions and Forma builds a four-week plan " +
                    "for your schedule, equipment, and space.",
                color = colors.onBackground,
                style = MaterialTheme.typography.bodyLarge,
            )

            Spacer(Modifier.height(22.dp))
            FormaPrimaryButton(
                text = "Build my plan",
                onClick = onStart,
            )

            Spacer(Modifier.height(6.dp))
            FormaTextButton(
                text = "Restore a backup",
                onClick = onRestore,
                color = colors.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "No account",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                )
                Dot()
                Text(
                    text = "Stored on this phone",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                )
                Dot()
                Text(
                    text = "Works offline",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Dot() {
    Box(
        modifier = Modifier
            .padding(horizontal = 10.dp)
            .size(3.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)),
    )
}

@Composable
fun FigurePlate(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val plate = if (colors.background.isDarkBackground()) {
        colors.surfaceVariant
    } else {
        Color(0xFF141411)
    }
    val line = if (colors.background.isDarkBackground()) {
        colors.onBackground
    } else {
        Color(0xFFF4EFE2)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .background(plate),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val step = 28.dp.toPx()
            var x = step
            while (x < size.width) {
                drawLine(
                    color = line.copy(alpha = 0.055f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx(),
                )
                x += step
            }
            drawLine(
                color = line.copy(alpha = 0.12f),
                start = Offset(0f, size.height * 0.74f),
                end = Offset(size.width, size.height * 0.74f),
                strokeWidth = 1.dp.toPx(),
            )
        }

        app.forma.ui.components.MotionFigure(
            pose = app.forma.ui.components.FigurePose.SQUAT,
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            lineColor = line,
            jointColor = Color(0xFFF04A22),
            description = "Animated line figure performing a bodyweight squat",
        )
    }
}

private fun Color.isDarkBackground(): Boolean =
    0.2126f * red + 0.7152f * green + 0.0722f * blue < 0.5f

package app.forma.ui.erase

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import app.forma.ui.components.EditorialLabel
import app.forma.ui.components.EditorialRule
import app.forma.ui.components.FormaPrimaryButton
import app.forma.ui.components.FormaTextButton
import app.forma.ui.components.FormaWordmark
import app.forma.ui.components.formaContentWidth

@Composable
fun EraseScreen(
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onCancel)
    val colors = MaterialTheme.colorScheme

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
            FormaTextButton(text = "Keep", onClick = onCancel)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(16.dp))
            EditorialLabel("Erase / local data", accent = colors.error)
            Spacer(Modifier.height(10.dp))
            Text(
                text = buildAnnotatedString {
                    append("ERASE\n")
                    withStyle(SpanStyle(color = colors.error)) {
                        append("EVERYTHING.")
                    }
                },
                color = colors.onBackground,
                style = MaterialTheme.typography.displayMedium,
            )

            Spacer(Modifier.height(20.dp))
            Text(
                text = "Forma keeps everything on this phone. Erasing means there is nothing left to restore.",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )

            Spacer(Modifier.height(24.dp))
            EditorialRule()
            Spacer(Modifier.height(18.dp))
            Text(
                text = "WHAT WILL BE DELETED",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.height(12.dp))
            EraseLine("Your interview answers and plan")
            EraseLine("Body stats and fuel targets")
            EraseLine("Every logged session and streak")

            Spacer(Modifier.height(22.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.error.copy(alpha = 0.07f))
                    .padding(16.dp),
            ) {
                Text(
                    text = "There is no account, no cloud backup, and no undo. Export a copy from the training log first if you want one.",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Spacer(Modifier.height(28.dp))
        }

        FormaPrimaryButton(text = "Keep my data", onClick = onCancel)
        Spacer(Modifier.height(6.dp))
        FormaTextButton(
            text = "Erase everything",
            onClick = onConfirm,
            color = colors.error,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun EraseLine(text: String) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(colors.error),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = text,
            color = colors.onBackground,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

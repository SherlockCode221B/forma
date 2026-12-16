package app.forma.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

/**
 * A short, calm pause before something irreversible. Tapping outside or
 * pressing back always takes the safe path: it dismisses without acting.
 */
@Composable
fun FormaConfirmDialog(
    label: String,
    title: String,
    body: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val accent = if (destructive) colors.error else colors.primary
    val confirmContent = if (destructive) colors.onError else colors.onPrimary
    val shape = RoundedCornerShape(26.dp)
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .formaContentWidth()
                .clip(shape)
                .background(colors.background)
                .border(1.dp, colors.outline.copy(alpha = 0.35f), shape)
                .padding(24.dp),
        ) {
            EditorialLabel(text = label, accent = accent)
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                color = colors.onBackground,
                style = MaterialTheme.typography.headlineMedium,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = body,
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(22.dp))
            FormaPrimaryButton(
                text = confirmLabel,
                onClick = onConfirm,
                containerColor = accent,
                contentColor = confirmContent,
            )
            Spacer(Modifier.height(4.dp))
            FormaTextButton(
                text = dismissLabel,
                onClick = onDismiss,
                color = colors.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

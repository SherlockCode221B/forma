package app.forma.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val FormaLightColors = lightColorScheme(
    primary = Signal,
    onPrimary = Ink,
    primaryContainer = Color(0xFFFFD8CC),
    onPrimaryContainer = Ink,
    secondary = Volt,
    onSecondary = Ink,
    secondaryContainer = Color(0xFFEDF9BE),
    onSecondaryContainer = Ink,
    tertiary = Cobalt,
    onTertiary = PaperRaised,
    tertiaryContainer = Color(0xFFD9DEFF),
    onTertiaryContainer = Ink,
    error = Color(0xFFB3261E),
    onError = PaperRaised,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    background = Paper,
    onBackground = Ink,
    surface = PaperRaised,
    onSurface = Ink,
    surfaceVariant = PaperSunken,
    onSurfaceVariant = InkMuted,
    surfaceTint = Signal,
    inverseSurface = Ink,
    inverseOnSurface = Paper,
    inversePrimary = Volt,
    outline = OutlineLight,
    outlineVariant = Color(0xFFD5CCBA),
    scrim = Ink,
)

private val FormaDarkColors = darkColorScheme(
    primary = Color(0xFFFF5B33),
    onPrimary = Night,
    primaryContainer = Color(0xFF5A1B0B),
    onPrimaryContainer = Color(0xFFFFD8CC),
    secondary = Volt,
    onSecondary = Night,
    secondaryContainer = Color(0xFF39450B),
    onSecondaryContainer = Color(0xFFEDF9BE),
    tertiary = Color(0xFF8E9CFF),
    onTertiary = Night,
    tertiaryContainer = Color(0xFF1D2B8A),
    onTertiaryContainer = Color(0xFFD9DEFF),
    error = Color(0xFFFFB4AB),
    onError = Night,
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Night,
    onBackground = Bone,
    surface = NightRaised,
    onSurface = Bone,
    surfaceVariant = NightSunken,
    onSurfaceVariant = BoneMuted,
    surfaceTint = Color(0xFFFF5B33),
    inverseSurface = Bone,
    inverseOnSurface = Night,
    inversePrimary = Signal,
    outline = OutlineDark,
    outlineVariant = Color(0xFF35322B),
    scrim = Night,
)

@Composable
fun FormaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    motionEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalFormaMotionEnabled provides motionEnabled) {
        MaterialTheme(
            colorScheme = if (darkTheme) FormaDarkColors else FormaLightColors,
            typography = FormaTypography,
            shapes = FormaShapes,
            content = content,
        )
    }
}

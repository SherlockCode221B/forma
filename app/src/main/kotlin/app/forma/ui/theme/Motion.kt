package app.forma.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Screenshot tests and previews set this to false so captures are deterministic.
 */
val LocalFormaMotionEnabled = staticCompositionLocalOf { true }

object FormaMotion {
    const val EntranceMillis = 520
    const val StaggerMillis = 70L
    const val FigureMillis = 2800
}

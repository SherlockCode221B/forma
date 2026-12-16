package app.forma.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.delay

/**
 * Today's date, rechecked every half minute. Screens that stay open overnight
 * keep the right day, plan week, and streak instead of freezing on the day
 * they were first composed. Polling also survives deep sleep and manual clock
 * changes, which a single delay-until-midnight would miss.
 */
@Composable
fun rememberToday(): LocalDate {
    var today by remember { mutableStateOf(LocalDate.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            today = LocalDate.now()
        }
    }

    return today
}

/**
 * The current hour of day, rechecked on the same half-minute beat as
 * [rememberToday] so a greeting does not freeze on "Good morning" all evening.
 */
@Composable
fun rememberHour(): Int {
    var hour by remember { mutableIntStateOf(LocalTime.now().hour) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            hour = LocalTime.now().hour
        }
    }

    return hour
}

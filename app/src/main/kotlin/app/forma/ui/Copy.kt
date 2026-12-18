package app.forma.ui

import app.forma.domain.model.Equipment
import app.forma.domain.model.Experience
import app.forma.domain.model.Goal
import app.forma.domain.model.Movement
import app.forma.domain.model.NoiseTolerance
import java.time.DayOfWeek

val Goal.title: String
    get() = when (this) {
        Goal.STRENGTH -> "Build strength"
        Goal.MOBILITY -> "Move better"
        Goal.FAT_LOSS -> "Lose fat"
        Goal.ENERGY -> "Feel energised"
    }

val Goal.subtitle: String
    get() = when (this) {
        Goal.STRENGTH -> "Gain muscle and get stronger."
        Goal.MOBILITY -> "Improve mobility and range of motion."
        Goal.FAT_LOSS -> "Lose weight without crash diets."
        Goal.ENERGY -> "Short sessions to boost energy."
    }

val Experience.title: String
    get() = when (this) {
        Experience.NEW -> "New to training"
        Experience.RETURNING -> "Getting back"
        Experience.CONSISTENT -> "Consistent"
        Experience.ADVANCED -> "Advanced"
    }

val Experience.subtitle: String
    get() = when (this) {
        Experience.NEW -> "Start with the basics."
        Experience.RETURNING -> "You've trained before."
        Experience.CONSISTENT -> "Three months or more."
        Experience.ADVANCED -> "You know your body."
    }

val Movement.label: String
    get() = when (this) {
        Movement.SQUAT -> "Squat"
        Movement.PUSH -> "Push"
        Movement.PULL -> "Pull"
        Movement.HINGE -> "Hinge"
        Movement.LUNGE -> "Lunge"
        Movement.PLANK -> "Plank"
        Movement.CORE -> "Core"
        Movement.MOBILITY -> "Mobility"
        Movement.CARDIO -> "Cardio"
    }

val Equipment.title: String
    get() = when (this) {
        Equipment.BANDS -> "Bands"
        Equipment.DUMBBELLS -> "Dumbbells"
        Equipment.GYM -> "Full gym"
    }

val Equipment.subtitle: String
    get() = when (this) {
        Equipment.BANDS -> "Loop or tube bands you have at home."
        Equipment.DUMBBELLS -> "A pair of dumbbells you can lift safely."
        Equipment.GYM -> "Machines, cables, and free weights."
    }

/** One consistent kit summary for every screen that shows the setup. */
val Set<Equipment>.kitLabel: String
    get() = if (isEmpty()) {
        "Bodyweight"
    } else {
        sortedBy { it.ordinal }.joinToString(" + ") { it.title }
    }

val NoiseTolerance.title: String
    get() = when (this) {
        NoiseTolerance.QUIET -> "Keep it quiet"
        NoiseTolerance.SOME -> "Some noise is fine"
    }

val NoiseTolerance.subtitle: String
    get() = when (this) {
        NoiseTolerance.QUIET -> "No jumping or floor thuds."
        NoiseTolerance.SOME -> "Some impact and noise are fine."
    }

val DayOfWeek.shortLabel: String
    get() = when (this) {
        DayOfWeek.MONDAY -> "MON"
        DayOfWeek.TUESDAY -> "TUE"
        DayOfWeek.WEDNESDAY -> "WED"
        DayOfWeek.THURSDAY -> "THU"
        DayOfWeek.FRIDAY -> "FRI"
        DayOfWeek.SATURDAY -> "SAT"
        DayOfWeek.SUNDAY -> "SUN"
    }

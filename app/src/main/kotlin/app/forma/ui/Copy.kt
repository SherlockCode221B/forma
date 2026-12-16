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
        Goal.STRENGTH -> "Lean muscle, joint by joint."
        Goal.MOBILITY -> "Unlock range you can use."
        Goal.FAT_LOSS -> "Steady work, no crash diets."
        Goal.ENERGY -> "Short sessions that wake you up."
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
        Movement.SQUAT -> "SQUAT"
        Movement.PUSH -> "PUSH"
        Movement.PULL -> "PULL"
        Movement.HINGE -> "HINGE"
        Movement.LUNGE -> "LUNGE"
        Movement.PLANK -> "PLANK"
        Movement.CORE -> "CORE"
        Movement.MOBILITY -> "MOBILITY"
        Movement.CARDIO -> "CARDIO"
    }

val Equipment.title: String
    get() = when (this) {
        Equipment.BANDS -> "Bands"
        Equipment.DUMBBELLS -> "Dumbbells"
        Equipment.GYM -> "Full gym"
    }

val Equipment.subtitle: String
    get() = when (this) {
        Equipment.BANDS -> "Loop or tube band in the room."
        Equipment.DUMBBELLS -> "A pair you can lift safely."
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
        NoiseTolerance.QUIET -> "No jumping, no thudding, neighbours safe."
        NoiseTolerance.SOME -> "A little impact is allowed."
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

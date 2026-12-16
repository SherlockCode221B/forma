package app.forma.ui.workout

import app.forma.domain.model.Movement

/** Editorial name for each movement family. */
internal val Movement.patternLabel: String
    get() = when (this) {
        Movement.SQUAT -> "Squat"
        Movement.PUSH -> "Push"
        Movement.PULL -> "Pull"
        Movement.HINGE -> "Hinge"
        Movement.LUNGE -> "Lunge"
        Movement.PLANK -> "Plank"
        Movement.CORE -> "Core"
        Movement.MOBILITY -> "Mobility"
        Movement.CARDIO -> "Engine"
    }

/** Three short, durable form notes for the guide sheet. */
internal val Movement.formNotes: List<String>
    get() = when (this) {
        Movement.SQUAT -> listOf(
            "Feet about shoulder-width, toes slightly out.",
            "Knees track over the middle toes, not inward.",
            "Stop the descent before the lower back rounds.",
        )
        Movement.PUSH -> listOf(
            "Ribs stacked over hips; no sagging or piking.",
            "Elbows travel at roughly forty-five degrees.",
            "Move as one line from the crown of the head to the heels.",
        )
        Movement.HINGE -> listOf(
            "Push the hips back before the knees bend.",
            "Keep the spine long and the ribs quiet.",
            "Finish with glutes, not by arching the lower back.",
        )
        Movement.PULL -> listOf(
            "Start from a dead hang with the shoulders active.",
            "Pull the elbows down and back, not the chin forward.",
            "Lower under control instead of dropping.",
        )
        Movement.LUNGE -> listOf(
            "Step back quietly to a soft landing.",
            "Front shin stays close to vertical.",
            "Drive through the whole front foot to stand.",
        )
        Movement.PLANK -> listOf(
            "Squeeze the glutes and brace lightly.",
            "Keep breathing behind the brace.",
            "End the set when the lower back starts to dip.",
        )
        Movement.CORE -> listOf(
            "Keep the lower back pressed toward the floor.",
            "Exhale as the ribs knit down.",
            "Slow beats heavy: never rush the return.",
        )
        Movement.MOBILITY -> listOf(
            "Work inside a pain-free range only.",
            "Breathe out as you sink into the stretch.",
            "Hold still instead of bouncing.",
        )
        Movement.CARDIO -> listOf(
            "Stay relaxed across the shoulders and jaw.",
            "Land softly underneath your hips.",
            "Keep a pace you could hold a conversation at.",
        )
    }

package app.forma.domain.plan

import app.forma.domain.model.Movement

internal data class ExerciseSeed(
    val id: String,
    val name: String,
    val movement: Movement,
    val cue: String,
)

internal object ExerciseCatalog {
    val bodyweightSquat = ExerciseSeed(
        "bodyweight_squat",
        "Bodyweight squat",
        Movement.SQUAT,
        "Sit between your hips and keep your heels heavy.",
    )
    val reverseLunge = ExerciseSeed(
        "reverse_lunge",
        "Reverse lunge",
        Movement.LUNGE,
        "Step back quietly, then drive through the front foot.",
    )
    val pushUp = ExerciseSeed(
        "push_up",
        "Push-up",
        Movement.PUSH,
        "Ribs down, elbows at forty-five degrees.",
    )
    val inclinePushUp = ExerciseSeed(
        "incline_push_up",
        "Incline push-up",
        Movement.PUSH,
        "Hands on a bench. Keep one long line from head to heel.",
    )
    val pikePushUp = ExerciseSeed(
        "pike_push_up",
        "Pike push-up",
        Movement.PUSH,
        "Hips high, crown of the head toward the floor.",
    )
    val gluteBridge = ExerciseSeed(
        "glute_bridge",
        "Glute bridge",
        Movement.HINGE,
        "Tuck the pelvis, then squeeze at the top.",
    )
    val singleLegHinge = ExerciseSeed(
        "single_leg_hinge",
        "Single-leg hinge",
        Movement.HINGE,
        "Hips square, reach long, and move slowly.",
    )
    val goodMorning = ExerciseSeed(
        "good_morning",
        "Good morning",
        Movement.HINGE,
        "Push the hips back and keep the spine long.",
    )
    val reverseSnowAngel = ExerciseSeed(
        "reverse_snow_angel",
        "Reverse snow angel",
        Movement.CORE,
        "Keep the lower back quiet as the arms travel.",
    )
    val deadBug = ExerciseSeed(
        "dead_bug",
        "Dead bug",
        Movement.CORE,
        "Exhale as the ribs knit down.",
    )
    val bearPlank = ExerciseSeed(
        "bear_plank",
        "Bear plank",
        Movement.CORE,
        "Knees hover; back flat; push the floor away.",
    )
    val plank = ExerciseSeed(
        "plank",
        "Plank",
        Movement.PLANK,
        "Push the floor away and keep breathing.",
    )
    val sidePlank = ExerciseSeed(
        "side_plank",
        "Side plank",
        Movement.PLANK,
        "Stack the shoulders and lift the hip.",
    )
    val mountainClimber = ExerciseSeed(
        "mountain_climber",
        "Mountain climber",
        Movement.CARDIO,
        "Quiet feet, strong shoulders, steady breath.",
    )
    val highKnees = ExerciseSeed(
        "high_knees",
        "High knees",
        Movement.CARDIO,
        "Stay tall, drive each knee, and land quietly.",
    )
    val worldsGreatestStretch = ExerciseSeed(
        "worlds_greatest_stretch",
        "World's greatest stretch",
        Movement.MOBILITY,
        "Rotate from the ribs, not the lower back.",
    )
    val catCow = ExerciseSeed(
        "cat_cow",
        "Cat-cow",
        Movement.MOBILITY,
        "Move one vertebra at a time.",
    )
    val ninetyNinety = ExerciseSeed(
        "ninety_ninety",
        "90/90 hip switch",
        Movement.MOBILITY,
        "Stay tall and let the hips lead.",
    )
    val shoulderOpener = ExerciseSeed(
        "shoulder_opener",
        "Shoulder opener",
        Movement.MOBILITY,
        "Reach wide and keep the ribs down.",
    )
    val deepSquatHold = ExerciseSeed(
        "deep_squat_hold",
        "Deep squat hold",
        Movement.MOBILITY,
        "Breathe into the bottom and let the hips soften.",
    )
    val hipFlexorStretch = ExerciseSeed(
        "hip_flexor_stretch",
        "Hip flexor stretch",
        Movement.MOBILITY,
        "Tuck the pelvis under before you lean.",
    )
    val ankleRock = ExerciseSeed(
        "ankle_rock",
        "Ankle rock",
        Movement.MOBILITY,
        "Heel stays heavy; knee tracks over the toes.",
    )
    val calfRaise = ExerciseSeed(
        "calf_raise",
        "Calf raise",
        Movement.SQUAT,
        "Rise tall, pause, then lower with control.",
    )

    val all: List<ExerciseSeed> = listOf(
        bodyweightSquat,
        reverseLunge,
        pushUp,
        inclinePushUp,
        pikePushUp,
        gluteBridge,
        singleLegHinge,
        goodMorning,
        reverseSnowAngel,
        deadBug,
        bearPlank,
        plank,
        sidePlank,
        mountainClimber,
        highKnees,
        worldsGreatestStretch,
        catCow,
        ninetyNinety,
        shoulderOpener,
        deepSquatHold,
        hipFlexorStretch,
        ankleRock,
        calfRaise,
    )
}

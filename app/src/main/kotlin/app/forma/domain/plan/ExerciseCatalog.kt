package app.forma.domain.plan

import app.forma.domain.model.Equipment
import app.forma.domain.model.Movement
import app.forma.domain.model.NoiseTolerance
import app.forma.domain.model.UserProfile

/**
 * A movement before it is shaped into an [app.forma.domain.model.Exercise].
 * [requires] is empty for bodyweight work; [noisy] marks movements that need
 * a room where impact is allowed.
 */
internal data class ExerciseSeed(
    val id: String,
    val name: String,
    val movement: Movement,
    val cue: String,
    val requires: Set<Equipment> = emptySet(),
    val noisy: Boolean = false,
)

internal fun ExerciseSeed.isAvailableFor(profile: UserProfile): Boolean {
    val kit = profile.equipment
    if (!kit.containsAll(requires)) return false
    return profile.noise == NoiseTolerance.SOME || !noisy
}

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
    val proneYTW = ExerciseSeed(
        "prone_y_t_w",
        "Prone Y-T-W",
        Movement.PULL,
        "Lift from the upper back, never from the lower spine.",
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
        noisy = true,
    )
    val highKnees = ExerciseSeed(
        "high_knees",
        "High knees",
        Movement.CARDIO,
        "Stay tall, drive each knee, and land quietly.",
        noisy = true,
    )
    val marchInPlace = ExerciseSeed(
        "march_in_place",
        "March in place",
        Movement.CARDIO,
        "Tall posture, soft knees, arms swinging with the march.",
    )
    val stepJack = ExerciseSeed(
        "step_jack",
        "Step jack",
        Movement.CARDIO,
        "Step out and in; no jumping, no thudding.",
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

    // Kit movements. Each one only appears when the interview said the kit is
    // in the room.
    val bandRow = ExerciseSeed(
        "band_row",
        "Band row",
        Movement.PULL,
        "Anchor the band, pull the elbows past the ribs, pause.",
        requires = setOf(Equipment.BANDS),
    )
    val bandPullApart = ExerciseSeed(
        "band_pull_apart",
        "Band pull-apart",
        Movement.PULL,
        "Stay tall and pull the band into the chest.",
        requires = setOf(Equipment.BANDS),
    )
    val gobletSquat = ExerciseSeed(
        "goblet_squat",
        "Goblet squat",
        Movement.SQUAT,
        "Hold the weight at your chest and sit straight down.",
        requires = setOf(Equipment.DUMBBELLS),
    )
    val dumbbellPress = ExerciseSeed(
        "dumbbell_press",
        "Dumbbell floor press",
        Movement.PUSH,
        "Elbows at forty-five degrees; press without flaring.",
        requires = setOf(Equipment.DUMBBELLS),
    )
    val dumbbellRow = ExerciseSeed(
        "dumbbell_row",
        "Dumbbell row",
        Movement.PULL,
        "Brace one hand, pull the elbow to the hip, lower slowly.",
        requires = setOf(Equipment.DUMBBELLS),
    )
    val dumbbellRdl = ExerciseSeed(
        "dumbbell_rdl",
        "Dumbbell Romanian deadlift",
        Movement.HINGE,
        "Push the hips back and keep the weights close.",
        requires = setOf(Equipment.DUMBBELLS),
    )
    val chestPress = ExerciseSeed(
        "chest_press",
        "Chest press",
        Movement.PUSH,
        "Set the handles at chest height and press smoothly.",
        requires = setOf(Equipment.GYM),
    )
    val cableRow = ExerciseSeed(
        "cable_row",
        "Cable row",
        Movement.PULL,
        "Sit tall, pull to the ribs, and let the shoulder blades move.",
        requires = setOf(Equipment.GYM),
    )
    val latPulldown = ExerciseSeed(
        "lat_pulldown",
        "Lat pulldown",
        Movement.PULL,
        "Pull the bar to the collarbone without leaning back.",
        requires = setOf(Equipment.GYM),
    )
    val legPress = ExerciseSeed(
        "leg_press",
        "Leg press",
        Movement.SQUAT,
        "Feet flat, knees tracking out, lower under control.",
        requires = setOf(Equipment.GYM),
    )
    val cablePullThrough = ExerciseSeed(
        "cable_pull_through",
        "Cable pull-through",
        Movement.HINGE,
        "Hinge at the hips, let the handle travel back, then stand tall.",
        requires = setOf(Equipment.GYM),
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
        proneYTW,
        reverseSnowAngel,
        deadBug,
        bearPlank,
        plank,
        sidePlank,
        mountainClimber,
        highKnees,
        marchInPlace,
        stepJack,
        worldsGreatestStretch,
        catCow,
        ninetyNinety,
        shoulderOpener,
        deepSquatHold,
        hipFlexorStretch,
        ankleRock,
        calfRaise,
        bandRow,
        bandPullApart,
        gobletSquat,
        dumbbellPress,
        dumbbellRow,
        dumbbellRdl,
        chestPress,
        cableRow,
        latPulldown,
        legPress,
        cablePullThrough,
    )
}

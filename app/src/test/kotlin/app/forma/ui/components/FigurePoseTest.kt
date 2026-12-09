package app.forma.ui.components

import app.forma.domain.model.Exercise
import app.forma.domain.model.Movement
import org.junit.Assert.assertEquals
import org.junit.Test

class FigurePoseTest {

    private fun exercise(id: String, movement: Movement) = Exercise(
        id = id,
        name = id,
        movement = movement,
        sets = 3,
        reps = "10",
        cue = "",
    )

    @Test
    fun gluteBridgeGetsItsOwnPose() {
        assertEquals(
            FigurePose.BRIDGE,
            exercise("glute_bridge", Movement.HINGE).figurePose(),
        )
    }

    @Test
    fun calfRaiseGetsItsOwnPose() {
        assertEquals(
            FigurePose.CALF_RAISE,
            exercise("calf_raise", Movement.SQUAT).figurePose(),
        )
    }

    @Test
    fun highKneesGetsItsOwnPose() {
        assertEquals(
            FigurePose.HIGH_KNEES,
            exercise("high_knees", Movement.CARDIO).figurePose(),
        )
    }

    @Test
    fun otherExercisesFallBackToTheirFamily() {
        assertEquals(
            FigurePose.HINGE,
            exercise("good_morning", Movement.HINGE).figurePose(),
        )
        assertEquals(
            FigurePose.PLANK,
            exercise("mountain_climber", Movement.CARDIO).figurePose(),
        )
        assertEquals(
            FigurePose.LUNGE,
            exercise("reverse_lunge", Movement.LUNGE).figurePose(),
        )
    }
}

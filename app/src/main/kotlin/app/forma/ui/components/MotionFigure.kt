package app.forma.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.forma.domain.model.Exercise
import app.forma.domain.model.Movement
import app.forma.ui.theme.FormaMotion
import app.forma.ui.theme.LocalFormaMotionEnabled

enum class FigurePose {
    SQUAT,
    PUSH_UP,
    HINGE,
    LUNGE,
    PLANK,
    BRIDGE,
    CALF_RAISE,
    HIGH_KNEES,
}

fun Movement.toFigurePose(): FigurePose = when (this) {
    Movement.SQUAT -> FigurePose.SQUAT
    Movement.LUNGE -> FigurePose.LUNGE
    Movement.PUSH -> FigurePose.PUSH_UP
    Movement.PULL -> FigurePose.HINGE
    Movement.HINGE -> FigurePose.HINGE
    Movement.PLANK, Movement.CORE, Movement.CARDIO -> FigurePose.PLANK
    Movement.MOBILITY -> FigurePose.HINGE
}

/** Some movements deserve their own drawing rather than a family stand-in. */
fun Exercise.figurePose(): FigurePose = when (id) {
    "glute_bridge" -> FigurePose.BRIDGE
    "calf_raise" -> FigurePose.CALF_RAISE
    "high_knees" -> FigurePose.HIGH_KNEES
    else -> movement.toFigurePose()
}

/**
 * A side-view body drawn from joints, not sprites. One figure, eight poses,
 * all vector and all offline.
 */
@Composable
fun MotionFigure(
    pose: FigurePose,
    modifier: Modifier = Modifier,
    lineColor: Color = Color(0xFFF4EFE2),
    jointColor: Color = Color(0xFFF04A22),
    accentColor: Color = Color(0xFFD9FF45),
    description: String = "Animated exercise demonstration",
    animate: Boolean = LocalFormaMotionEnabled.current,
) {
    val stillPhase = when (pose) {
        FigurePose.BRIDGE -> 0.75f
        FigurePose.CALF_RAISE -> 0.9f
        FigurePose.HIGH_KNEES -> 0.8f
        else -> 0.34f
    }
    val phase = if (animate) {
        val transition = rememberInfiniteTransition(label = "figure")
        val animatedPhase by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = FormaMotion.FigureMillis,
                    easing = FastOutSlowInEasing,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "phase",
        )
        animatedPhase
    } else {
        stillPhase
    }

    Canvas(
        modifier = modifier.semantics {
            contentDescription = description
        },
    ) {
        val side = size.minDimension
        val origin = Offset(
            x = (size.width - side) / 2f,
            y = (size.height - side) / 2f,
        )

        fun point(x: Float, y: Float) = Offset(origin.x + x * side, origin.y + y * side)

        // Editorial halo behind the body.
        drawCircle(
            color = accentColor.copy(alpha = 0.16f),
            radius = side * 0.31f,
            center = point(0.5f, 0.5f),
            style = Stroke(width = side * 0.006f),
        )
        drawCircle(
            color = accentColor.copy(alpha = 0.08f),
            radius = side * 0.38f,
            center = point(0.5f, 0.5f),
        )

        // Ghost trails make the movement legible at a glance.
        drawFigure(
            joints = jointsFor(pose, (phase - 0.09f).coerceAtLeast(0f)),
            point = ::point,
            side = side,
            colors = FigureColors(
                line = lineColor.copy(alpha = 0.10f),
                joint = jointColor.copy(alpha = 0.10f),
            ),
            showHead = false,
        )
        drawFigure(
            joints = jointsFor(pose, (phase - 0.045f).coerceAtLeast(0f)),
            point = ::point,
            side = side,
            colors = FigureColors(
                line = lineColor.copy(alpha = 0.16f),
                joint = jointColor.copy(alpha = 0.16f),
            ),
            showHead = false,
        )

        drawFigure(
            joints = jointsFor(pose, phase),
            point = ::point,
            side = side,
            colors = FigureColors(line = lineColor, joint = jointColor),
            showHead = true,
        )

        // Ground.
        drawLine(
            color = lineColor.copy(alpha = 0.35f),
            start = point(0.20f, 0.875f),
            end = point(0.80f, 0.875f),
            strokeWidth = side * 0.004f,
            cap = StrokeCap.Round,
        )
    }
}

private data class FigureColors(
    val line: Color,
    val joint: Color,
)

private data class Joints(
    val head: Offset,
    val shoulder: Offset,
    val hip: Offset,
    val knee: Offset,
    val ankle: Offset,
    val toe: Offset,
    val elbow: Offset,
    val hand: Offset,
    val farKnee: Offset? = null,
    val farAnkle: Offset? = null,
)

private fun jointsFor(pose: FigurePose, phase: Float): Joints {
    val p = phase.coerceIn(0f, 1f)
    return when (pose) {
        FigurePose.SQUAT -> {
            val hip = Offset(0.48f - 0.06f * p, 0.48f + 0.14f * p)
            val shoulder = Offset(0.47f - 0.04f * p, 0.29f + 0.12f * p)
            Joints(
                head = shoulder + Offset(0.030f, -0.095f),
                shoulder = shoulder,
                hip = hip,
                knee = Offset(0.52f + 0.10f * p, 0.66f + 0.02f * p),
                ankle = Offset(0.50f, 0.84f),
                toe = Offset(0.60f, 0.855f),
                elbow = Offset(0.62f + 0.06f * p, 0.34f + 0.08f * p),
                hand = Offset(0.76f + 0.02f * p, 0.33f + 0.09f * p),
                farKnee = Offset(0.49f + 0.08f * p, 0.67f + 0.02f * p),
                farAnkle = Offset(0.47f, 0.845f),
            )
        }

        FigurePose.PUSH_UP -> {
            val shoulder = Offset(0.70f, 0.38f + 0.16f * p)
            Joints(
                head = shoulder + Offset(0.07f, -0.045f),
                shoulder = shoulder,
                hip = Offset(0.44f, 0.60f + 0.12f * p),
                knee = Offset(0.30f, 0.73f + 0.06f * p),
                ankle = Offset(0.18f, 0.84f),
                toe = Offset(0.14f, 0.855f),
                elbow = Offset(0.63f - 0.02f * p, 0.60f + 0.12f * p),
                hand = Offset(0.72f, 0.845f),
            )
        }

        FigurePose.HINGE -> {
            val hip = Offset(0.46f - 0.02f * p, 0.46f + 0.015f * p)
            val shoulder = Offset(
                hip.x - 0.02f - 0.20f * p,
                hip.y - 0.24f + 0.08f * p,
            )
            Joints(
                head = shoulder + Offset(0.025f, -0.075f),
                shoulder = shoulder,
                hip = hip,
                knee = Offset(0.50f, 0.64f),
                ankle = Offset(0.48f, 0.84f),
                toe = Offset(0.58f, 0.855f),
                elbow = shoulder + Offset(0.02f, 0.12f),
                hand = shoulder + Offset(0.035f, 0.24f),
            )
        }

        FigurePose.LUNGE -> {
            val hip = Offset(0.50f, 0.48f + 0.12f * p)
            val shoulder = Offset(0.50f, 0.30f + 0.12f * p)
            Joints(
                head = shoulder + Offset(0.03f, -0.095f),
                shoulder = shoulder,
                hip = hip,
                knee = Offset(0.66f, 0.64f + 0.02f * p),
                ankle = Offset(0.66f, 0.84f),
                toe = Offset(0.75f, 0.855f),
                elbow = Offset(0.56f, 0.42f + 0.12f * p),
                hand = Offset(0.57f, 0.52f + 0.12f * p),
                farKnee = Offset(0.38f + 0.02f * p, 0.66f + 0.04f * p),
                farAnkle = Offset(0.30f, 0.84f),
            )
        }

        FigurePose.PLANK -> {
            val lift = 0.012f * p
            Joints(
                head = Offset(0.67f, 0.355f + lift),
                shoulder = Offset(0.60f, 0.42f + lift),
                hip = Offset(0.38f, 0.60f + lift),
                knee = Offset(0.27f, 0.69f + lift),
                ankle = Offset(0.16f, 0.78f + lift),
                toe = Offset(0.13f, 0.80f + lift),
                elbow = Offset(0.63f, 0.83f),
                hand = Offset(0.74f, 0.83f),
            )
        }

        FigurePose.BRIDGE -> {
            val hip = Offset(0.50f - 0.03f * p, 0.79f - 0.14f * p)
            Joints(
                head = Offset(0.17f, 0.79f),
                shoulder = Offset(0.28f, 0.80f),
                hip = hip,
                knee = Offset(0.62f + 0.02f * p, 0.70f - 0.02f * p),
                ankle = Offset(0.71f, 0.84f),
                toe = Offset(0.80f, 0.855f),
                elbow = Offset(0.33f, 0.85f),
                hand = Offset(0.43f, 0.855f),
                farKnee = Offset(0.60f + 0.02f * p, 0.71f - 0.02f * p),
                farAnkle = Offset(0.69f, 0.85f),
            )
        }

        FigurePose.CALF_RAISE -> {
            val lift = 0.035f * p
            Joints(
                head = Offset(0.53f, 0.195f - lift),
                shoulder = Offset(0.50f, 0.29f - lift),
                hip = Offset(0.50f, 0.50f - lift),
                knee = Offset(0.50f, 0.66f - lift),
                ankle = Offset(0.50f - 0.005f * p, 0.84f - 0.025f * p),
                toe = Offset(0.60f, 0.855f),
                elbow = Offset(0.54f, 0.42f - lift),
                hand = Offset(0.55f, 0.54f - lift),
            )
        }

        FigurePose.HIGH_KNEES -> {
            val bob = 0.010f * p
            Joints(
                head = Offset(0.53f, 0.195f - bob),
                shoulder = Offset(0.50f, 0.29f - bob),
                hip = Offset(0.50f, 0.50f - bob),
                knee = Offset(0.50f, 0.66f - bob),
                ankle = Offset(0.50f, 0.84f),
                toe = Offset(0.60f, 0.855f),
                elbow = Offset(0.54f + 0.05f * p, 0.40f - 0.04f * p),
                hand = Offset(0.55f + 0.11f * p, 0.52f - 0.10f * p),
                farKnee = Offset(0.44f + 0.14f * p, 0.66f - 0.14f * p - bob),
                farAnkle = Offset(0.43f + 0.09f * p, 0.84f - 0.22f * p),
            )
        }
    }
}

private fun DrawScope.drawFigure(
    joints: Joints,
    point: (Float, Float) -> Offset,
    side: Float,
    colors: FigureColors,
    showHead: Boolean,
) {
    fun at(offset: Offset) = point(offset.x, offset.y)

    val bodyWidth = side * 0.013f
    val limbWidth = side * 0.011f
    val headRadius = side * 0.052f

    // Far leg first, so it reads as depth.
    joints.farKnee?.let { knee ->
        joints.farAnkle?.let { ankle ->
            drawLine(
                color = colors.line.copy(alpha = colors.line.alpha * 0.45f),
                start = at(joints.hip),
                end = at(knee),
                strokeWidth = limbWidth * 0.8f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = colors.line.copy(alpha = colors.line.alpha * 0.45f),
                start = at(knee),
                end = at(ankle),
                strokeWidth = limbWidth * 0.8f,
                cap = StrokeCap.Round,
            )
        }
    }

    // Torso.
    drawLine(
        color = colors.line,
        start = at(joints.shoulder),
        end = at(joints.hip),
        strokeWidth = bodyWidth,
        cap = StrokeCap.Round,
    )

    // Near leg.
    drawLine(
        color = colors.line,
        start = at(joints.hip),
        end = at(joints.knee),
        strokeWidth = limbWidth,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = colors.line,
        start = at(joints.knee),
        end = at(joints.ankle),
        strokeWidth = limbWidth,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = colors.line,
        start = at(joints.ankle),
        end = at(joints.toe),
        strokeWidth = limbWidth,
        cap = StrokeCap.Round,
    )

    // Arm.
    drawLine(
        color = colors.line,
        start = at(joints.shoulder),
        end = at(joints.elbow),
        strokeWidth = limbWidth,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = colors.line,
        start = at(joints.elbow),
        end = at(joints.hand),
        strokeWidth = limbWidth,
        cap = StrokeCap.Round,
    )

    // Neck.
    drawLine(
        color = colors.line,
        start = at(joints.shoulder),
        end = at(joints.head),
        strokeWidth = bodyWidth,
        cap = StrokeCap.Round,
    )

    if (showHead) {
        drawCircle(
            color = colors.line,
            radius = headRadius,
            center = at(joints.head),
            style = Stroke(width = bodyWidth * 0.9f),
        )
    }

    // Joints as printed dots.
    listOf(joints.shoulder, joints.hip, joints.knee, joints.elbow).forEach { joint ->
        drawCircle(
            color = colors.joint,
            radius = side * 0.012f,
            center = at(joint),
        )
    }
}

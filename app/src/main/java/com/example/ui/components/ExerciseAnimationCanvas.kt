package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.example.model.ExerciseType
import com.example.ui.theme.CyanPulse
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ExerciseAnimationCanvas(
  exerciseType: ExerciseType,
  accentColor: Color,
  isPlaying: Boolean = true,
  isCompactPreview: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val durationMs =
    when (exerciseType) {
      ExerciseType.BURPEES -> 2800
      ExerciseType.HIGH_KNEES, ExerciseType.MOUNTAIN_CLIMBERS -> 1100
      ExerciseType.PLANK_HOLD -> 2400
      else -> 1800
    }

  val infiniteTransition = rememberInfiniteTransition(label = "exercise_anim")
  val rawPhase by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = durationMs, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "phase",
    )

  val t = if (isPlaying) rawPhase else 0.25f

  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    val floorY = h * 0.84f

    // Radial stage spotlight
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(accentColor.copy(alpha = 0.20f), Color.Transparent),
          center = Offset(w * 0.5f, h * 0.52f),
          radius = w.coerceAtMost(h) * 0.55f,
        ),
      radius = w.coerceAtMost(h) * 0.55f,
      center = Offset(w * 0.5f, h * 0.52f),
    )

    // Exercise mat / floor baseline
    drawLine(
      color = accentColor.copy(alpha = 0.45f),
      start = Offset(w * 0.14f, floorY),
      end = Offset(w * 0.86f, floorY),
      strokeWidth = if (isCompactPreview) 2.dp.toPx() else 3.dp.toPx(),
      cap = StrokeCap.Round,
    )

    val strokeW = (if (isCompactPreview) 4.dp else 7.dp).toPx()
    val limbSecondary = Color.White.copy(alpha = 0.88f)
    val jointRadius = (if (isCompactPreview) 3.dp else 5.dp).toPx()

    when (exerciseType) {
      ExerciseType.JUMPING_JACKS ->
        drawJumpingJacks(t, w, h, floorY, accentColor, limbSecondary, strokeW, jointRadius)
      ExerciseType.PUSH_UPS ->
        drawPushUps(t, w, h, floorY, accentColor, limbSecondary, strokeW, jointRadius)
      ExerciseType.BODYWEIGHT_SQUATS ->
        drawSquats(t, w, h, floorY, accentColor, limbSecondary, strokeW, jointRadius)
      ExerciseType.OVERHEAD_PRESS ->
        drawOverheadPress(t, w, h, floorY, accentColor, limbSecondary, strokeW, jointRadius)
      ExerciseType.BENT_OVER_ROW ->
        drawBentOverRow(t, w, h, floorY, accentColor, limbSecondary, strokeW, jointRadius)
      ExerciseType.GLUTE_BRIDGE ->
        drawGluteBridge(t, w, h, floorY, accentColor, limbSecondary, strokeW, jointRadius)
      ExerciseType.PLANK_HOLD ->
        drawPlankHold(t, w, h, floorY, accentColor, limbSecondary, strokeW, jointRadius)
      ExerciseType.HIGH_KNEES ->
        drawHighKnees(t, w, h, floorY, accentColor, limbSecondary, strokeW, jointRadius)
      ExerciseType.MOUNTAIN_CLIMBERS ->
        drawMountainClimbers(t, w, h, floorY, accentColor, limbSecondary, strokeW, jointRadius)
      ExerciseType.BURPEES ->
        drawBurpees(t, w, h, floorY, accentColor, limbSecondary, strokeW, jointRadius)
      ExerciseType.LUNGES ->
        drawLunges(t, w, h, floorY, accentColor, limbSecondary, strokeW, jointRadius)
      ExerciseType.BICYCLE_CRUNCH ->
        drawBicycleCrunch(t, w, h, floorY, accentColor, limbSecondary, strokeW, jointRadius)
    }
  }
}

private fun osc(t: Float): Float = ((1f - cos(2f * PI.toFloat() * t)) * 0.5f)

private fun DrawScope.drawBodyPart(
  a: Offset,
  b: Offset,
  color: Color,
  strokeW: Float,
) {
  drawLine(color = color, start = a, end = b, strokeWidth = strokeW, cap = StrokeCap.Round)
}

private fun DrawScope.drawJoint(pos: Offset, color: Color, radius: Float) {
  drawCircle(color = color, radius = radius, center = pos)
}

private fun DrawScope.drawHead(center: Offset, radius: Float, accent: Color) {
  drawCircle(color = Color.White, radius = radius, center = center)
  drawCircle(color = accent, radius = radius * 0.55f, center = center)
}

private fun DrawScope.drawJumpingJacks(
  t: Float,
  w: Float,
  h: Float,
  floorY: Float,
  accent: Color,
  bodyColor: Color,
  strokeW: Float,
  jointR: Float,
) {
  val p = osc(t)
  val cx = w * 0.5f
  val unit = h * 0.11f
  val jumpLift = sin(PI.toFloat() * p) * unit * 0.35f
  val hip = Offset(cx, floorY - unit * 2.5f - jumpLift)
  val shoulder = Offset(cx, hip.y - unit * 1.65f)
  val head = Offset(cx, shoulder.y - unit * 0.72f)

  val legSpread = (0.25f + p * 1.05f) * unit
  val kneeL = Offset(cx - legSpread * 0.55f, hip.y + unit * 1.25f)
  val kneeR = Offset(cx + legSpread * 0.55f, hip.y + unit * 1.25f)
  val footL = Offset(cx - legSpread, floorY - jumpLift)
  val footR = Offset(cx + legSpread, floorY - jumpLift)

  val armAngle = (-0.35f + p * 2.55f) // sweeps down to overhead
  val elbowL =
    Offset(
      shoulder.x - cos(armAngle) * unit * 0.9f,
      shoulder.y - sin(armAngle) * unit * 0.85f,
    )
  val handL =
    Offset(
      elbowL.x - cos(armAngle + 0.2f) * unit * 0.75f,
      elbowL.y - sin(armAngle + 0.2f) * unit * 0.85f,
    )
  val elbowR =
    Offset(
      shoulder.x + cos(armAngle) * unit * 0.9f,
      shoulder.y - sin(armAngle) * unit * 0.85f,
    )
  val handR =
    Offset(
      elbowR.x + cos(armAngle + 0.2f) * unit * 0.75f,
      elbowR.y - sin(armAngle + 0.2f) * unit * 0.85f,
    )

  drawBodyPart(hip, kneeL, bodyColor, strokeW)
  drawBodyPart(kneeL, footL, bodyColor, strokeW)
  drawBodyPart(hip, kneeR, bodyColor, strokeW)
  drawBodyPart(kneeR, footR, bodyColor, strokeW)
  drawBodyPart(hip, shoulder, accent, strokeW * 1.15f)
  drawBodyPart(shoulder, elbowL, bodyColor, strokeW)
  drawBodyPart(elbowL, handL, bodyColor, strokeW)
  drawBodyPart(shoulder, elbowR, bodyColor, strokeW)
  drawBodyPart(elbowR, handR, bodyColor, strokeW)
  drawJoint(hip, accent, jointR)
  drawJoint(shoulder, accent, jointR)
  drawHead(head, unit * 0.42f, accent)
}

private fun DrawScope.drawPushUps(
  t: Float,
  w: Float,
  h: Float,
  floorY: Float,
  accent: Color,
  bodyColor: Color,
  strokeW: Float,
  jointR: Float,
) {
  val p = osc(t) // 0 = top plank, 1 = lowered chest
  val unit = w.coerceAtMost(h * 1.2f) * 0.12f
  val foot = Offset(w * 0.22f, floorY - strokeW * 0.4f)
  val hand = Offset(w * 0.72f, floorY - strokeW * 0.4f)

  val highShoulderY = floorY - unit * 1.65f
  val lowShoulderY = floorY - unit * 0.65f
  val shoulderY = highShoulderY + (lowShoulderY - highShoulderY) * p
  val shoulder = Offset(w * 0.68f, shoulderY)
  val hip = Offset(
    foot.x + (shoulder.x - foot.x) * 0.46f,
    foot.y + (shoulder.y - foot.y) * 0.46f,
  )
  val head = Offset(shoulder.x + unit * 0.65f, shoulder.y - unit * 0.25f)
  val elbow = Offset(
    (shoulder.x + hand.x) * 0.5f - p * unit * 0.45f,
    (shoulder.y + hand.y) * 0.5f - p * unit * 0.1f,
  )

  drawBodyPart(foot, hip, bodyColor, strokeW)
  drawBodyPart(hip, shoulder, accent, strokeW * 1.15f)
  drawBodyPart(shoulder, elbow, bodyColor, strokeW)
  drawBodyPart(elbow, hand, bodyColor, strokeW)
  drawJoint(hip, accent, jointR)
  drawJoint(shoulder, accent, jointR)
  drawJoint(elbow, CyanPulse, jointR * 0.85f)
  drawHead(head, unit * 0.38f, accent)
}

private fun DrawScope.drawSquats(
  t: Float,
  w: Float,
  h: Float,
  floorY: Float,
  accent: Color,
  bodyColor: Color,
  strokeW: Float,
  jointR: Float,
) {
  val p = osc(t) // 0 = standing, 1 = deep squat
  val unit = h * 0.12f
  val foot = Offset(w * 0.50f, floorY - strokeW * 0.3f)
  val knee = Offset(foot.x + unit * (0.15f + p * 0.72f), floorY - unit * (1.28f - p * 0.22f))
  val hip = Offset(foot.x - unit * (0.05f + p * 0.82f), floorY - unit * (2.5f - p * 1.15f))
  val shoulder = Offset(hip.x + unit * (0.05f + p * 0.62f), hip.y - unit * (1.65f - p * 0.22f))
  val head = Offset(shoulder.x + unit * 0.15f, shoulder.y - unit * 0.68f)
  val hand = Offset(shoulder.x + unit * (0.35f + p * 1.0f), shoulder.y + unit * (1.25f - p * 1.05f))
  val elbow = Offset((shoulder.x + hand.x) * 0.5f, (shoulder.y + hand.y) * 0.5f + unit * 0.15f)

  drawBodyPart(foot, knee, bodyColor, strokeW)
  drawBodyPart(knee, hip, bodyColor, strokeW)
  drawBodyPart(hip, shoulder, accent, strokeW * 1.15f)
  drawBodyPart(shoulder, elbow, bodyColor, strokeW)
  drawBodyPart(elbow, hand, bodyColor, strokeW)
  drawJoint(knee, CyanPulse, jointR)
  drawJoint(hip, accent, jointR)
  drawJoint(shoulder, accent, jointR)
  drawHead(head, unit * 0.42f, accent)
}

private fun DrawScope.drawOverheadPress(
  t: Float,
  w: Float,
  h: Float,
  floorY: Float,
  accent: Color,
  bodyColor: Color,
  strokeW: Float,
  jointR: Float,
) {
  val p = osc(t) // 0 = racked at shoulders, 1 = pressed overhead
  val cx = w * 0.5f
  val unit = h * 0.115f
  val footL = Offset(cx - unit * 0.55f, floorY)
  val footR = Offset(cx + unit * 0.55f, floorY)
  val hip = Offset(cx, floorY - unit * 2.4f)
  val shoulderL = Offset(cx - unit * 0.55f, hip.y - unit * 1.65f)
  val shoulderR = Offset(cx + unit * 0.55f, hip.y - unit * 1.65f)
  val head = Offset(cx, shoulderL.y - unit * 0.72f)

  val handY = shoulderL.y - unit * (0.25f + p * 1.45f)
  val handL = Offset(cx - unit * (0.85f - p * 0.25f), handY)
  val handR = Offset(cx + unit * (0.85f - p * 0.25f), handY)
  val elbowL = Offset(cx - unit * (1.05f - p * 0.35f), (shoulderL.y + handY) * 0.5f + unit * 0.25f * (1f - p))
  val elbowR = Offset(cx + unit * (1.05f - p * 0.35f), (shoulderR.y + handY) * 0.5f + unit * 0.25f * (1f - p))

  drawBodyPart(hip, footL, bodyColor, strokeW)
  drawBodyPart(hip, footR, bodyColor, strokeW)
  drawBodyPart(Offset(cx, hip.y), Offset(cx, shoulderL.y), accent, strokeW * 1.2f)
  drawBodyPart(shoulderL, shoulderR, accent, strokeW)
  drawBodyPart(shoulderL, elbowL, bodyColor, strokeW)
  drawBodyPart(elbowL, handL, bodyColor, strokeW)
  drawBodyPart(shoulderR, elbowR, bodyColor, strokeW)
  drawBodyPart(elbowR, handR, bodyColor, strokeW)

  // Dumbbells
  drawLine(
    color = CyanPulse,
    start = Offset(handL.x - unit * 0.32f, handL.y),
    end = Offset(handL.x + unit * 0.32f, handL.y),
    strokeWidth = strokeW * 1.4f,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = CyanPulse,
    start = Offset(handR.x - unit * 0.32f, handR.y),
    end = Offset(handR.x + unit * 0.32f, handR.y),
    strokeWidth = strokeW * 1.4f,
    cap = StrokeCap.Round,
  )

  drawJoint(hip, accent, jointR)
  drawHead(head, unit * 0.42f, accent)
}

private fun DrawScope.drawBentOverRow(
  t: Float,
  w: Float,
  h: Float,
  floorY: Float,
  accent: Color,
  bodyColor: Color,
  strokeW: Float,
  jointR: Float,
) {
  val p = osc(t) // 0 = arms hanging down, 1 = rowed to ribs
  val unit = h * 0.12f
  val foot = Offset(w * 0.40f, floorY)
  val knee = Offset(w * 0.44f, floorY - unit * 1.25f)
  val hip = Offset(w * 0.36f, floorY - unit * 2.35f)
  val shoulder = Offset(w * 0.63f, hip.y - unit * 0.72f)
  val head = Offset(shoulder.x + unit * 0.55f, shoulder.y - unit * 0.30f)

  val hand = Offset(shoulder.x - p * unit * 0.35f, shoulder.y + unit * (1.75f - p * 1.15f))
  val elbow = Offset(shoulder.x - unit * (0.15f + p * 0.75f), shoulder.y + unit * (0.88f - p * 0.95f))

  drawBodyPart(foot, knee, bodyColor, strokeW)
  drawBodyPart(knee, hip, bodyColor, strokeW)
  drawBodyPart(hip, shoulder, accent, strokeW * 1.15f)
  drawBodyPart(shoulder, elbow, bodyColor, strokeW)
  drawBodyPart(elbow, hand, bodyColor, strokeW)
  drawLine(
    color = CyanPulse,
    start = Offset(hand.x - unit * 0.3f, hand.y),
    end = Offset(hand.x + unit * 0.3f, hand.y),
    strokeWidth = strokeW * 1.4f,
    cap = StrokeCap.Round,
  )
  drawJoint(hip, accent, jointR)
  drawJoint(shoulder, accent, jointR)
  drawHead(head, unit * 0.40f, accent)
}

private fun DrawScope.drawGluteBridge(
  t: Float,
  w: Float,
  h: Float,
  floorY: Float,
  accent: Color,
  bodyColor: Color,
  strokeW: Float,
  jointR: Float,
) {
  val p = osc(t) // 0 = hips on floor, 1 = bridge peak
  val unit = w.coerceAtMost(h * 1.3f) * 0.12f
  val shoulder = Offset(w * 0.32f, floorY - strokeW * 0.6f)
  val head = Offset(w * 0.21f, floorY - unit * 0.35f)
  val foot = Offset(w * 0.76f, floorY - strokeW * 0.4f)
  val knee = Offset(w * 0.64f, floorY - unit * 1.25f)
  val hip = Offset(w * 0.49f, floorY - strokeW * 0.6f - p * unit * 1.05f)

  drawBodyPart(shoulder, hip, accent, strokeW * 1.15f)
  drawBodyPart(hip, knee, bodyColor, strokeW)
  drawBodyPart(knee, foot, bodyColor, strokeW)
  drawJoint(hip, accent, jointR)
  drawJoint(knee, CyanPulse, jointR)
  drawHead(head, unit * 0.38f, accent)
}

private fun DrawScope.drawPlankHold(
  t: Float,
  w: Float,
  h: Float,
  floorY: Float,
  accent: Color,
  bodyColor: Color,
  strokeW: Float,
  jointR: Float,
) {
  val breath = sin(2f * PI.toFloat() * t) * 3.dp.toPx()
  val unit = w.coerceAtMost(h * 1.3f) * 0.12f
  val foot = Offset(w * 0.20f, floorY - strokeW * 0.4f)
  val elbow = Offset(w * 0.68f, floorY - strokeW * 0.4f)
  val hand = Offset(w * 0.78f, floorY - strokeW * 0.4f)
  val shoulder = Offset(w * 0.68f, floorY - unit * 1.0f + breath * 0.5f)
  val hip = Offset(w * 0.44f, floorY - unit * 0.88f + breath)
  val head = Offset(shoulder.x + unit * 0.68f, shoulder.y - unit * 0.18f)

  // Alignment dashed-like guide
  drawLine(
    color = CyanPulse.copy(alpha = 0.45f),
    start = foot,
    end = shoulder,
    strokeWidth = strokeW * 0.4f,
    cap = StrokeCap.Round,
  )

  drawBodyPart(foot, hip, bodyColor, strokeW)
  drawBodyPart(hip, shoulder, accent, strokeW * 1.15f)
  drawBodyPart(shoulder, elbow, bodyColor, strokeW)
  drawBodyPart(elbow, hand, bodyColor, strokeW)
  drawJoint(hip, accent, jointR)
  drawJoint(shoulder, accent, jointR)
  drawHead(head, unit * 0.38f, accent)
}

private fun DrawScope.drawHighKnees(
  t: Float,
  w: Float,
  h: Float,
  floorY: Float,
  accent: Color,
  bodyColor: Color,
  strokeW: Float,
  jointR: Float,
) {
  val phase = sin(2f * PI.toFloat() * t) // -1 to 1 alternating legs
  val unit = h * 0.115f
  val cx = w * 0.5f
  val bounce = kotlin.math.abs(phase) * unit * 0.18f
  val hip = Offset(cx, floorY - unit * 2.4f - bounce)
  val shoulder = Offset(cx + unit * 0.1f, hip.y - unit * 1.65f)
  val head = Offset(shoulder.x + unit * 0.08f, shoulder.y - unit * 0.7f)

  val leftLift = phase.coerceAtLeast(0f)
  val rightLift = (-phase).coerceAtLeast(0f)

  val kneeL = Offset(cx - unit * 0.25f + leftLift * unit * 0.65f, hip.y + unit * (1.2f - leftLift * 1.15f))
  val footL = Offset(kneeL.x - leftLift * unit * 0.2f, floorY - leftLift * unit * 1.15f)

  val kneeR = Offset(cx + unit * 0.25f + rightLift * unit * 0.65f, hip.y + unit * (1.2f - rightLift * 1.15f))
  val footR = Offset(kneeR.x - rightLift * unit * 0.2f, floorY - rightLift * unit * 1.15f)

  val armFwd = Offset(shoulder.x + unit * 0.75f * (0.5f + rightLift * 0.5f), shoulder.y + unit * (0.9f - rightLift * 0.65f))
  val armBack = Offset(shoulder.x - unit * 0.75f * (0.5f + leftLift * 0.5f), shoulder.y + unit * (0.9f - leftLift * 0.65f))

  drawBodyPart(hip, kneeL, bodyColor, strokeW)
  drawBodyPart(kneeL, footL, bodyColor, strokeW)
  drawBodyPart(hip, kneeR, bodyColor.copy(alpha = 0.7f), strokeW)
  drawBodyPart(kneeR, footR, bodyColor.copy(alpha = 0.7f), strokeW)
  drawBodyPart(hip, shoulder, accent, strokeW * 1.15f)
  drawBodyPart(shoulder, armFwd, bodyColor, strokeW)
  drawBodyPart(shoulder, armBack, bodyColor.copy(alpha = 0.7f), strokeW)
  drawJoint(hip, accent, jointR)
  drawHead(head, unit * 0.40f, accent)
}

private fun DrawScope.drawMountainClimbers(
  t: Float,
  w: Float,
  h: Float,
  floorY: Float,
  accent: Color,
  bodyColor: Color,
  strokeW: Float,
  jointR: Float,
) {
  val phase = sin(2f * PI.toFloat() * t)
  val leftDrive = ((phase + 1f) * 0.5f)
  val rightDrive = 1f - leftDrive
  val unit = w.coerceAtMost(h * 1.3f) * 0.12f

  val hand = Offset(w * 0.72f, floorY - strokeW * 0.4f)
  val shoulder = Offset(w * 0.68f, floorY - unit * 1.55f)
  val hip = Offset(w * 0.36f, floorY - unit * 1.25f)
  val head = Offset(shoulder.x + unit * 0.6f, shoulder.y - unit * 0.25f)

  val kneeL = Offset(hip.x + leftDrive * unit * 1.3f, hip.y + unit * 0.55f)
  val footL = Offset(w * 0.18f + leftDrive * unit * 1.7f, floorY - leftDrive * unit * 0.25f)

  val kneeR = Offset(hip.x + rightDrive * unit * 1.3f, hip.y + unit * 0.55f)
  val footR = Offset(w * 0.18f + rightDrive * unit * 1.7f, floorY - rightDrive * unit * 0.25f)

  drawBodyPart(hip, kneeR, bodyColor.copy(alpha = 0.6f), strokeW)
  drawBodyPart(kneeR, footR, bodyColor.copy(alpha = 0.6f), strokeW)
  drawBodyPart(hip, kneeL, bodyColor, strokeW)
  drawBodyPart(kneeL, footL, bodyColor, strokeW)
  drawBodyPart(hip, shoulder, accent, strokeW * 1.15f)
  drawBodyPart(shoulder, hand, bodyColor, strokeW)
  drawJoint(hip, accent, jointR)
  drawJoint(shoulder, accent, jointR)
  drawHead(head, unit * 0.38f, accent)
}

private fun DrawScope.drawBurpees(
  t: Float,
  w: Float,
  h: Float,
  floorY: Float,
  accent: Color,
  bodyColor: Color,
  strokeW: Float,
  jointR: Float,
) {
  val unit = h * 0.11f
  // 4-phase burpee: 0..0.25 jump/stand, 0.25..0.5 squat, 0.5..0.75 plank, 0.75..1.0 rise
  val cx = w * 0.5f
  when {
    t < 0.25f -> {
      val jumpP = sin((t / 0.25f) * PI.toFloat())
      val lift = jumpP * unit * 0.85f
      val foot = Offset(cx, floorY - lift)
      val hip = Offset(cx, foot.y - unit * 2.2f)
      val shoulder = Offset(cx, hip.y - unit * 1.6f)
      val head = Offset(cx, shoulder.y - unit * 0.7f)
      val hand = Offset(cx + unit * 0.2f, shoulder.y - unit * 1.4f)
      drawBodyPart(foot, hip, bodyColor, strokeW)
      drawBodyPart(hip, shoulder, accent, strokeW * 1.15f)
      drawBodyPart(shoulder, hand, bodyColor, strokeW)
      drawJoint(hip, accent, jointR)
      drawHead(head, unit * 0.40f, accent)
    }
    t < 0.50f -> {
      val p = (t - 0.25f) / 0.25f
      val foot = Offset(cx - unit * 0.2f, floorY)
      val knee = Offset(cx + unit * 0.55f, floorY - unit * 1.0f)
      val hip = Offset(cx - unit * 0.65f, floorY - unit * (1.7f - p * 0.7f))
      val shoulder = Offset(cx + unit * 0.35f, hip.y - unit * (1.1f - p * 0.5f))
      val hand = Offset(cx + unit * 0.55f, floorY - (1f - p) * unit * 0.6f)
      val head = Offset(shoulder.x + unit * 0.3f, shoulder.y - unit * 0.5f)
      drawBodyPart(foot, knee, bodyColor, strokeW)
      drawBodyPart(knee, hip, bodyColor, strokeW)
      drawBodyPart(hip, shoulder, accent, strokeW * 1.15f)
      drawBodyPart(shoulder, hand, bodyColor, strokeW)
      drawJoint(hip, accent, jointR)
      drawHead(head, unit * 0.38f, accent)
    }
    t < 0.78f -> {
      val foot = Offset(w * 0.24f, floorY - strokeW * 0.4f)
      val hand = Offset(w * 0.74f, floorY - strokeW * 0.4f)
      val shoulder = Offset(w * 0.70f, floorY - unit * 1.55f)
      val hip = Offset(w * 0.47f, floorY - unit * 0.98f)
      val head = Offset(shoulder.x + unit * 0.55f, shoulder.y - unit * 0.25f)
      drawBodyPart(foot, hip, bodyColor, strokeW)
      drawBodyPart(hip, shoulder, accent, strokeW * 1.15f)
      drawBodyPart(shoulder, hand, bodyColor, strokeW)
      drawJoint(hip, accent, jointR)
      drawHead(head, unit * 0.38f, accent)
    }
    else -> {
      val p = (t - 0.78f) / 0.22f
      val foot = Offset(cx, floorY)
      val hip = Offset(cx - (1f - p) * unit * 0.5f, floorY - unit * (1.1f + p * 1.2f))
      val shoulder = Offset(cx, hip.y - unit * (0.9f + p * 0.7f))
      val head = Offset(cx, shoulder.y - unit * 0.7f)
      val hand = Offset(cx + unit * 0.25f, shoulder.y - unit * (0.3f + p * 1.0f))
      drawBodyPart(foot, hip, bodyColor, strokeW)
      drawBodyPart(hip, shoulder, accent, strokeW * 1.15f)
      drawBodyPart(shoulder, hand, bodyColor, strokeW)
      drawJoint(hip, accent, jointR)
      drawHead(head, unit * 0.40f, accent)
    }
  }
}

private fun DrawScope.drawLunges(
  t: Float,
  w: Float,
  h: Float,
  floorY: Float,
  accent: Color,
  bodyColor: Color,
  strokeW: Float,
  jointR: Float,
) {
  val p = osc(t) // 0 = standing, 1 = deep reverse lunge
  val unit = h * 0.115f
  val cx = w * 0.5f

  val hip = Offset(cx, floorY - unit * (2.45f - p * 0.95f))
  val shoulder = Offset(cx + p * unit * 0.1f, hip.y - unit * 1.65f)
  val head = Offset(shoulder.x, shoulder.y - unit * 0.7f)

  val frontFoot = Offset(cx + p * unit * 0.85f, floorY)
  val frontKnee = Offset(cx + p * unit * 0.95f, floorY - unit * (1.25f - p * 0.15f))

  val backFoot = Offset(cx - p * unit * 1.25f, floorY - p * unit * 0.15f)
  val backKnee = Offset(cx - p * unit * 0.75f, floorY - unit * (1.25f - p * 0.85f))

  val hand = Offset(shoulder.x + unit * 0.3f, shoulder.y + unit * 0.8f)

  drawBodyPart(hip, backKnee, bodyColor.copy(alpha = 0.75f), strokeW)
  drawBodyPart(backKnee, backFoot, bodyColor.copy(alpha = 0.75f), strokeW)
  drawBodyPart(hip, frontKnee, bodyColor, strokeW)
  drawBodyPart(frontKnee, frontFoot, bodyColor, strokeW)
  drawBodyPart(hip, shoulder, accent, strokeW * 1.15f)
  drawBodyPart(shoulder, hand, bodyColor, strokeW)
  drawJoint(hip, accent, jointR)
  drawJoint(frontKnee, CyanPulse, jointR)
  drawHead(head, unit * 0.42f, accent)
}

private fun DrawScope.drawBicycleCrunch(
  t: Float,
  w: Float,
  h: Float,
  floorY: Float,
  accent: Color,
  bodyColor: Color,
  strokeW: Float,
  jointR: Float,
) {
  val phase = sin(2f * PI.toFloat() * t)
  val p = (phase + 1f) * 0.5f
  val unit = w.coerceAtMost(h * 1.3f) * 0.12f

  val hip = Offset(w * 0.45f, floorY - strokeW * 0.6f)
  val shoulder = Offset(w * 0.28f + p * unit * 0.35f, floorY - unit * (0.7f + p * 0.35f))
  val head = Offset(shoulder.x - unit * 0.45f, shoulder.y - unit * 0.38f)
  val elbow = Offset(shoulder.x + unit * 0.55f + p * unit * 0.3f, shoulder.y - unit * 0.35f)

  val kneeA = Offset(hip.x + unit * (0.4f + (1f - p) * 0.75f), hip.y - unit * (1.1f - (1f - p) * 0.5f))
  val footA = Offset(kneeA.x + unit * (0.5f + (1f - p) * 0.75f), kneeA.y + unit * 0.15f)

  val kneeB = Offset(hip.x + unit * (0.4f + p * 0.75f), hip.y - unit * (1.1f - p * 0.5f))
  val footB = Offset(kneeB.x + unit * (0.5f + p * 0.75f), kneeB.y + unit * 0.15f)

  drawBodyPart(hip, kneeB, bodyColor.copy(alpha = 0.6f), strokeW)
  drawBodyPart(kneeB, footB, bodyColor.copy(alpha = 0.6f), strokeW)
  drawBodyPart(hip, kneeA, bodyColor, strokeW)
  drawBodyPart(kneeA, footA, bodyColor, strokeW)
  drawBodyPart(hip, shoulder, accent, strokeW * 1.15f)
  drawBodyPart(head, elbow, bodyColor, strokeW * 0.85f)
  drawJoint(hip, accent, jointR)
  drawHead(head, unit * 0.38f, accent)
}

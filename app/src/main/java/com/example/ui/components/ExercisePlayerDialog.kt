package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ExerciseItem
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.SlateCard
import kotlinx.coroutines.delay

@Composable
fun ExercisePlayerDialog(
  exercise: ExerciseItem,
  accentColor: Color,
  isCompleted: Boolean,
  onMarkCompleted: () -> Unit,
  onDismiss: () -> Unit,
) {
  var isPlaying by remember(exercise.id) { mutableStateOf(true) }
  var currentSet by remember(exercise.id) { mutableIntStateOf(1) }
  var isRestPhase by remember(exercise.id) { mutableStateOf(false) }
  var secondsRemaining by remember(exercise.id) { mutableIntStateOf(exercise.timerSeconds) }

  LaunchedEffect(exercise.id, isPlaying, isRestPhase, currentSet) {
    while (isPlaying) {
      delay(1000L)
      if (secondsRemaining > 1) {
        secondsRemaining -= 1
      } else {
        if (!isRestPhase) {
          if (currentSet < exercise.sets) {
            isRestPhase = true
            secondsRemaining = exercise.restSeconds
          } else {
            isPlaying = false
            secondsRemaining = 0
            if (!isCompleted) onMarkCompleted()
          }
        } else {
          isRestPhase = false
          currentSet += 1
          secondsRemaining = exercise.timerSeconds
        }
      }
    }
  }

  val totalPhaseSeconds = if (isRestPhase) exercise.restSeconds else exercise.timerSeconds
  val progress =
    if (totalPhaseSeconds > 0) {
      (totalPhaseSeconds - secondsRemaining).toFloat() / totalPhaseSeconds.toFloat()
    } else {
      1f
    }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      shape = MaterialTheme.shapes.extraLarge,
      color = MaterialTheme.colorScheme.background,
      border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
    ) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = exercise.type.displayTag.uppercase(),
              style = MaterialTheme.typography.labelMedium,
              color = accentColor,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = exercise.name,
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("close_exercise_player"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close exercise player",
            )
          }
        }

        // Animated Live Exercise Stage
        Surface(
          shape = MaterialTheme.shapes.large,
          color = DeepObsidian,
          border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth().height(250.dp),
        ) {
          Box(modifier = Modifier.fillMaxSize()) {
            ExerciseAnimationCanvas(
              exerciseType = exercise.type,
              accentColor = if (isRestPhase) CyanPulse else accentColor,
              isPlaying = isPlaying && !isRestPhase,
              isCompactPreview = false,
            )

            Surface(
              color = SlateCard.copy(alpha = 0.88f),
              shape = RoundedCornerShape(50),
              modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
            ) {
              Text(
                text =
                  if (isRestPhase) "REST · Set $currentSet done"
                  else "SET $currentSet / ${exercise.sets} · ${exercise.repsOrDuration}",
                style = MaterialTheme.typography.labelMedium,
                color = if (isRestPhase) CyanPulse else accentColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }

            Surface(
              color = SlateCard.copy(alpha = 0.9f),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
            ) {
              Text(
                text = "${secondsRemaining}s",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          }
        }

        LinearProgressIndicator(
          progress = { progress.coerceIn(0f, 1f) },
          color = if (isRestPhase) CyanPulse else accentColor,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
        )

        // Player Controls
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Button(
            onClick = { isPlaying = !isPlaying },
            colors =
              ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = DeepObsidian,
              ),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.weight(1f).height(50.dp).testTag("play_pause_exercise_button"),
          ) {
            Icon(
              imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
              contentDescription = if (isPlaying) "Pause animation" else "Play animation",
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isPlaying) "Pause" else "Resume")
          }

          OutlinedButton(
            onClick = {
              if (currentSet < exercise.sets) {
                isRestPhase = false
                currentSet += 1
                secondsRemaining = exercise.timerSeconds
              } else {
                currentSet = 1
                isRestPhase = false
                secondsRemaining = exercise.timerSeconds
              }
            },
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.height(50.dp),
          ) {
            Icon(imageVector = Icons.Default.SkipNext, contentDescription = "Next set")
            Spacer(modifier = Modifier.width(4.dp))
            Text("Next Set")
          }

          IconButton(
            onClick = {
              currentSet = 1
              isRestPhase = false
              secondsRemaining = exercise.timerSeconds
              isPlaying = true
            },
            modifier = Modifier.size(50.dp),
          ) {
            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset timer")
          }
        }

        // Breathing Cue
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Default.Air,
              contentDescription = "Breathing cue",
              tint = CyanPulse,
            )
            Column {
              Text(
                text = "Breathing & Tempo",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = exercise.breathingCue,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        // Form Steps
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Proper Form Guide",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          exercise.steps.forEachIndexed { idx, step ->
            Row(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Box(
                modifier =
                  Modifier.size(24.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "${idx + 1}",
                  style = MaterialTheme.typography.labelMedium,
                  color = accentColor,
                  fontWeight = FontWeight.Bold,
                )
              }
              Text(
                text = step,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        Button(
          onClick = {
            if (!isCompleted) onMarkCompleted()
            onDismiss()
          },
          colors =
            ButtonDefaults.buttonColors(
              containerColor =
                if (isCompleted) MaterialTheme.colorScheme.surfaceVariant else accentColor,
              contentColor =
                if (isCompleted) MaterialTheme.colorScheme.onSurface else DeepObsidian,
            ),
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("complete_exercise_button"),
        ) {
          Icon(imageVector = Icons.Default.Check, contentDescription = null)
          Spacer(modifier = Modifier.width(8.dp))
          Text(if (isCompleted) "Completed · Back to Routine" else "Mark Exercise Complete")
        }
      }
    }
  }
}

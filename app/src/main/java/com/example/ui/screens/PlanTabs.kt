package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.model.ExerciseItem
import com.example.model.FitnessGoal
import com.example.model.FitnessPlan
import com.example.model.ScheduleCategory
import com.example.ui.components.ExerciseAnimationCanvas
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.GainEmerald

@Composable
fun OverviewTab(
  plan: FitnessPlan,
  accentColor: Color,
  waterGlasses: Int,
  onAdjustWater: (Int) -> Unit,
  onNavigateToExercises: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val targetGlasses = (plan.metrics.waterLiters / 0.25).toInt().coerceAtLeast(8)

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Daily Target Summary Card
    item {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.55f)),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text = "DAILY CALORIE TARGET",
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "${plan.metrics.targetCalories} kcal",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Surface(
              color = accentColor.copy(alpha = 0.16f),
              shape = RoundedCornerShape(14.dp),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.End,
              ) {
                Text(
                  text = "BMI ${plan.metrics.bmi}",
                  style = MaterialTheme.typography.titleMedium,
                  color = accentColor,
                )
                Text(
                  text = plan.metrics.bmiCategory,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }

          Text(
            text = plan.metrics.calorieDeltaLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            MacroChip(
              label = "Protein",
              grams = "${plan.metrics.proteinGrams}g",
              color = accentColor,
              modifier = Modifier.weight(1f),
            )
            MacroChip(
              label = "Carbs",
              grams = "${plan.metrics.carbsGrams}g",
              color = CyanPulse,
              modifier = Modifier.weight(1f),
            )
            MacroChip(
              label = "Fats",
              grams = "${plan.metrics.fatsGrams}g",
              color = AmberGold,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }

    // Interactive Water Tracker
    item {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Default.LocalDrink,
                contentDescription = "Water tracker",
                tint = CyanPulse,
              )
              Column {
                Text(
                  text = "Hydration Tracker",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "$waterGlasses / $targetGlasses glasses (250 ml each)",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = { onAdjustWater(-1) },
                modifier = Modifier.testTag("water_minus_button"),
              ) {
                Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease water")
              }
              IconButton(
                onClick = { onAdjustWater(1) },
                modifier = Modifier.testTag("water_plus_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.Add,
                  contentDescription = "Add water glass",
                  tint = CyanPulse,
                )
              }
            }
          }

          LinearProgressIndicator(
            progress = { (waterGlasses.toFloat() / targetGlasses.toFloat()).coerceIn(0f, 1f) },
            color = CyanPulse,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
          )
        }
      }
    }

    // Core Methods & Science Section
    item {
      Text(
        text =
          if (plan.goal == FitnessGoal.WEIGHT_GAIN) "Proven Weight Gain Methods"
          else "Core Weight Loss Principles",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }

    items(plan.methods, key = { it.id }) { method ->
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = method.title,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
            Surface(
              color = accentColor.copy(alpha = 0.16f),
              shape = RoundedCornerShape(50),
            ) {
              Text(
                text = method.highlight,
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
          Text(
            text = method.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    // Weekly Split Card
    item {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "Weekly Training Rhythm",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          plan.weeklySplit.forEach { dayLine ->
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(accentColor))
              Text(
                text = dayLine,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
          Button(
            onClick = onNavigateToExercises,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = DeepObsidian,
              ),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth().height(48.dp),
          ) {
            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Jump to Animated Exercises")
          }
        }
      }
    }
  }
}

@Composable
private fun MacroChip(
  label: String,
  grams: String,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceVariant,
    border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = grams,
        style = MaterialTheme.typography.titleMedium,
        color = color,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun TimetableTab(
  plan: FitnessPlan,
  accentColor: Color,
  completedIds: Set<String>,
  onToggleComplete: (String) -> Unit,
  onResetDay: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedCategory by remember { mutableStateOf<ScheduleCategory?>(null) }
  val filteredItems =
    remember(plan.schedule, selectedCategory) {
      if (selectedCategory == null) plan.schedule
      else plan.schedule.filter { it.category == selectedCategory }
    }
  val doneCount = plan.schedule.count { it.id in completedIds }

  Column(modifier = modifier.fillMaxSize()) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "Full-Day Timetable",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "$doneCount of ${plan.schedule.size} daily milestones checked",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        TextButton(onClick = onResetDay) {
          Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = "Reset checklist",
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("Reset")
        }
      }

      LinearProgressIndicator(
        progress = {
          if (plan.schedule.isEmpty()) 0f
          else doneCount.toFloat() / plan.schedule.size.toFloat()
        },
        color = accentColor,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
      )

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = selectedCategory == null,
          onClick = { selectedCategory = null },
          label = { Text("All") },
        )
        ScheduleCategory.entries.forEach { cat ->
          FilterChip(
            selected = selectedCategory == cat,
            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
            label = { Text(cat.label) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = accentColor.copy(alpha = 0.2f),
                selectedLabelColor = accentColor,
              ),
          )
        }
      }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(filteredItems, key = { it.id }) { item ->
        val isDone = item.id in completedIds
        val cardColor by
          animateColorAsState(
            targetValue =
              if (isDone) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
              else MaterialTheme.colorScheme.surface,
            label = "schedule_bg",
          )

        val categoryIcon =
          when (item.category) {
            ScheduleCategory.HYDRATION -> Icons.Default.LocalDrink
            ScheduleCategory.MEAL -> Icons.Default.Restaurant
            ScheduleCategory.WORKOUT -> Icons.Default.DirectionsRun
            ScheduleCategory.RECOVERY -> Icons.Default.Nightlight
          }

        Card(
          modifier =
            Modifier.fillMaxWidth()
              .clickable { onToggleComplete(item.id) }
              .testTag("schedule_item_${item.id}"),
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = cardColor),
          border =
            BorderStroke(
              1.dp,
              if (isDone) accentColor.copy(alpha = 0.6f)
              else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
            ),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector =
                if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
              contentDescription = if (isDone) "Completed" else "Mark done",
              tint = if (isDone) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(26.dp),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Surface(
                  color = accentColor.copy(alpha = 0.14f),
                  shape = RoundedCornerShape(6.dp),
                ) {
                  Text(
                    text = item.time,
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                  )
                }
                Icon(
                  imageVector = categoryIcon,
                  contentDescription = item.category.label,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(15.dp),
                )
                Text(
                  text = item.category.label,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun DietChartTab(
  plan: FitnessPlan,
  accentColor: Color,
  completedIds: Set<String>,
  swappedMealIds: Set<String>,
  onToggleComplete: (String) -> Unit,
  onSwapMeal: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val consumedCals =
    plan.dietChart.filter { it.id in completedIds }.sumOf { it.calories }
  val targetCals = plan.metrics.targetCalories

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Daily Meal Intake",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "$consumedCals / $targetCals kcal",
              style = MaterialTheme.typography.titleMedium,
              color = accentColor,
              fontWeight = FontWeight.Bold,
            )
          }
          LinearProgressIndicator(
            progress = {
              if (targetCals == 0) 0f else (consumedCals.toFloat() / targetCals.toFloat()).coerceIn(0f, 1f)
            },
            color = accentColor,
            trackColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
          )
          Text(
            text = "Tap any meal to log it, or press Swap Option to switch between Primary & Alternate recipes.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    items(plan.dietChart, key = { it.id }) { meal ->
      val isSwapped = meal.id in swappedMealIds
      val isDone = meal.id in completedIds
      val option = if (isSwapped) meal.alternateOption else meal.primaryOption

      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border =
          BorderStroke(
            1.dp,
            if (isDone) accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
          ),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${meal.time} · ${meal.mealSlot}",
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = option.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Surface(
              color = accentColor.copy(alpha = 0.16f),
              shape = RoundedCornerShape(10.dp),
            ) {
              Text(
                text = "${meal.calories} kcal",
                style = MaterialTheme.typography.labelLarge,
                color = accentColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "P: ${meal.proteinG}g",
              style = MaterialTheme.typography.labelMedium,
              color = GainEmerald,
            )
            Text(
              text = "C: ${meal.carbsG}g",
              style = MaterialTheme.typography.labelMedium,
              color = CyanPulse,
            )
            Text(
              text = "F: ${meal.fatsG}g",
              style = MaterialTheme.typography.labelMedium,
              color = AmberGold,
            )
          }

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            option.items.forEach { food ->
              Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text("•", color = accentColor, style = MaterialTheme.typography.bodyMedium)
                Text(
                  text = food,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }

          Text(
            text = option.prepNote,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = { onSwapMeal(meal.id) },
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.weight(1f).height(48.dp).testTag("swap_meal_${meal.id}"),
            ) {
              Icon(
                imageVector = Icons.Default.SwapHoriz,
                contentDescription = "Swap meal option",
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(if (isSwapped) "Primary" else "Swap Option")
            }

            Button(
              onClick = { onToggleComplete(meal.id) },
              colors =
                ButtonDefaults.buttonColors(
                  containerColor =
                    if (isDone) MaterialTheme.colorScheme.surfaceVariant else accentColor,
                  contentColor =
                    if (isDone) MaterialTheme.colorScheme.onSurface else DeepObsidian,
                ),
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.weight(1f).height(48.dp).testTag("log_meal_${meal.id}"),
            ) {
              Icon(
                imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.Check,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(if (isDone) "Logged" else "Mark Eaten")
            }
          }
        }
      }
    }
  }
}

@Composable
fun WorkoutsTab(
  plan: FitnessPlan,
  accentColor: Color,
  completedIds: Set<String>,
  onOpenExercise: (ExerciseItem) -> Unit,
  onToggleComplete: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val doneCount = plan.exercises.count { it.id in completedIds }
  val totalCalories = plan.exercises.sumOf { it.caloriesBurned }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text =
                  if (plan.goal == FitnessGoal.WEIGHT_GAIN) "Muscle & Strength Routine"
                  else "Fat-Burn HIIT & Core Routine",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "$doneCount/${plan.exercises.size} completed · ~$totalCalories kcal session",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          plan.exercises.firstOrNull()?.let { firstEx ->
            Button(
              onClick = { onOpenExercise(firstEx) },
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = accentColor,
                  contentColor = DeepObsidian,
                ),
              shape = MaterialTheme.shapes.medium,
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_first_exercise"),
            ) {
              Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text("Start Animated Guided Workout")
            }
          }
        }
      }
    }

    items(plan.exercises, key = { it.id }) { exercise ->
      val isDone = exercise.id in completedIds

      Card(
        modifier =
          Modifier.fillMaxWidth()
            .clickable { onOpenExercise(exercise) }
            .testTag("exercise_card_${exercise.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border =
          BorderStroke(
            1.2.dp,
            if (isDone) accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
          ),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          // Live Animated Mini Preview on every Exercise Card!
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = DeepObsidian,
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
            modifier = Modifier.size(94.dp),
          ) {
            ExerciseAnimationCanvas(
              exerciseType = exercise.type,
              accentColor = accentColor,
              isPlaying = true,
              isCompactPreview = true,
            )
          }

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Text(
              text = exercise.type.displayTag.uppercase(),
              style = MaterialTheme.typography.labelMedium,
              color = accentColor,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = exercise.name,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "${exercise.sets} sets × ${exercise.repsOrDuration} · Rest ${exercise.restSeconds}s",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "${exercise.targetMuscles} · ~${exercise.caloriesBurned} kcal",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                onClick = { onOpenExercise(exercise) },
                color = accentColor.copy(alpha = 0.16f),
                shape = RoundedCornerShape(50),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Open animation player",
                    tint = accentColor,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = "Animate & Timer",
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }

              IconButton(
                onClick = { onToggleComplete(exercise.id) },
                modifier = Modifier.testTag("toggle_exercise_${exercise.id}"),
              ) {
                Icon(
                  imageVector =
                    if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                  contentDescription = if (isDone) "Exercise done" else "Mark exercise done",
                  tint = if (isDone) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }
  }
}

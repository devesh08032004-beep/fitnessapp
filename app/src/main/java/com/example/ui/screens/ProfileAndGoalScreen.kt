package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ActivityLevel
import com.example.model.BiologicalSex
import com.example.model.FitnessGoal
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.GainEmerald
import com.example.ui.theme.GainEmeraldBright
import com.example.ui.theme.LossCoral
import com.example.ui.theme.LossCoralBright
import com.example.viewmodel.PeakFormUiState

@Composable
fun ProfileAndGoalScreen(
  uiState: PeakFormUiState,
  onAgeChanged: (String) -> Unit,
  onWeightChanged: (String) -> Unit,
  onHeightCmChanged: (String) -> Unit,
  onHeightFeetChanged: (String) -> Unit,
  onHeightInchesChanged: (String) -> Unit,
  onToggleWeightUnit: (Boolean) -> Unit,
  onToggleHeightUnit: (Boolean) -> Unit,
  onSexChanged: (BiologicalSex) -> Unit,
  onActivityChanged: (ActivityLevel) -> Unit,
  onUnlockClicked: () -> Unit,
  onSelectGoal: (FitnessGoal) -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val textToolbar = LocalTextToolbar.current

  fun clearInputsFocus() {
    if (textToolbar.status == TextToolbarStatus.Shown) {
      textToolbar.hide()
    }
    focusManager.clearFocus(force = true)
    keyboardController?.hide()
  }

  DisposableEffect(Unit) {
    onDispose {
      if (textToolbar.status == TextToolbarStatus.Shown) {
        textToolbar.hide()
      }
    }
  }

  Box(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 760.dp)
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .padding(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Hero Header with 18+ badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier.size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                  Brush.linearGradient(listOf(GainEmerald, CyanPulse))
                ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Default.FitnessCenter,
              contentDescription = "Fitness Forum emblem",
              tint = DeepObsidian,
              modifier = Modifier.size(24.dp),
            )
          }
          Column {
            Text(
              text = "Fitness Forum",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "Body Metrics & Goal Planner",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Surface(
          color =
            if (uiState.isUnderageBlocked) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(50),
          border =
            BorderStroke(
              1.dp,
              if (uiState.isUnderageBlocked) MaterialTheme.colorScheme.error
              else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
            ),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Default.Shield,
              contentDescription = "Age requirement 18 plus",
              tint =
                if (uiState.isUnderageBlocked) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "18+ ONLY",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color =
                if (uiState.isUnderageBlocked) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }

      // Main Body Profile Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "Your Adult Fitness Profile",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Start by selecting Boy or Girl, then enter your age (18+), weight, and height to unlock Weight Gain or Weight Loss plans.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          // Boy / Girl Selector right at the start
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "Are you a Boy or Girl?",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              BiologicalSex.entries.forEach { sexOption ->
                val isSelected = uiState.sex == sexOption
                val accent = if (sexOption == BiologicalSex.MALE) CyanPulse else LossCoralBright
                Surface(
                  onClick = { onSexChanged(sexOption) },
                  shape = MaterialTheme.shapes.medium,
                  color =
                    if (isSelected) accent.copy(alpha = 0.16f)
                    else MaterialTheme.colorScheme.surfaceVariant,
                  border =
                    BorderStroke(
                      width = if (isSelected) 2.dp else 1.dp,
                      color =
                        if (isSelected) accent
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                    ),
                  modifier =
                    Modifier.weight(1f)
                      .height(58.dp)
                      .testTag(
                        if (sexOption == BiologicalSex.MALE) "sex_boy_button"
                        else "sex_girl_button"
                      ),
                ) {
                  Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector =
                        if (sexOption == BiologicalSex.MALE) Icons.Default.Male
                        else Icons.Default.Female,
                      contentDescription = sexOption.label,
                      tint =
                        if (isSelected) accent
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = sexOption.label,
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                      color =
                        if (isSelected) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }

          // Age Input
          OutlinedTextField(
            value = uiState.ageText,
            onValueChange = onAgeChanged,
            label = { Text("Age (18+ years required)") },
            placeholder = { Text("e.g. 24") },
            leadingIcon = {
              Icon(imageVector = Icons.Default.Person, contentDescription = "Age")
            },
            trailingIcon = {
              val ageNum = uiState.ageText.toIntOrNull()
              if (ageNum != null) {
                if (ageNum >= 18) {
                  Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Age verified 18+",
                    tint = GainEmerald,
                  )
                } else {
                  Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Under 18 restricted",
                    tint = MaterialTheme.colorScheme.error,
                  )
                }
              }
            },
            isError = uiState.isUnderageBlocked,
            singleLine = true,
            keyboardOptions =
              KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next,
              ),
            keyboardActions =
              KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            shape = MaterialTheme.shapes.medium,
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
              ),
            modifier = Modifier.fillMaxWidth().testTag("age_input"),
          )

          // Strict 18+ Blocker Banner
          AnimatedVisibility(
            visible = uiState.isUnderageBlocked,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
          ) {
            Surface(
              color = MaterialTheme.colorScheme.errorContainer,
              shape = MaterialTheme.shapes.medium,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
              modifier = Modifier.fillMaxWidth().testTag("underage_warning_banner"),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Icon(
                  imageVector = Icons.Default.Lock,
                  contentDescription = "Restricted for under 18",
                  tint = MaterialTheme.colorScheme.error,
                  modifier = Modifier.padding(top = 2.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(
                    text = "Adults Only (18+ Required)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                  )
                  Text(
                    text =
                      "Fitness Forum's calorie surplus/deficit targets, structured diet charts, and intense exercise plans are strictly built for adults aged 18 and older. Please consult a parent or pediatric physician for youth nutrition guidance.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                  )
                }
              }
            }
          }

          // Weight Input + Unit Toggle
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Current Weight",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                  selected = !uiState.useLbs,
                  onClick = { onToggleWeightUnit(false) },
                  label = { Text("kg") },
                  modifier = Modifier.testTag("unit_kg_chip"),
                )
                FilterChip(
                  selected = uiState.useLbs,
                  onClick = { onToggleWeightUnit(true) },
                  label = { Text("lbs") },
                  modifier = Modifier.testTag("unit_lbs_chip"),
                )
              }
            }

            OutlinedTextField(
              value = uiState.weightText,
              onValueChange = onWeightChanged,
              label = { Text(if (uiState.useLbs) "Weight (lbs)" else "Weight (kg)") },
              placeholder = { Text(if (uiState.useLbs) "e.g. 145" else "e.g. 65") },
              leadingIcon = {
                Icon(imageVector = Icons.Default.MonitorWeight, contentDescription = "Weight")
              },
              singleLine = true,
              keyboardOptions =
                KeyboardOptions(
                  keyboardType = KeyboardType.Decimal,
                  imeAction = ImeAction.Next,
                ),
              keyboardActions =
                KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
              shape = MaterialTheme.shapes.medium,
              modifier = Modifier.fillMaxWidth().testTag("weight_input"),
            )
          }

          // Height Input + Unit Toggle
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Height",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                  selected = !uiState.useFeetInches,
                  onClick = {
                    clearInputsFocus()
                    onToggleHeightUnit(false)
                  },
                  label = { Text("cm") },
                  modifier = Modifier.testTag("unit_cm_chip"),
                )
                FilterChip(
                  selected = uiState.useFeetInches,
                  onClick = {
                    clearInputsFocus()
                    onToggleHeightUnit(true)
                  },
                  label = { Text("ft / in") },
                  modifier = Modifier.testTag("unit_ft_chip"),
                )
              }
            }

            if (!uiState.useFeetInches) {
              OutlinedTextField(
                value = uiState.heightText,
                onValueChange = onHeightCmChanged,
                label = { Text("Height (cm)") },
                placeholder = { Text("e.g. 174") },
                leadingIcon = {
                  Icon(imageVector = Icons.Default.Height, contentDescription = "Height in cm")
                },
                singleLine = true,
                keyboardOptions =
                  KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done,
                  ),
                keyboardActions = KeyboardActions(onDone = { clearInputsFocus() }),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().testTag("height_input"),
              )
            } else {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                OutlinedTextField(
                  value = uiState.heightFeetText,
                  onValueChange = onHeightFeetChanged,
                  label = { Text("Feet") },
                  placeholder = { Text("5") },
                  singleLine = true,
                  keyboardOptions =
                    KeyboardOptions(
                      keyboardType = KeyboardType.Number,
                      imeAction = ImeAction.Next,
                    ),
                  keyboardActions =
                    KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Right) }),
                  shape = MaterialTheme.shapes.medium,
                  modifier = Modifier.weight(1f).testTag("height_feet_input"),
                )
                OutlinedTextField(
                  value = uiState.heightInchesText,
                  onValueChange = onHeightInchesChanged,
                  label = { Text("Inches") },
                  placeholder = { Text("9") },
                  singleLine = true,
                  keyboardOptions =
                    KeyboardOptions(
                      keyboardType = KeyboardType.Number,
                      imeAction = ImeAction.Done,
                    ),
                  keyboardActions = KeyboardActions(onDone = { clearInputsFocus() }),
                  shape = MaterialTheme.shapes.medium,
                  modifier = Modifier.weight(1f).testTag("height_inches_input"),
                )
              }
            }
          }

          // Activity Level (for accurate TDEE)
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "Daily Activity Level",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ActivityLevel.entries.forEach { level ->
                FilterChip(
                  selected = uiState.activityLevel == level,
                  onClick = { onActivityChanged(level) },
                  label = { Text(level.label) },
                  modifier = Modifier.weight(1f),
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                      selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                )
              }
            }
          }

          if (uiState.validationError != null) {
            Text(
              text = uiState.validationError,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.error,
              modifier = Modifier.testTag("validation_error_text"),
            )
          }

          if (!uiState.isProfileUnlocked && !uiState.isUnderageBlocked) {
            Button(
              onClick = onUnlockClicked,
              modifier = Modifier.fillMaxWidth().height(52.dp).testTag("unlock_goals_button"),
              shape = MaterialTheme.shapes.medium,
            ) {
              Icon(imageVector = Icons.Default.Bolt, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Unlock Weight Gain & Loss Options")
            }
          }
        }
      }

      // Live Body Snapshot + Two Unlocked Goal Options
      AnimatedVisibility(
        visible = uiState.isProfileUnlocked && !uiState.isUnderageBlocked,
        enter =
          fadeIn() +
            expandVertically(
              animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)
            ),
        exit = fadeOut() + shrinkVertically(),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
          uiState.previewBmi?.let { metrics ->
            Surface(
              shape = MaterialTheme.shapes.large,
              color = MaterialTheme.colorScheme.surfaceVariant,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              modifier = Modifier.fillMaxWidth().testTag("bmi_snapshot_card"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                MetricPill(
                  label = "Your BMI",
                  value = "${metrics.bmi}",
                  sub = metrics.bmiCategory,
                  accent = CyanPulse,
                )
                MetricPill(
                  label = "Maintenance",
                  value = "${metrics.tdee} kcal",
                  sub = "BMR ${metrics.bmr}",
                  accent = GainEmeraldBright,
                )
                MetricPill(
                  label = "Hydration",
                  value = "${metrics.waterLiters} L",
                  sub = "Daily Target",
                  accent = LossCoralBright,
                )
              }
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "Choose Your Goal",
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "Select either Weight Gain or Weight Loss to generate your interactive timetable, diet chart, and animated workouts.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val useTwoColumns = maxWidth >= 600.dp
            if (useTwoColumns) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
              ) {
                GoalOptionCard(
                  goal = FitnessGoal.WEIGHT_GAIN,
                  imageRes = R.drawable.img_weight_gain_1796635016763,
                  accentColor = GainEmerald,
                  badgeText = "+420 kcal surplus · Muscle & Mass",
                  highlights = listOf(
                    "4 Proven weight-gain methods",
                    "Complete 6:45 AM – 10:15 PM timetable",
                    "6-Meal high-calorie diet chart + swaps",
                    "6 Animated strength exercises",
                  ),
                  onClick = {
                    clearInputsFocus()
                    onSelectGoal(FitnessGoal.WEIGHT_GAIN)
                  },
                  modifier = Modifier.weight(1f).testTag("goal_weight_gain_card"),
                )
                GoalOptionCard(
                  goal = FitnessGoal.WEIGHT_LOSS,
                  imageRes = R.drawable.img_weight_loss_1796635001264,
                  accentColor = LossCoral,
                  badgeText = "-450 kcal deficit · Fat Burn & Tone",
                  highlights = listOf(
                    "4 Fat-loss science strategies",
                    "Complete 6:30 AM – 10:15 PM timetable",
                    "6-Meal satiety diet chart + swaps",
                    "6 Animated HIIT & core exercises",
                  ),
                  onClick = {
                    clearInputsFocus()
                    onSelectGoal(FitnessGoal.WEIGHT_LOSS)
                  },
                  modifier = Modifier.weight(1f).testTag("goal_weight_loss_card"),
                )
              }
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                GoalOptionCard(
                  goal = FitnessGoal.WEIGHT_GAIN,
                  imageRes = R.drawable.img_weight_gain_1796635016763,
                  accentColor = GainEmerald,
                  badgeText = "+420 kcal surplus · Muscle & Mass",
                  highlights = listOf(
                    "4 Proven weight-gain methods",
                    "Complete 6:45 AM – 10:15 PM timetable",
                    "6-Meal high-calorie diet chart + swaps",
                    "6 Animated strength exercises",
                  ),
                  onClick = {
                    clearInputsFocus()
                    onSelectGoal(FitnessGoal.WEIGHT_GAIN)
                  },
                  modifier = Modifier.fillMaxWidth().testTag("goal_weight_gain_card"),
                )
                GoalOptionCard(
                  goal = FitnessGoal.WEIGHT_LOSS,
                  imageRes = R.drawable.img_weight_loss_1796635001264,
                  accentColor = LossCoral,
                  badgeText = "-450 kcal deficit · Fat Burn & Tone",
                  highlights = listOf(
                    "4 Fat-loss science strategies",
                    "Complete 6:30 AM – 10:15 PM timetable",
                    "6-Meal satiety diet chart + swaps",
                    "6 Animated HIIT & core exercises",
                  ),
                  onClick = {
                    clearInputsFocus()
                    onSelectGoal(FitnessGoal.WEIGHT_LOSS)
                  },
                  modifier = Modifier.fillMaxWidth().testTag("goal_weight_loss_card"),
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))
    }
  }
}

@Composable
private fun MetricPill(
  label: String,
  value: String,
  sub: String,
  accent: Color,
) {
  Column(horizontalAlignment = Alignment.Start) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleLarge,
      color = accent,
      fontWeight = FontWeight.Bold,
    )
    Text(
      text = sub,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun GoalOptionCard(
  goal: FitnessGoal,
  imageRes: Int,
  accentColor: Color,
  badgeText: String,
  highlights: List<String>,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.clickable(onClick = onClick),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.65f)),
  ) {
    Column {
      Box(modifier = Modifier.fillMaxWidth().height(155.dp)) {
        Image(
          painter = painterResource(id = imageRes),
          contentDescription = "${goal.label} illustration",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  listOf(Color.Transparent, DeepObsidian.copy(alpha = 0.90f))
                )
              )
        )
        Surface(
          color = accentColor.copy(alpha = 0.92f),
          shape = RoundedCornerShape(50),
          modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector =
                if (goal == FitnessGoal.WEIGHT_GAIN) Icons.Default.TrendingUp
                else Icons.Default.TrendingDown,
              contentDescription = null,
              tint = DeepObsidian,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = badgeText,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = DeepObsidian,
            )
          }
        }
        Text(
          text = goal.label,
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
          modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
        )
      }

      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = goal.subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          highlights.forEach { item ->
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier = Modifier.size(7.dp).clip(CircleShape).background(accentColor)
              )
              Text(
                text = item,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
          onClick = onClick,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = accentColor,
              contentColor = DeepObsidian,
            ),
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
          Text(
            text = "Open ${goal.label} Plan",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.width(6.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

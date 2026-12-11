package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ExerciseItem
import com.example.model.FitnessGoal
import com.example.model.FitnessPlan
import com.example.ui.components.ExercisePlayerDialog
import com.example.ui.theme.GainEmerald
import com.example.ui.theme.LossCoral
import com.example.viewmodel.DashboardTab
import com.example.viewmodel.PeakFormUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanDashboardScreen(
  uiState: PeakFormUiState,
  plan: FitnessPlan,
  onSelectTab: (DashboardTab) -> Unit,
  onSwitchGoal: (FitnessGoal) -> Unit,
  onEditProfile: () -> Unit,
  onToggleComplete: (String) -> Unit,
  onSwapMeal: (String) -> Unit,
  onAdjustWater: (Int) -> Unit,
  onResetDay: () -> Unit,
  onOpenExercise: (ExerciseItem) -> Unit,
  onCloseExercise: () -> Unit,
) {
  BackHandler { onEditProfile() }

  val accentColor = if (plan.goal == FitnessGoal.WEIGHT_GAIN) GainEmerald else LossCoral
  val otherGoal =
    if (plan.goal == FitnessGoal.WEIGHT_GAIN) FitnessGoal.WEIGHT_LOSS else FitnessGoal.WEIGHT_GAIN

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 680.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      topBar = {
        TopAppBar(
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
            ),
          title = {
            Column {
              Text(
                text = "${plan.goal.label} Plan",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
              )
              Text(
                text =
                  "${uiState.sex?.shortLabel ?: "Adult"} · Age ${uiState.ageText} · ${plan.metrics.targetCalories} kcal/day",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          },
          actions = {
            Surface(
              onClick = { onSwitchGoal(otherGoal) },
              color = MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(50),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              modifier = Modifier.padding(end = 4.dp).testTag("switch_goal_chip"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector =
                    if (otherGoal == FitnessGoal.WEIGHT_GAIN) Icons.Default.TrendingUp
                    else Icons.Default.TrendingDown,
                  contentDescription = "Switch to ${otherGoal.label}",
                  tint =
                    if (otherGoal == FitnessGoal.WEIGHT_GAIN) GainEmerald else LossCoral,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = otherGoal.label,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }

            IconButton(
              onClick = onEditProfile,
              modifier = Modifier.testTag("edit_profile_button"),
            ) {
              Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Edit age, weight, height",
              )
            }
          },
        )
      },
      bottomBar = {
        if (!useNavigationRail) {
          NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            DashboardTab.entries.forEach { tab ->
              val selected = uiState.activeTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label) },
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavigationRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight(),
          ) {
            Spacer(modifier = Modifier.weight(0.1f))
            DashboardTab.entries.forEach { tab ->
              val selected = uiState.activeTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label) },
                modifier = Modifier.testTag("rail_${tab.name.lowercase()}"),
              )
            }
            Spacer(modifier = Modifier.weight(1f))
          }
        }

        Box(modifier = Modifier.fillMaxSize().weight(1f)) {
          when (uiState.activeTab) {
            DashboardTab.OVERVIEW ->
              OverviewTab(
                plan = plan,
                accentColor = accentColor,
                waterGlasses = uiState.waterGlasses,
                onAdjustWater = onAdjustWater,
                onNavigateToExercises = { onSelectTab(DashboardTab.WORKOUT) },
              )
            DashboardTab.TIMETABLE ->
              TimetableTab(
                plan = plan,
                accentColor = accentColor,
                completedIds = uiState.completedIds,
                onToggleComplete = onToggleComplete,
                onResetDay = onResetDay,
              )
            DashboardTab.DIET ->
              DietChartTab(
                plan = plan,
                accentColor = accentColor,
                completedIds = uiState.completedIds,
                swappedMealIds = uiState.swappedMealIds,
                onToggleComplete = onToggleComplete,
                onSwapMeal = onSwapMeal,
              )
            DashboardTab.WORKOUT ->
              WorkoutsTab(
                plan = plan,
                accentColor = accentColor,
                completedIds = uiState.completedIds,
                onOpenExercise = onOpenExercise,
                onToggleComplete = onToggleComplete,
              )
          }
        }
      }
    }
  }

  uiState.activeExercise?.let { activeExercise ->
    ExercisePlayerDialog(
      exercise = activeExercise,
      accentColor = accentColor,
      isCompleted = activeExercise.id in uiState.completedIds,
      onMarkCompleted = { onToggleComplete(activeExercise.id) },
      onDismiss = onCloseExercise,
    )
  }
}

private fun tabIcon(tab: DashboardTab, selected: Boolean) =
  when (tab) {
    DashboardTab.OVERVIEW -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    DashboardTab.TIMETABLE -> if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
    DashboardTab.DIET -> if (selected) Icons.Filled.RestaurantMenu else Icons.Outlined.RestaurantMenu
    DashboardTab.WORKOUT -> if (selected) Icons.Filled.FitnessCenter else Icons.Outlined.FitnessCenter
  }

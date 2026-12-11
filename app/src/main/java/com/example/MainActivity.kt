package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.SafeTextToolbar
import com.example.ui.screens.PlanDashboardScreen
import com.example.ui.screens.ProfileAndGoalScreen
import com.example.ui.theme.PeakFormTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      PeakFormTheme(darkTheme = true) {
        val view = LocalView.current
        val safeTextToolbar = remember(view) { SafeTextToolbar(view) }
        CompositionLocalProvider(LocalTextToolbar provides safeTextToolbar) {
          PeakFormRoot()
        }
      }
    }
  }
}

@Composable
fun PeakFormRoot(viewModel: MainViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  if (uiState.isLoading) {
    Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { padding ->
      Box(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator()
      }
    }
    return
  }

  when (uiState.currentScreen) {
    AppScreen.PROFILE_SETUP -> {
      Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { innerPadding ->
        ProfileAndGoalScreen(
          uiState = uiState,
          onAgeChanged = viewModel::onAgeChanged,
          onWeightChanged = viewModel::onWeightChanged,
          onHeightCmChanged = viewModel::onHeightCmChanged,
          onHeightFeetChanged = viewModel::onHeightFeetChanged,
          onHeightInchesChanged = viewModel::onHeightInchesChanged,
          onToggleWeightUnit = viewModel::onToggleWeightUnit,
          onToggleHeightUnit = viewModel::onToggleHeightUnit,
          onSexChanged = viewModel::onSexChanged,
          onActivityChanged = viewModel::onActivityChanged,
          onUnlockClicked = viewModel::unlockOptionsManually,
          onSelectGoal = viewModel::selectGoal,
          modifier = Modifier.padding(innerPadding),
        )
      }
    }
    AppScreen.PLAN_DASHBOARD -> {
      val plan = uiState.currentPlan
      if (plan != null) {
        PlanDashboardScreen(
          uiState = uiState,
          plan = plan,
          onSelectTab = viewModel::selectTab,
          onSwitchGoal = viewModel::selectGoal,
          onEditProfile = viewModel::openProfileSetup,
          onToggleComplete = viewModel::toggleItemCompleted,
          onSwapMeal = viewModel::toggleMealSwap,
          onAdjustWater = viewModel::adjustWaterGlasses,
          onResetDay = viewModel::resetDailyChecklist,
          onOpenExercise = viewModel::openExercisePlayer,
          onCloseExercise = viewModel::closeExercisePlayer,
        )
      }
    }
  }
}

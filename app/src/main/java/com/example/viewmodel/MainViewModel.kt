package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.UserPreferencesRepository
import com.example.domain.FitnessPlanEngine
import com.example.model.ActivityLevel
import com.example.model.BiologicalSex
import com.example.model.BodyMetrics
import com.example.model.ExerciseItem
import com.example.model.FitnessGoal
import com.example.model.FitnessPlan
import com.example.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
  PROFILE_SETUP,
  PLAN_DASHBOARD,
}

enum class DashboardTab(val label: String) {
  OVERVIEW("Overview"),
  TIMETABLE("Timetable"),
  DIET("Diet Chart"),
  WORKOUT("Exercises"),
}

data class PeakFormUiState(
  val isLoading: Boolean = true,
  val currentScreen: AppScreen = AppScreen.PROFILE_SETUP,
  val activeTab: DashboardTab = DashboardTab.OVERVIEW,
  val ageText: String = "",
  val weightText: String = "",
  val heightText: String = "",
  val sex: BiologicalSex? = null,
  val activityLevel: ActivityLevel = ActivityLevel.MODERATE,
  val useLbs: Boolean = false,
  val useFeetInches: Boolean = false,
  val heightFeetText: String = "",
  val heightInchesText: String = "",
  val isUnderageBlocked: Boolean = false,
  val isProfileUnlocked: Boolean = false,
  val validationError: String? = null,
  val selectedGoal: FitnessGoal? = null,
  val currentPlan: FitnessPlan? = null,
  val previewBmi: BodyMetrics? = null,
  val completedIds: Set<String> = emptySet(),
  val swappedMealIds: Set<String> = emptySet(),
  val waterGlasses: Int = 0,
  val activeExercise: ExerciseItem? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = UserPreferencesRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(PeakFormUiState())
  val uiState: StateFlow<PeakFormUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      val initial = repository.appDataFlow.first()
      val profile = initial.profile
      val ageVal = profile.age
      val weightVal = profile.weightKg
      val heightVal = profile.heightCm
      val isValidAdult =
        profile.sex != null &&
          ageVal != null &&
          ageVal >= 18 &&
          weightVal != null &&
          weightVal in 30.0..250.0 &&
          heightVal != null &&
          heightVal in 120.0..230.0

      val goal = initial.selectedGoal
      val plan =
        if (isValidAdult && goal != null) {
          FitnessPlanEngine.buildPlan(profile, goal)
        } else {
          null
        }

      _uiState.update { state ->
        state.copy(
          isLoading = false,
          ageText = ageVal?.toString() ?: "",
          weightText = weightVal?.let { formatCleanNumber(it) } ?: "",
          heightText = heightVal?.let { formatCleanNumber(it) } ?: "",
          sex = profile.sex,
          activityLevel = profile.activityLevel,
          isUnderageBlocked = ageVal != null && ageVal < 18,
          isProfileUnlocked = isValidAdult,
          selectedGoal = goal,
          currentPlan = plan,
          previewBmi =
            if (isValidAdult) {
              FitnessPlanEngine.calculateMetrics(profile, goal ?: FitnessGoal.WEIGHT_GAIN)
            } else {
              null
            },
          currentScreen =
            if (isValidAdult && goal != null) AppScreen.PLAN_DASHBOARD else AppScreen.PROFILE_SETUP,
          completedIds = initial.completedIds,
          swappedMealIds = initial.swappedMealIds,
          waterGlasses = initial.waterGlasses,
        )
      }

      repository.appDataFlow.collect { stored ->
        _uiState.update { state ->
          state.copy(
            completedIds = stored.completedIds,
            swappedMealIds = stored.swappedMealIds,
            waterGlasses = stored.waterGlasses,
          )
        }
      }
    }
  }

  fun onAgeChanged(value: String) {
    val filtered = value.filter { it.isDigit() }.take(3)
    _uiState.update { it.copy(ageText = filtered, validationError = null) }
    evaluateInputs()
  }

  fun onWeightChanged(value: String) {
    val filtered = filterDecimal(value)
    _uiState.update { it.copy(weightText = filtered, validationError = null) }
    evaluateInputs()
  }

  fun onHeightCmChanged(value: String) {
    val filtered = filterDecimal(value)
    _uiState.update { it.copy(heightText = filtered, validationError = null) }
    evaluateInputs()
  }

  fun onHeightFeetChanged(value: String) {
    val filtered = value.filter { it.isDigit() }.take(1)
    _uiState.update { it.copy(heightFeetText = filtered, validationError = null) }
    evaluateInputs()
  }

  fun onHeightInchesChanged(value: String) {
    val filtered = value.filter { it.isDigit() }.take(2)
    _uiState.update { it.copy(heightInchesText = filtered, validationError = null) }
    evaluateInputs()
  }

  fun onToggleWeightUnit(useLbs: Boolean) {
    val current = _uiState.value
    if (current.useLbs == useLbs) return
    val currentNum = current.weightText.toDoubleOrNull()
    val converted =
      currentNum?.let {
        if (useLbs) formatCleanNumber(it * 2.20462) else formatCleanNumber(it / 2.20462)
      } ?: ""
    _uiState.update { it.copy(useLbs = useLbs, weightText = converted) }
    evaluateInputs()
  }

  fun onToggleHeightUnit(useFeetInches: Boolean) {
    val current = _uiState.value
    if (current.useFeetInches == useFeetInches) return
    if (useFeetInches) {
      val cm = current.heightText.toDoubleOrNull()
      if (cm != null && cm > 0) {
        val totalInches = (cm / 2.54).toInt()
        val ft = totalInches / 12
        val inches = totalInches % 12
        _uiState.update {
          it.copy(
            useFeetInches = true,
            heightFeetText = ft.toString(),
            heightInchesText = inches.toString(),
          )
        }
      } else {
        _uiState.update { it.copy(useFeetInches = true) }
      }
    } else {
      val ft = current.heightFeetText.toIntOrNull() ?: 0
      val inches = current.heightInchesText.toIntOrNull() ?: 0
      val cmText =
        if (ft > 0) {
          formatCleanNumber(((ft * 12) + inches) * 2.54)
        } else {
          ""
        }
      _uiState.update { it.copy(useFeetInches = false, heightText = cmText) }
    }
    evaluateInputs()
  }

  fun onSexChanged(sex: BiologicalSex) {
    _uiState.update { it.copy(sex = sex) }
    evaluateInputs()
  }

  fun onActivityChanged(level: ActivityLevel) {
    _uiState.update { it.copy(activityLevel = level) }
    evaluateInputs()
  }

  fun unlockOptionsManually() {
    val s = _uiState.value
    val age = s.ageText.toIntOrNull()
    val weightKg = extractWeightKg(s)
    val heightCm = extractHeightCm(s)

    val error =
      when {
        s.sex == null -> "Please select whether you are a Boy or Girl first."
        age == null -> "Please enter your age."
        age < 18 -> "Access restricted: This fitness & diet planner is strictly for ages 18 and above."
        age > 100 -> "Please enter a valid adult age (18–100)."
        weightKg == null || weightKg !in 30.0..250.0 ->
          if (s.useLbs) "Enter a valid weight between 66 and 550 lbs."
          else "Enter a valid weight between 30 and 250 kg."
        heightCm == null || heightCm !in 120.0..230.0 ->
          if (s.useFeetInches) "Enter a valid height between 4'0\" and 7'6\"."
          else "Enter a valid height between 120 and 230 cm."
        else -> null
      }

    if (error != null) {
      _uiState.update {
        it.copy(
          validationError = error,
          isUnderageBlocked = age != null && age < 18,
          isProfileUnlocked = false,
        )
      }
      return
    }

    evaluateInputs()
  }

  private fun evaluateInputs() {
    val s = _uiState.value
    val age = s.ageText.toIntOrNull()
    val weightKg = extractWeightKg(s)
    val heightCm = extractHeightCm(s)

    val underage = age != null && age < 18
    val valid =
      s.sex != null &&
        age != null &&
        age in 18..100 &&
        weightKg != null &&
        weightKg in 30.0..250.0 &&
        heightCm != null &&
        heightCm in 120.0..230.0

    val profile =
      UserProfile(
        age = age,
        weightKg = weightKg,
        heightCm = heightCm,
        sex = s.sex,
        activityLevel = s.activityLevel,
      )

    val metrics =
      if (valid) {
        FitnessPlanEngine.calculateMetrics(profile, s.selectedGoal ?: FitnessGoal.WEIGHT_GAIN)
      } else {
        null
      }

    _uiState.update {
      it.copy(
        isUnderageBlocked = underage,
        isProfileUnlocked = valid,
        previewBmi = metrics,
      )
    }

    if (valid) {
      viewModelScope.launch { repository.saveProfile(profile) }
    }
  }

  fun selectGoal(goal: FitnessGoal) {
    val s = _uiState.value
    val age = s.ageText.toIntOrNull()
    val weightKg = extractWeightKg(s)
    val heightCm = extractHeightCm(s)

    if (s.sex == null || age == null || age < 18 || weightKg == null || heightCm == null) {
      unlockOptionsManually()
      return
    }

    val profile =
      UserProfile(
        age = age,
        weightKg = weightKg,
        heightCm = heightCm,
        sex = s.sex,
        activityLevel = s.activityLevel,
      )
    val plan = FitnessPlanEngine.buildPlan(profile, goal)

    _uiState.update {
      it.copy(
        selectedGoal = goal,
        currentPlan = plan,
        currentScreen = AppScreen.PLAN_DASHBOARD,
        activeTab = DashboardTab.OVERVIEW,
      )
    }

    viewModelScope.launch {
      repository.saveProfile(profile)
      repository.saveGoal(goal)
    }
  }

  fun selectTab(tab: DashboardTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  fun openProfileSetup() {
    _uiState.update { it.copy(currentScreen = AppScreen.PROFILE_SETUP, activeExercise = null) }
  }

  fun toggleItemCompleted(id: String) {
    viewModelScope.launch { repository.toggleCompletedId(id) }
  }

  fun toggleMealSwap(mealId: String) {
    viewModelScope.launch { repository.toggleMealSwap(mealId) }
  }

  fun adjustWaterGlasses(delta: Int) {
    val next = (_uiState.value.waterGlasses + delta).coerceIn(0, 16)
    viewModelScope.launch { repository.updateWaterGlasses(next) }
  }

  fun resetDailyChecklist() {
    viewModelScope.launch { repository.resetDailyProgress() }
  }

  fun openExercisePlayer(exercise: ExerciseItem) {
    _uiState.update { it.copy(activeExercise = exercise) }
  }

  fun closeExercisePlayer() {
    _uiState.update { it.copy(activeExercise = null) }
  }

  private fun extractWeightKg(s: PeakFormUiState): Double? {
    val raw = s.weightText.toDoubleOrNull() ?: return null
    return if (s.useLbs) raw / 2.20462 else raw
  }

  private fun extractHeightCm(s: PeakFormUiState): Double? {
    return if (s.useFeetInches) {
      val ft = s.heightFeetText.toIntOrNull() ?: return null
      val inches = s.heightInchesText.toIntOrNull() ?: 0
      if (inches !in 0..11) return null
      ((ft * 12) + inches) * 2.54
    } else {
      s.heightText.toDoubleOrNull()
    }
  }

  private fun filterDecimal(input: String): String {
    var dotSeen = false
    val sb = StringBuilder()
    for (ch in input) {
      if (ch.isDigit()) {
        sb.append(ch)
      } else if (ch == '.' && !dotSeen) {
        dotSeen = true
        sb.append(ch)
      }
    }
    return sb.toString().take(6)
  }

  private fun formatCleanNumber(value: Double): String {
    val rounded = kotlin.math.round(value * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
  }
}

package com.example

import com.example.domain.FitnessPlanEngine
import com.example.model.ActivityLevel
import com.example.model.BiologicalSex
import com.example.model.FitnessGoal
import com.example.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FitnessPlanEngineTest {
  @Test
  fun weightGainAndLossPlansCalculateDistinctCalorieTargets() {
    val boyProfile =
      UserProfile(
        age = 24,
        weightKg = 65.0,
        heightCm = 175.0,
        sex = BiologicalSex.MALE,
        activityLevel = ActivityLevel.MODERATE,
      )
    val girlProfile =
      UserProfile(
        age = 24,
        weightKg = 65.0,
        heightCm = 175.0,
        sex = BiologicalSex.FEMALE,
        activityLevel = ActivityLevel.MODERATE,
      )

    val boyGain = FitnessPlanEngine.buildPlan(boyProfile, FitnessGoal.WEIGHT_GAIN)
    val boyLoss = FitnessPlanEngine.buildPlan(boyProfile, FitnessGoal.WEIGHT_LOSS)
    val girlLoss = FitnessPlanEngine.buildPlan(girlProfile, FitnessGoal.WEIGHT_LOSS)

    assertTrue(boyGain.metrics.targetCalories > boyGain.metrics.tdee)
    assertTrue(boyLoss.metrics.targetCalories < boyLoss.metrics.tdee)
    assertTrue(boyLoss.metrics.targetCalories > girlLoss.metrics.targetCalories)
    assertEquals(6, boyGain.dietChart.size)
    assertEquals(6, boyGain.exercises.size)
    assertEquals(6, boyLoss.dietChart.size)
    assertEquals(6, boyLoss.exercises.size)
    assertTrue(boyGain.schedule.size >= 8)
    assertTrue(boyLoss.schedule.size >= 8)
  }
}

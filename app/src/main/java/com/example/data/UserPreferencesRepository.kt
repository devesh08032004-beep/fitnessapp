package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ActivityLevel
import com.example.model.BiologicalSex
import com.example.model.FitnessGoal
import com.example.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "peakform_prefs")

data class StoredAppData(
  val profile: UserProfile = UserProfile(),
  val selectedGoal: FitnessGoal? = null,
  val completedIds: Set<String> = emptySet(),
  val swappedMealIds: Set<String> = emptySet(),
  val waterGlasses: Int = 0,
)

class UserPreferencesRepository(private val context: Context) {

  private object Keys {
    val AGE = intPreferencesKey("age")
    val WEIGHT_KG = doublePreferencesKey("weight_kg")
    val HEIGHT_CM = doublePreferencesKey("height_cm")
    val SEX = stringPreferencesKey("sex")
    val ACTIVITY = stringPreferencesKey("activity")
    val GOAL = stringPreferencesKey("goal")
    val COMPLETED_IDS = stringSetPreferencesKey("completed_ids")
    val SWAPPED_MEALS = stringSetPreferencesKey("swapped_meals")
    val WATER_GLASSES = intPreferencesKey("water_glasses")
  }

  val appDataFlow: Flow<StoredAppData> =
    context.dataStore.data.map { prefs ->
      val age = prefs[Keys.AGE]
      val weight = prefs[Keys.WEIGHT_KG]
      val height = prefs[Keys.HEIGHT_CM]
      val sex =
        prefs[Keys.SEX]?.let { runCatching { BiologicalSex.valueOf(it) }.getOrNull() }
      val activity =
        prefs[Keys.ACTIVITY]?.let { runCatching { ActivityLevel.valueOf(it) }.getOrNull() }
          ?: ActivityLevel.MODERATE
      val goal = prefs[Keys.GOAL]?.let { runCatching { FitnessGoal.valueOf(it) }.getOrNull() }

      StoredAppData(
        profile =
          UserProfile(
            age = age,
            weightKg = weight,
            heightCm = height,
            sex = sex,
            activityLevel = activity,
          ),
        selectedGoal = goal,
        completedIds = prefs[Keys.COMPLETED_IDS] ?: emptySet(),
        swappedMealIds = prefs[Keys.SWAPPED_MEALS] ?: emptySet(),
        waterGlasses = prefs[Keys.WATER_GLASSES] ?: 0,
      )
    }

  suspend fun saveProfile(profile: UserProfile) {
    context.dataStore.edit { prefs ->
      profile.age?.let { prefs[Keys.AGE] = it } ?: prefs.remove(Keys.AGE)
      profile.weightKg?.let { prefs[Keys.WEIGHT_KG] = it } ?: prefs.remove(Keys.WEIGHT_KG)
      profile.heightCm?.let { prefs[Keys.HEIGHT_CM] = it } ?: prefs.remove(Keys.HEIGHT_CM)
      profile.sex?.let { prefs[Keys.SEX] = it.name } ?: prefs.remove(Keys.SEX)
      prefs[Keys.ACTIVITY] = profile.activityLevel.name
    }
  }

  suspend fun saveGoal(goal: FitnessGoal?) {
    context.dataStore.edit { prefs ->
      if (goal != null) {
        prefs[Keys.GOAL] = goal.name
      } else {
        prefs.remove(Keys.GOAL)
      }
    }
  }

  suspend fun toggleCompletedId(id: String) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_IDS] ?: emptySet()
      prefs[Keys.COMPLETED_IDS] = if (id in current) current - id else current + id
    }
  }

  suspend fun toggleMealSwap(mealId: String) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.SWAPPED_MEALS] ?: emptySet()
      prefs[Keys.SWAPPED_MEALS] = if (mealId in current) current - mealId else current + mealId
    }
  }

  suspend fun updateWaterGlasses(count: Int) {
    context.dataStore.edit { prefs -> prefs[Keys.WATER_GLASSES] = count.coerceIn(0, 16) }
  }

  suspend fun resetDailyProgress() {
    context.dataStore.edit { prefs ->
      prefs.remove(Keys.COMPLETED_IDS)
      prefs[Keys.WATER_GLASSES] = 0
    }
  }
}

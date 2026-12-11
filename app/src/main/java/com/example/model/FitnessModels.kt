package com.example.model

enum class FitnessGoal(val label: String, val subtitle: String) {
  WEIGHT_GAIN(
    label = "Weight Gain",
    subtitle = "Lean muscle hypertrophy, structured calorie surplus & strength training",
  ),
  WEIGHT_LOSS(
    label = "Weight Loss",
    subtitle = "Fat-burning calorie deficit, metabolic cardio & high-satiety nutrition",
  ),
}

enum class BiologicalSex(val label: String, val shortLabel: String) {
  MALE("Boy / Male", "Male"),
  FEMALE("Girl / Female", "Female"),
}

enum class ActivityLevel(val label: String, val multiplier: Double, val shortNote: String) {
  LIGHT("Light", 1.375, "1–2 workouts / week"),
  MODERATE("Moderate", 1.55, "3–5 workouts / week"),
  ACTIVE("Active", 1.725, "6–7 intense sessions / week"),
}

data class UserProfile(
  val age: Int? = null,
  val weightKg: Double? = null,
  val heightCm: Double? = null,
  val sex: BiologicalSex? = null,
  val activityLevel: ActivityLevel = ActivityLevel.MODERATE,
)

data class BodyMetrics(
  val bmi: Double,
  val bmiCategory: String,
  val bmr: Int,
  val tdee: Int,
  val targetCalories: Int,
  val calorieDeltaLabel: String,
  val proteinGrams: Int,
  val carbsGrams: Int,
  val fatsGrams: Int,
  val waterLiters: Double,
)

data class MethodTip(
  val id: String,
  val title: String,
  val highlight: String,
  val description: String,
)

enum class ScheduleCategory(val label: String) {
  HYDRATION("Hydration"),
  MEAL("Nutrition"),
  WORKOUT("Training"),
  RECOVERY("Recovery"),
}

data class ScheduleItem(
  val id: String,
  val time: String,
  val title: String,
  val description: String,
  val category: ScheduleCategory,
)

data class MealOption(
  val name: String,
  val items: List<String>,
  val prepNote: String,
)

data class MealPlanItem(
  val id: String,
  val mealSlot: String,
  val time: String,
  val calories: Int,
  val proteinG: Int,
  val carbsG: Int,
  val fatsG: Int,
  val primaryOption: MealOption,
  val alternateOption: MealOption,
)

enum class ExerciseType(val displayTag: String) {
  PUSH_UPS("Upper Body Push"),
  BODYWEIGHT_SQUATS("Lower Body Power"),
  OVERHEAD_PRESS("Shoulder Strength"),
  BENT_OVER_ROW("Back & Posture"),
  GLUTE_BRIDGE("Posterior Chain"),
  PLANK_HOLD("Core Stability"),
  JUMPING_JACKS("Full-Body Warmup"),
  HIGH_KNEES("Cardio Sprint"),
  MOUNTAIN_CLIMBERS("Metabolic Core"),
  BURPEES("HIIT Conditioning"),
  LUNGES("Leg Toning"),
  BICYCLE_CRUNCH("Obliques & Abs"),
}

data class ExerciseItem(
  val id: String,
  val name: String,
  val type: ExerciseType,
  val sets: Int,
  val repsOrDuration: String,
  val restSeconds: Int,
  val timerSeconds: Int,
  val targetMuscles: String,
  val caloriesBurned: Int,
  val breathingCue: String,
  val steps: List<String>,
)

data class FitnessPlan(
  val goal: FitnessGoal,
  val metrics: BodyMetrics,
  val headlineSummary: String,
  val weeklySplit: List<String>,
  val methods: List<MethodTip>,
  val schedule: List<ScheduleItem>,
  val dietChart: List<MealPlanItem>,
  val exercises: List<ExerciseItem>,
)

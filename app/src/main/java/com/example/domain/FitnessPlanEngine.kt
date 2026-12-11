package com.example.domain

import com.example.model.BodyMetrics
import com.example.model.ExerciseItem
import com.example.model.ExerciseType
import com.example.model.FitnessGoal
import com.example.model.FitnessPlan
import com.example.model.MealOption
import com.example.model.MealPlanItem
import com.example.model.MethodTip
import com.example.model.ScheduleCategory
import com.example.model.ScheduleItem
import com.example.model.UserProfile
import com.example.model.BiologicalSex
import kotlin.math.pow
import kotlin.math.roundToInt

object FitnessPlanEngine {

  fun calculateMetrics(profile: UserProfile, goal: FitnessGoal): BodyMetrics {
    val age = (profile.age ?: 24).coerceIn(18, 99)
    val weightKg = (profile.weightKg ?: 65.0).coerceIn(30.0, 250.0)
    val heightCm = (profile.heightCm ?: 172.0).coerceIn(120.0, 230.0)

    val heightM = heightCm / 100.0
    val bmi = (weightKg / heightM.pow(2.0))
    val bmiRounded = (bmi * 10.0).roundToInt() / 10.0

    val bmiCategory =
      when {
        bmi < 18.5 -> "Underweight"
        bmi < 25.0 -> "Healthy Range"
        bmi < 30.0 -> "Overweight"
        else -> "Obese Range"
      }

    // Mifflin-St Jeor Equation
    val effectiveSex = profile.sex ?: BiologicalSex.MALE
    val sexOffset = if (effectiveSex == BiologicalSex.MALE) 5.0 else -161.0
    val bmr = ((10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age) + sexOffset).roundToInt()
    val tdee = (bmr * profile.activityLevel.multiplier).roundToInt()

    val targetCalories =
      when (goal) {
        FitnessGoal.WEIGHT_GAIN -> (tdee + 420).coerceAtLeast(1800)
        FitnessGoal.WEIGHT_LOSS -> (tdee - 450).coerceAtLeast(if (effectiveSex == BiologicalSex.MALE) 1450 else 1250)
      }

    val deltaLabel =
      when (goal) {
        FitnessGoal.WEIGHT_GAIN -> "+420 kcal surplus for clean lean mass"
        FitnessGoal.WEIGHT_LOSS -> "-450 kcal deficit for steady fat loss"
      }

    val proteinGrams =
      when (goal) {
        FitnessGoal.WEIGHT_GAIN -> (weightKg * 1.9).roundToInt().coerceIn(90, 220)
        FitnessGoal.WEIGHT_LOSS -> (weightKg * 1.8).roundToInt().coerceIn(85, 210)
      }
    val fatsGrams =
      when (goal) {
        FitnessGoal.WEIGHT_GAIN -> ((targetCalories * 0.27) / 9.0).roundToInt()
        FitnessGoal.WEIGHT_LOSS -> ((targetCalories * 0.25) / 9.0).roundToInt()
      }
    val remainingCals = (targetCalories - (proteinGrams * 4) - (fatsGrams * 9)).coerceAtLeast(320)
    val carbsGrams = (remainingCals / 4.0).roundToInt()

    val waterLiters = ((weightKg * 0.038 * 10.0).roundToInt() / 10.0).coerceIn(2.2, 4.5)

    return BodyMetrics(
      bmi = bmiRounded,
      bmiCategory = bmiCategory,
      bmr = bmr,
      tdee = tdee,
      targetCalories = targetCalories,
      calorieDeltaLabel = deltaLabel,
      proteinGrams = proteinGrams,
      carbsGrams = carbsGrams,
      fatsGrams = fatsGrams,
      waterLiters = waterLiters,
    )
  }

  fun buildPlan(profile: UserProfile, goal: FitnessGoal): FitnessPlan {
    val metrics = calculateMetrics(profile, goal)
    return when (goal) {
      FitnessGoal.WEIGHT_GAIN -> buildWeightGainPlan(metrics)
      FitnessGoal.WEIGHT_LOSS -> buildWeightLossPlan(metrics)
    }
  }

  private fun buildWeightGainPlan(metrics: BodyMetrics): FitnessPlan {
    val cal = metrics.targetCalories
    val meals =
      listOf(
        MealPlanItem(
          id = "gain_meal_1",
          mealSlot = "Early Morning Boost",
          time = "07:00 AM",
          calories = (cal * 0.12).roundToInt(),
          proteinG = (metrics.proteinGrams * 0.11).roundToInt(),
          carbsG = (metrics.carbsGrams * 0.14).roundToInt(),
          fatsG = (metrics.fatsGrams * 0.15).roundToInt(),
          primaryOption =
            MealOption(
              name = "Banana Walnut Power Shake",
              items = listOf(
                "1 large ripe banana + 250 ml whole milk",
                "5 soaked almonds + 3 walnut halves",
                "1 tbsp natural peanut butter + pinch of cinnamon",
              ),
              prepNote = "Blend smooth for easy morning calorie intake without feeling overly full.",
            ),
          alternateOption =
            MealOption(
              name = "Dates & Almond Oats Smoothie",
              items = listOf(
                "3 pitted dates + 30 g rolled oats",
                "250 ml soy or dairy milk + 1 tbsp chia seeds",
                "1 tsp honey",
              ),
              prepNote = "Soak dates and oats 10 minutes before blending for creamy texture.",
            ),
        ),
        MealPlanItem(
          id = "gain_meal_2",
          mealSlot = "Power Breakfast",
          time = "08:30 AM",
          calories = (cal * 0.22).roundToInt(),
          proteinG = (metrics.proteinGrams * 0.22).roundToInt(),
          carbsG = (metrics.carbsGrams * 0.24).roundToInt(),
          fatsG = (metrics.fatsGrams * 0.22).roundToInt(),
          primaryOption =
            MealOption(
              name = "Eggs, Avocado & Whole-Grain Toast",
              items = listOf(
                "3 whole eggs scrambled in 1 tsp olive oil or ghee",
                "2 thick slices multigrain sourdough toast",
                "1/2 sliced avocado + 1 bowl Greek yogurt",
              ),
              prepNote = "Delivers complete amino acids and slow-digesting complex carbs.",
            ),
          alternateOption =
            MealOption(
              name = "Loaded Paneer & Oats Bowl",
              items = listOf(
                "80 g rolled oats cooked in milk with berries",
                "100 g grilled paneer cubes with black pepper",
                "1 tbsp pumpkin & sunflower seeds",
              ),
              prepNote = "High-protein vegetarian alternative rich in calcium and healthy fats.",
            ),
        ),
        MealPlanItem(
          id = "gain_meal_3",
          mealSlot = "Mid-Morning Fuel",
          time = "11:15 AM",
          calories = (cal * 0.11).roundToInt(),
          proteinG = (metrics.proteinGrams * 0.10).roundToInt(),
          carbsG = (metrics.carbsGrams * 0.12).roundToInt(),
          fatsG = (metrics.fatsGrams * 0.13).roundToInt(),
          primaryOption =
            MealOption(
              name = "Trail Mix & Greek Yogurt Cup",
              items = listOf(
                "150 g full-fat Greek yogurt",
                "30 g roasted cashews, almonds & raisins",
                "1 medium mango or apple",
              ),
              prepNote = "Calorie-dense snack that bridges breakfast and lunch effortlessly.",
            ),
          alternateOption =
            MealOption(
              name = "Peanut Butter Banana Toast",
              items = listOf(
                "2 whole-wheat bread slices",
                "2 tbsp crunchy peanut butter + sliced banana",
                "1 tbsp hemp or flax seeds",
              ),
              prepNote = "Fast 3-minute prep ideal for work or college breaks.",
            ),
        ),
        MealPlanItem(
          id = "gain_meal_4",
          mealSlot = "Anabolic Lunch",
          time = "01:45 PM",
          calories = (cal * 0.25).roundToInt(),
          proteinG = (metrics.proteinGrams * 0.26).roundToInt(),
          carbsG = (metrics.carbsGrams * 0.26).roundToInt(),
          fatsG = (metrics.fatsGrams * 0.22).roundToInt(),
          primaryOption =
            MealOption(
              name = "Chicken Breast, Brown Rice & Dal",
              items = listOf(
                "160 g grilled chicken breast (or salmon)",
                "1.5 cups cooked basmati or brown rice",
                "1 bowl thick lentil dal + olive oil cucumber salad",
              ),
              prepNote = "Balanced carbs and lean protein to fuel afternoon strength sessions.",
            ),
          alternateOption =
            MealOption(
              name = "Rajma / Chickpea Bowl with Paneer",
              items = listOf(
                "1.5 cups cooked rice + 1 cup spiced kidney beans",
                "120 g sautéed paneer or tofu",
                "1 bowl curd with roasted cumin",
              ),
              prepNote = "Complete plant + dairy protein pairing with high fiber.",
            ),
        ),
        MealPlanItem(
          id = "gain_meal_5",
          mealSlot = "Post-Workout Recovery",
          time = "06:15 PM",
          calories = (cal * 0.14).roundToInt(),
          proteinG = (metrics.proteinGrams * 0.18).roundToInt(),
          carbsG = (metrics.carbsGrams * 0.12).roundToInt(),
          fatsG = (metrics.fatsGrams * 0.10).roundToInt(),
          primaryOption =
            MealOption(
              name = "Whey / Milkshake & Boiled Eggs",
              items = listOf(
                "1 scoop whey protein (or 300 ml chocolate milk)",
                "2 boiled eggs or 100 g roasted chickpeas",
                "1 medium sweet potato or 2 dates",
              ),
              prepNote = "Replenishes muscle glycogen and triggers muscle protein synthesis within 45 min.",
            ),
          alternateOption =
            MealOption(
              name = "Soya Chunks & Sweet Potato Chaat",
              items = listOf(
                "50 g boiled soya chunks tossed with herbs & lemon",
                "150 g roasted sweet potato cubes",
                "200 ml buttermilk",
              ),
              prepNote = "26g+ protein plant recovery bowl without supplements.",
            ),
        ),
        MealPlanItem(
          id = "gain_meal_6",
          mealSlot = "Night Repair Dinner",
          time = "08:45 PM",
          calories = (cal * 0.16).roundToInt(),
          proteinG = (metrics.proteinGrams * 0.13).roundToInt(),
          carbsG = (metrics.carbsGrams * 0.12).roundToInt(),
          fatsG = (metrics.fatsGrams * 0.18).roundToInt(),
          primaryOption =
            MealOption(
              name = "Whole Wheat Roti, Fish/Paneer & Greens",
              items = listOf(
                "2–3 whole wheat rotis brushed with 1 tsp ghee",
                "140 g grilled fish, chicken, or tofu curry",
                "Steamed broccoli, carrots & sautéed spinach",
              ),
              prepNote = "Slow-releasing protein and micronutrients support overnight muscle growth.",
            ),
          alternateOption =
            MealOption(
              name = "Quinoa Chickpea Skillet & Warm Milk",
              items = listOf(
                "1.5 cups cooked quinoa with mixed veggies & olive oil",
                "100 g cottage cheese / paneer",
                "1 cup warm turmeric milk before bed",
              ),
              prepNote = "Casein in warm milk provides steady amino acids while sleeping.",
            ),
        ),
      )

    val methods =
      listOf(
        MethodTip(
          id = "g_m1",
          title = "Controlled Calorie Surplus",
          highlight = "+400 kcal/day",
          description =
            "Aim for a steady 0.25–0.5 kg gain per week. Dirty bulking adds excess fat; clean calorie-dense foods like nuts, olive oil, oats, milk, and rice build lean mass.",
        ),
        MethodTip(
          id = "g_m2",
          title = "Progressive Overload Lifting",
          highlight = "3–4x Weekly",
          description =
            "Focus on compound movements (push-ups, squats, rows, overhead presses) and increase reps or resistance every week so extra calories turn into muscle.",
        ),
        MethodTip(
          id = "g_m3",
          title = "Liquid Calories & Meal Spacing",
          highlight = "Every 3 Hours",
          description =
            "Eat 5–6 smaller calorie-dense meals instead of 2 giant plates. Smoothies with banana, oats, milk, and nut butter add 450+ kcal easily.",
        ),
        MethodTip(
          id = "g_m4",
          title = "Deep Sleep & Recovery",
          highlight = "7.5–9 Hours",
          description =
            "Muscle fibers repair and grow during deep sleep, not inside the gym. Limit late caffeine and keep cardio light so recovery stays ahead.",
        ),
      )

    val schedule =
      listOf(
        ScheduleItem("gs_1", "06:45 AM", "Wake Up & Hydrate", "Drink 400 ml room-temperature water to kickstart digestion.", ScheduleCategory.HYDRATION),
        ScheduleItem("gs_2", "07:00 AM", "Early Morning Power Shake", "Calorie-dense smoothie with banana, milk, and soaked nuts.", ScheduleCategory.MEAL),
        ScheduleItem("gs_3", "08:30 AM", "High-Protein Breakfast", "Complex carbs + eggs or paneer + healthy fats.", ScheduleCategory.MEAL),
        ScheduleItem("gs_4", "11:15 AM", "Mid-Morning Calorie Snack", "Trail mix, yogurt, and seasonal fruit.", ScheduleCategory.MEAL),
        ScheduleItem("gs_5", "01:45 PM", "Balanced Anabolic Lunch", "Rice, protein source, lentils, and olive oil salad.", ScheduleCategory.MEAL),
        ScheduleItem("gs_6", "04:45 PM", "Pre-Workout Banana & Hydration", "1 banana + 350 ml water 30 mins before training.", ScheduleCategory.HYDRATION),
        ScheduleItem("gs_7", "05:15 PM", "Strength & Hypertrophy Training", "45-min controlled compound workout (see animated exercises).", ScheduleCategory.WORKOUT),
        ScheduleItem("gs_8", "06:15 PM", "Post-Workout Recovery Meal", "Fast-absorbing protein + sweet potato or fruit.", ScheduleCategory.MEAL),
        ScheduleItem("gs_9", "08:45 PM", "Wholesome Dinner", "Whole grains, lean protein, cooked vegetables & ghee.", ScheduleCategory.MEAL),
        ScheduleItem("gs_10", "10:15 PM", "Stretch & Sleep Prep", "5-min mobility stretch, screens off, 8 hours sleep target.", ScheduleCategory.RECOVERY),
      )

    val exercises =
      listOf(
        ExerciseItem(
          id = "ge_1",
          name = "Controlled Push-Ups",
          type = ExerciseType.PUSH_UPS,
          sets = 4,
          repsOrDuration = "10–15 reps",
          restSeconds = 75,
          timerSeconds = 40,
          targetMuscles = "Chest, Shoulders & Triceps",
          caloriesBurned = 45,
          breathingCue = "Inhale lowering chest for 2s, exhale driving up strongly.",
          steps = listOf(
            "Place hands slightly wider than shoulder-width with core braced.",
            "Lower chest toward the floor in a slow 2-second count, elbows at 45°.",
            "Press back to full lockout without letting hips sag.",
          ),
        ),
        ExerciseItem(
          id = "ge_2",
          name = "Tempo Bodyweight / Goblet Squats",
          type = ExerciseType.BODYWEIGHT_SQUATS,
          sets = 4,
          repsOrDuration = "12–15 reps",
          restSeconds = 90,
          timerSeconds = 45,
          targetMuscles = "Quads, Glutes & Core",
          caloriesBurned = 60,
          breathingCue = "Inhale on the descent, exhale forcefully standing up.",
          steps = listOf(
            "Stand feet shoulder-width apart, toes turned slightly out.",
            "Sit hips back and down until thighs are parallel to the floor.",
            "Pause 1 second at the bottom, then drive through mid-foot to stand.",
          ),
        ),
        ExerciseItem(
          id = "ge_3",
          name = "Overhead Dumbbell / Bottle Press",
          type = ExerciseType.OVERHEAD_PRESS,
          sets = 3,
          repsOrDuration = "10–12 reps",
          restSeconds = 75,
          timerSeconds = 40,
          targetMuscles = "Deltoids, Upper Chest & Triceps",
          caloriesBurned = 40,
          breathingCue = "Exhale pressing weights overhead, inhale lowering smoothly.",
          steps = listOf(
            "Hold dumbbells or weighted backpack at shoulder height, ribs tucked.",
            "Press straight overhead until biceps align near your ears.",
            "Lower slowly back to collarbone level without arching your lower back.",
          ),
        ),
        ExerciseItem(
          id = "ge_4",
          name = "Bent-Over Dumbbell Rows",
          type = ExerciseType.BENT_OVER_ROW,
          sets = 4,
          repsOrDuration = "12 reps / arm",
          restSeconds = 75,
          timerSeconds = 45,
          targetMuscles = "Lats, Rhomboids & Biceps",
          caloriesBurned = 50,
          breathingCue = "Exhale pulling elbows toward hips, inhale extending arms.",
          steps = listOf(
            "Hinge at the hips 45° with a flat, braced spine.",
            "Pull weights toward your lower ribs while squeezing shoulder blades.",
            "Lower with full control to feel a deep stretch in your upper back.",
          ),
        ),
        ExerciseItem(
          id = "ge_5",
          name = "Weighted Glute Bridges",
          type = ExerciseType.GLUTE_BRIDGE,
          sets = 3,
          repsOrDuration = "15 reps",
          restSeconds = 60,
          timerSeconds = 40,
          targetMuscles = "Glutes, Hamstrings & Lower Back",
          caloriesBurned = 35,
          breathingCue = "Exhale driving hips up, hold 1s squeeze at the top.",
          steps = listOf(
            "Lie on your back with knees bent and heels close to glutes.",
            "Drive through heels to lift hips until shoulders-to-knees form a straight line.",
            "Squeeze glutes firmly for 1 second before lowering slowly.",
          ),
        ),
        ExerciseItem(
          id = "ge_6",
          name = "Forearm Plank Hold",
          type = ExerciseType.PLANK_HOLD,
          sets = 3,
          repsOrDuration = "45 seconds",
          restSeconds = 45,
          timerSeconds = 45,
          targetMuscles = "Deep Core, Abs & Stabilizers",
          caloriesBurned = 30,
          breathingCue = "Steady nasal breathing while bracing abs tight.",
          steps = listOf(
            "Stack elbows directly beneath shoulders on a mat.",
            "Squeeze glutes and quads so your body forms a rigid plank.",
            "Keep neck neutral and avoid letting your lower back dip.",
          ),
        ),
      )

    return FitnessPlan(
      goal = FitnessGoal.WEIGHT_GAIN,
      metrics = metrics,
      headlineSummary =
        "Target ${metrics.targetCalories} kcal/day with ${metrics.proteinGrams}g protein to build lean muscle without excess fat.",
      weeklySplit = listOf(
        "Mon & Thu: Upper Body Strength (Push-Ups, Rows, Press)",
        "Tue & Fri: Lower Body & Core (Squats, Bridges, Plank)",
        "Wed & Sat: Mobility, Light Walk & Extra Meal Focus",
        "Sun: Full Rest, Hydration & Meal Prep",
      ),
      methods = methods,
      schedule = schedule,
      dietChart = meals,
      exercises = exercises,
    )
  }

  private fun buildWeightLossPlan(metrics: BodyMetrics): FitnessPlan {
    val cal = metrics.targetCalories
    val meals =
      listOf(
        MealPlanItem(
          id = "loss_meal_1",
          mealSlot = "Metabolic Wake-Up",
          time = "06:45 AM",
          calories = (cal * 0.05).roundToInt(),
          proteinG = 2,
          carbsG = (metrics.carbsGrams * 0.06).roundToInt(),
          fatsG = 3,
          primaryOption =
            MealOption(
              name = "Warm Lemon Water & Soaked Almonds",
              items = listOf(
                "400 ml warm water with 1/2 fresh lemon",
                "4 soaked & peeled almonds",
                "1 cup unsweetened green tea or black coffee",
              ),
              prepNote = "Hydrates overnight dehydration and gently boosts alertness before cardio.",
            ),
          alternateOption =
            MealOption(
              name = "Cinnamon Chia Detox Drink",
              items = listOf(
                "350 ml water with 1 tsp soaked chia seeds",
                "Pinch of Ceylon cinnamon",
                "4 walnuts or almonds",
              ),
              prepNote = "Soluble fiber helps curb early morning sugar cravings.",
            ),
        ),
        MealPlanItem(
          id = "loss_meal_2",
          mealSlot = "High-Protein Breakfast",
          time = "08:30 AM",
          calories = (cal * 0.24).roundToInt(),
          proteinG = (metrics.proteinGrams * 0.26).roundToInt(),
          carbsG = (metrics.carbsGrams * 0.26).roundToInt(),
          fatsG = (metrics.fatsGrams * 0.22).roundToInt(),
          primaryOption =
            MealOption(
              name = "Egg-White Veggie Omelette & Oats",
              items = listOf(
                "3 egg whites + 1 whole egg with spinach, tomato & onion",
                "40 g masala or rolled oats cooked in water",
                "1/2 bowl fresh berries or papaya",
              ),
              prepNote = "High volume, low calorie density—keeps hunger away for 4+ hours.",
            ),
          alternateOption =
            MealOption(
              name = "Moong Dal Chilla & Mint Curd",
              items = listOf(
                "2 crisp green moong dal pancakes stuffed with grated paneer",
                "100 g low-fat curd with mint chutney",
                "1 small apple",
              ),
              prepNote = "Rich vegetarian protein breakfast with low glycemic load.",
            ),
        ),
        MealPlanItem(
          id = "loss_meal_3",
          mealSlot = "Mid-Morning Satiety Snack",
          time = "11:30 AM",
          calories = (cal * 0.10).roundToInt(),
          proteinG = (metrics.proteinGrams * 0.08).roundToInt(),
          carbsG = (metrics.carbsGrams * 0.14).roundToInt(),
          fatsG = (metrics.fatsGrams * 0.08).roundToInt(),
          primaryOption =
            MealOption(
              name = "Spiced Buttermilk & Cucumber Bowl",
              items = listOf(
                "250 ml chaas / buttermilk with roasted cumin",
                "1 bowl sliced cucumber, carrots & guava",
                "1 tbsp roasted flax seeds",
              ),
              prepNote = "Cools digestion and adds crunch with minimal calories.",
            ),
          alternateOption =
            MealOption(
              name = "Roasted Makhana & Green Tea",
              items = listOf(
                "30 g dry-roasted fox nuts (makhana) with turmeric & pepper",
                "1 cup green tea",
                "100 g watermelon or pear",
              ),
              prepNote = "Crunchy low-calorie snack under 150 kcal.",
            ),
        ),
        MealPlanItem(
          id = "loss_meal_4",
          mealSlot = "Lean Balanced Lunch",
          time = "01:45 PM",
          calories = (cal * 0.29).roundToInt(),
          proteinG = (metrics.proteinGrams * 0.30).roundToInt(),
          carbsG = (metrics.carbsGrams * 0.28).roundToInt(),
          fatsG = (metrics.fatsGrams * 0.27).roundToInt(),
          primaryOption =
            MealOption(
              name = "Grilled Chicken / Fish & Quinoa Salad",
              items = listOf(
                "150 g grilled chicken breast or white fish",
                "1 cup cooked quinoa or 1 multigrain roti",
                "2 cups mixed greens, bell peppers & lemon dressing",
              ),
              prepNote = "Half the plate is fibrous vegetables to maximize fullness on a deficit.",
            ),
          alternateOption =
            MealOption(
              name = "Sprouts Salad, Dal & Multigrain Roti",
              items = listOf(
                "100 g grilled tofu or low-fat paneer",
                "1 bowl yellow dal + 1 multigrain roti",
                "1 large bowl mixed kachumber & steamed broccoli",
              ),
              prepNote = "Zero heavy cream or excess oil; steady afternoon energy without crash.",
            ),
        ),
        MealPlanItem(
          id = "loss_meal_5",
          mealSlot = "Pre-Workout Energy",
          time = "05:00 PM",
          calories = (cal * 0.10).roundToInt(),
          proteinG = (metrics.proteinGrams * 0.10).roundToInt(),
          carbsG = (metrics.carbsGrams * 0.12).roundToInt(),
          fatsG = (metrics.fatsGrams * 0.10).roundToInt(),
          primaryOption =
            MealOption(
              name = "Roasted Chana & Black Coffee",
              items = listOf(
                "30 g dry-roasted Bengal gram (chana)",
                "1 small orange or 1/2 apple",
                "1 cup black coffee (optional pre-workout)",
              ),
              prepNote = "Sustained energy for HIIT without stomach heaviness.",
            ),
          alternateOption =
            MealOption(
              name = "Greek Yogurt & Chia Berry Cup",
              items = listOf(
                "120 g plain low-fat Greek yogurt",
                "Handful of blueberries or strawberries",
                "1 tsp chia seeds",
              ),
              prepNote = "Light protein boost 45 minutes prior to evening training.",
            ),
        ),
        MealPlanItem(
          id = "loss_meal_6",
          mealSlot = "Light Early Dinner",
          time = "08:00 PM",
          calories = (cal * 0.22).roundToInt(),
          proteinG = (metrics.proteinGrams * 0.24).roundToInt(),
          carbsG = (metrics.carbsGrams * 0.14).roundToInt(),
          fatsG = (metrics.fatsGrams * 0.30).roundToInt(),
          primaryOption =
            MealOption(
              name = "Stir-Fried Tofu / Chicken & Clear Soup",
              items = listOf(
                "140 g grilled chicken, fish, or firm tofu",
                "2 cups sautéed zucchini, beans, mushroom & broccoli (1 tsp olive oil)",
                "1 warm bowl clear vegetable & pepper soup",
              ),
              prepNote = "Low-carb, high-protein evening meal supports overnight fat oxidation.",
            ),
          alternateOption =
            MealOption(
              name = "Paneer Tikka & Grilled Veggies",
              items = listOf(
                "120 g air-fried or pan-seared low-fat paneer tikka",
                "Roasted cauliflower, capsicum & spinach salad",
                "1 bowl clear lentil broth",
              ),
              prepNote = "Finish dinner at least 2 hours before sleep for optimal digestion.",
            ),
        ),
      )

    val methods =
      listOf(
        MethodTip(
          id = "l_m1",
          title = "Sustainable Calorie Deficit",
          highlight = "-450 kcal/day",
          description =
            "A moderate deficit preserves lean muscle and prevents metabolic slowdown, targeting a safe 0.5 kg fat loss per week without crash dieting.",
        ),
        MethodTip(
          id = "l_m2",
          title = "Protein-First & Fiber Volume",
          highlight = "${metrics.proteinGrams}g Protein",
          description =
            "Prioritize lean protein and leafy/cruciferous vegetables in every meal. Protein has the highest thermic effect and slashes hunger hormones.",
        ),
        MethodTip(
          id = "l_m3",
          title = "HIIT + Resistance Combo",
          highlight = "8,500+ Steps/day",
          description =
            "Combine high-intensity bodyweight circuits (jumping jacks, burpees, mountain climbers) with daily brisk walking to maximize total daily burn.",
        ),
        MethodTip(
          id = "l_m4",
          title = "Zero Liquid Sugar & Early Dinner",
          highlight = "2h Before Bed",
          description =
            "Swap sodas and packaged juices for water, buttermilk, or green tea, and finish dinner 2 hours before sleeping to improve insulin sensitivity.",
        ),
      )

    val schedule =
      listOf(
        ScheduleItem("ls_1", "06:30 AM", "Wake Up & Warm Lemon Water", "400 ml warm water + 10 mins morning sunlight.", ScheduleCategory.HYDRATION),
        ScheduleItem("ls_2", "07:00 AM", "Brisk Morning Walk / Mobility", "20–30 min brisk walk to elevate daily NEAT step count.", ScheduleCategory.WORKOUT),
        ScheduleItem("ls_3", "08:30 AM", "High-Protein Breakfast", "Eggs or moong chilla + fiber-rich berries.", ScheduleCategory.MEAL),
        ScheduleItem("ls_4", "11:30 AM", "Hydration + Low-Calorie Crunch", "Buttermilk or green tea with cucumber & seeds.", ScheduleCategory.MEAL),
        ScheduleItem("ls_5", "01:45 PM", "Fiber-Loaded Balanced Lunch", "50% greens, lean protein, controlled whole grains.", ScheduleCategory.MEAL),
        ScheduleItem("ls_6", "05:00 PM", "Light Pre-Workout Fuel", "Roasted chana or yogurt + 400 ml water.", ScheduleCategory.HYDRATION),
        ScheduleItem("ls_7", "05:45 PM", "Fat-Burn HIIT & Core Session", "35-min animated circuit: Jacks, Mountain Climbers, Burpees & Plank.", ScheduleCategory.WORKOUT),
        ScheduleItem("ls_8", "07:15 PM", "Cool-Down Hydration", "500 ml water with a pinch of rock salt or electrolytes.", ScheduleCategory.HYDRATION),
        ScheduleItem("ls_9", "08:00 PM", "Light High-Protein Dinner", "Soup + lean protein + sautéed vegetables (low carb).", ScheduleCategory.MEAL),
        ScheduleItem("ls_10", "10:15 PM", "Sleep & Cortisol Reset", "7.5–8 hours quality sleep keeps fat-burning hormones optimal.", ScheduleCategory.RECOVERY),
      )

    val exercises =
      listOf(
        ExerciseItem(
          id = "le_1",
          name = "Jumping Jacks",
          type = ExerciseType.JUMPING_JACKS,
          sets = 3,
          repsOrDuration = "45 seconds",
          restSeconds = 20,
          timerSeconds = 45,
          targetMuscles = "Full-Body Cardio & Calves",
          caloriesBurned = 55,
          breathingCue = "Rhythmic inhale as arms open, exhale bringing arms down.",
          steps = listOf(
            "Start upright with feet together and arms at your sides.",
            "Jump feet wide while sweeping arms cleanly overhead.",
            "Land softly on the balls of your feet and repeat at brisk tempo.",
          ),
        ),
        ExerciseItem(
          id = "le_2",
          name = "High Knees Sprint",
          type = ExerciseType.HIGH_KNEES,
          sets = 4,
          repsOrDuration = "30 seconds",
          restSeconds = 25,
          timerSeconds = 30,
          targetMuscles = "Hip Flexors, Core & Heart Rate",
          caloriesBurned = 65,
          breathingCue = "Quick crisp breaths synced with arm drive.",
          steps = listOf(
            "Stand tall with core engaged and elbows bent at 90°.",
            "Drive one knee up to waist height while pumping opposite arm.",
            "Alternate legs rapidly while staying light on your forefoot.",
          ),
        ),
        ExerciseItem(
          id = "le_3",
          name = "Mountain Climbers",
          type = ExerciseType.MOUNTAIN_CLIMBERS,
          sets = 4,
          repsOrDuration = "35 seconds",
          restSeconds = 25,
          timerSeconds = 35,
          targetMuscles = "Lower Abs, Shoulders & Cardio",
          caloriesBurned = 60,
          breathingCue = "Exhale sharply on each knee drive toward chest.",
          steps = listOf(
            "Start in a strong high-plank position with hands under shoulders.",
            "Drive right knee swiftly toward your chest, keeping hips flat.",
            "Switch legs explosively without bouncing your lower back.",
          ),
        ),
        ExerciseItem(
          id = "le_4",
          name = "Athletic Burpees",
          type = ExerciseType.BURPEES,
          sets = 3,
          repsOrDuration = "12 reps / 40s",
          restSeconds = 35,
          timerSeconds = 40,
          targetMuscles = "Full-Body Conditioning & Fat Burn",
          caloriesBurned = 80,
          breathingCue = "Inhale dropping into plank, exhale jumping vertically.",
          steps = listOf(
            "Squat down and place palms firmly on the floor.",
            "Kick or step both feet back into a tight plank position.",
            "Hop feet forward to hands and explode into a vertical reach jump.",
          ),
        ),
        ExerciseItem(
          id = "le_5",
          name = "Alternating Reverse Lunges",
          type = ExerciseType.LUNGES,
          sets = 3,
          repsOrDuration = "16 reps total",
          restSeconds = 30,
          timerSeconds = 45,
          targetMuscles = "Glutes, Hamstrings & Quads",
          caloriesBurned = 45,
          breathingCue = "Inhale stepping back, exhale pushing through front heel.",
          steps = listOf(
            "Stand tall with hands on hips or clasped in front of chest.",
            "Step one foot backward and lower until both knees form 90° angles.",
            "Drive through the front heel to return standing and switch legs.",
          ),
        ),
        ExerciseItem(
          id = "le_6",
          name = "Bicycle Crunches",
          type = ExerciseType.BICYCLE_CRUNCH,
          sets = 3,
          repsOrDuration = "40 seconds",
          restSeconds = 25,
          timerSeconds = 40,
          targetMuscles = "Obliques, Upper & Lower Abs",
          caloriesBurned = 40,
          breathingCue = "Exhale twisting elbow toward opposite knee; never pull neck.",
          steps = listOf(
            "Lie on your back with fingertips lightly behind ears and legs raised.",
            "Rotate torso to bring right elbow toward left knee while extending right leg.",
            "Switch sides in a smooth, controlled pedaling motion.",
          ),
        ),
      )

    return FitnessPlan(
      goal = FitnessGoal.WEIGHT_LOSS,
      metrics = metrics,
      headlineSummary =
        "Target ${metrics.targetCalories} kcal/day with ${metrics.proteinGrams}g protein + HIIT circuits for steady fat loss.",
      weeklySplit = listOf(
        "Mon, Wed & Fri: Full-Body HIIT & Core Burn (35 min)",
        "Tue & Thu: Lower Body Toning + 30-min Brisk Walk",
        "Sat: Active Recovery Yoga & 10,000 Steps Challenge",
        "Sun: Rest, Hydration & Weekly Weight Check-In",
      ),
      methods = methods,
      schedule = schedule,
      dietChart = meals,
      exercises = exercises,
    )
  }
}

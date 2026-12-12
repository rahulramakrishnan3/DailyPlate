package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

enum class MealType(val label: String, val timeHint: String) {
    BREAKFAST("Breakfast", "7:00 – 10:00"),
    LUNCH("Lunch", "12:00 – 14:30"),
    DINNER("Dinner", "18:00 – 21:00"),
    SNACK("Snacks", "Anytime");

    companion object {
        fun fromRaw(raw: String?): MealType =
            entries.firstOrNull { it.name == raw } ?: BREAKFAST
    }
}

enum class DietPreset(
    val label: String,
    val subtitle: String,
    val proteinPercent: Int,
    val carbsPercent: Int,
    val fatPercent: Int
) {
    BALANCED("Balanced", "30% P · 40% C · 30% F", 30, 40, 30),
    HIGH_PROTEIN("High Protein", "35% P · 35% C · 30% F", 35, 35, 30),
    LOW_CARB("Low Carb", "35% P · 25% C · 40% F", 35, 25, 40),
    ENDURANCE("Active / Carb", "25% P · 50% C · 25% F", 25, 50, 25),
    CUSTOM("Custom", "Tailored macro grams", 30, 40, 30);

    fun calculateTargets(calorieGoal: Long): Triple<Long, Long, Long> {
        val proteinG = ((calorieGoal * proteinPercent / 100.0) / 4.0).roundToLong().coerceIn(10L, 600L)
        val carbsG = ((calorieGoal * carbsPercent / 100.0) / 4.0).roundToLong().coerceIn(0L, 1000L)
        val fatG = ((calorieGoal * fatPercent / 100.0) / 9.0).roundToLong().coerceIn(10L, 400L)
        return Triple(proteinG, carbsG, fatG)
    }

    companion object {
        fun fromRaw(raw: String?): DietPreset =
            entries.firstOrNull { it.name == raw } ?: BALANCED
    }
}

@Keep
@IgnoreExtraProperties
data class UserNutritionProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "DailyPlate Member",
    val calorieGoal: Long = 2000L,
    val proteinGoalG: Long = 150L,
    val carbsGoalG: Long = 200L,
    val fatGoalG: Long = 67L,
    val waterGoalMl: Long = 2500L,
    val dietPreset: String = DietPreset.BALANCED.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val presetEnum: DietPreset
        get() = DietPreset.fromRaw(dietPreset)
}

@Keep
@IgnoreExtraProperties
data class MealEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val mealType: String = MealType.BREAKFAST.name,
    val name: String = "",
    val servingSize: String = "",
    val calories: Long = 0L,
    val proteinG: Long = 0L,
    val carbsG: Long = 0L,
    val fatG: Long = 0L,
    val eaten: Boolean = true,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val mealTypeEnum: MealType
        get() = MealType.fromRaw(mealType)
}

@Keep
@IgnoreExtraProperties
data class DailyWaterLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val waterMl: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomFood(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val defaultMealType: String = MealType.LUNCH.name,
    val servingSize: String = "",
    val calories: Long = 0L,
    val proteinG: Long = 0L,
    val carbsG: Long = 0L,
    val fatG: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val mealTypeEnum: MealType
        get() = MealType.fromRaw(defaultMealType)
}

data class DailyNutritionSummary(
    val loggedCalories: Long = 0L,
    val loggedProteinG: Long = 0L,
    val loggedCarbsG: Long = 0L,
    val loggedFatG: Long = 0L,
    val plannedCalories: Long = 0L,
    val plannedProteinG: Long = 0L,
    val plannedCarbsG: Long = 0L,
    val plannedFatG: Long = 0L,
    val loggedMealCount: Int = 0,
    val plannedMealCount: Int = 0
) {
    val totalPlannedAndLoggedCalories: Long
        get() = loggedCalories + plannedCalories

    val proteinCalorieShare: Float
        get() {
            val total = (loggedProteinG * 4L) + (loggedCarbsG * 4L) + (loggedFatG * 9L)
            return if (total > 0L) (loggedProteinG * 4f) / total else 0f
        }

    val carbsCalorieShare: Float
        get() {
            val total = (loggedProteinG * 4L) + (loggedCarbsG * 4L) + (loggedFatG * 9L)
            return if (total > 0L) (loggedCarbsG * 4f) / total else 0f
        }

    val fatCalorieShare: Float
        get() {
            val total = (loggedProteinG * 4L) + (loggedCarbsG * 4L) + (loggedFatG * 9L)
            return if (total > 0L) (loggedFatG * 9f) / total else 0f
        }
}

data class DayTrendPoint(
    val dateKey: String,
    val shortDayLabel: String,
    val dayOfMonth: String,
    val calories: Long,
    val proteinG: Long,
    val carbsG: Long,
    val fatG: Long,
    val isToday: Boolean
)

object DateKeyUtils {
    private fun keyFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private fun headerFormat() = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
    private fun shortDayFormat() = SimpleDateFormat("EEE", Locale.getDefault())
    private fun dayNumFormat() = SimpleDateFormat("d", Locale.getDefault())

    fun todayKey(): String = keyFormat().format(Date())

    fun parseToCalendar(dateKey: String): Calendar {
        val cal = Calendar.getInstance()
        val parsed = runCatching { keyFormat().parse(dateKey) }.getOrNull()
        if (parsed != null) {
            cal.time = parsed
        }
        return cal
    }

    fun shiftDays(dateKey: String, deltaDays: Int): String {
        val cal = parseToCalendar(dateKey)
        cal.add(Calendar.DAY_OF_YEAR, deltaDays)
        return keyFormat().format(cal.time)
    }

    fun formatDisplayDate(dateKey: String): String {
        val today = todayKey()
        val yesterday = shiftDays(today, -1)
        val tomorrow = shiftDays(today, 1)
        return when (dateKey) {
            today -> "Today · ${headerFormat().format(parseToCalendar(dateKey).time)}"
            yesterday -> "Yesterday · ${headerFormat().format(parseToCalendar(dateKey).time)}"
            tomorrow -> "Tomorrow · ${headerFormat().format(parseToCalendar(dateKey).time)}"
            else -> headerFormat().format(parseToCalendar(dateKey).time)
        }
    }

    fun shortWeekday(dateKey: String): String =
        shortDayFormat().format(parseToCalendar(dateKey).time).take(3)

    fun dayOfMonth(dateKey: String): String =
        dayNumFormat().format(parseToCalendar(dateKey).time)

    fun lastNDaysKeys(days: Int, endDateKey: String = todayKey()): List<String> =
        ((days - 1) downTo 0).map { offset -> shiftDays(endDateKey, -offset) }

    fun surroundingWeekKeys(centerDateKey: String): List<String> =
        (-3..3).map { offset -> shiftDays(centerDateKey, offset) }
}

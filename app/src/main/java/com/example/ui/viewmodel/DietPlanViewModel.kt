package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CatalogFoodItem
import com.example.data.CustomFood
import com.example.data.DailyNutritionSummary
import com.example.data.DailyWaterLog
import com.example.data.DateKeyUtils
import com.example.data.DayTrendPoint
import com.example.data.DietPlanTemplate
import com.example.data.DietPreset
import com.example.data.MealEntry
import com.example.data.MealType
import com.example.data.NutritionRepository
import com.example.data.UserNutritionProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface StreamState<out T> {
    data object Loading : StreamState<Nothing>
    data class Success<T>(val data: T) : StreamState<T>
    data class Error(val message: String) : StreamState<Nothing>
}

data class DietDashboardUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val selectedDateKey: String = DateKeyUtils.todayKey(),
    val profile: UserNutritionProfile = UserNutritionProfile(),
    val mealsForSelectedDate: List<MealEntry> = emptyList(),
    val summary: DailyNutritionSummary = DailyNutritionSummary(),
    val waterMl: Long = 0L,
    val customFoods: List<CustomFood> = emptyList(),
    val weeklyTrend: List<DayTrendPoint> = emptyList(),
    val isMutating: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class DietPlanViewModel(
    private val repository: NutritionRepository,
    private val currentUserId: String,
    private val initialDisplayName: String
) : ViewModel() {

    private val _selectedDateKey = MutableStateFlow(DateKeyUtils.todayKey())
    private val _isMutating = MutableStateFlow(false)
    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val sevenDaysAgoKey: String = DateKeyUtils.shiftDays(DateKeyUtils.todayKey(), -6)

    private val profileFlow: StateFlow<StreamState<UserNutritionProfile?>> =
        repository.observeProfile(currentUserId)
            .asSafeStreamState("Failed to load nutrition profile")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = StreamState.Loading
            )

    private val mealsForDateFlow: StateFlow<StreamState<List<MealEntry>>> =
        _selectedDateKey
            .flatMapLatest { dateKey ->
                repository.observeMealsForDate(currentUserId, dateKey)
                    .asSafeStreamState("Failed to load daily meals")
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = StreamState.Loading
            )

    private val waterForDateFlow: StateFlow<StreamState<DailyWaterLog?>> =
        _selectedDateKey
            .flatMapLatest { dateKey ->
                repository.observeWaterForDate(currentUserId, dateKey)
                    .asSafeStreamState("Failed to load hydration log")
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = StreamState.Loading
            )

    private val recentMealsFlow: StateFlow<StreamState<List<MealEntry>>> =
        repository.observeRecentMeals(currentUserId, sevenDaysAgoKey)
            .asSafeStreamState("Failed to load weekly history")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = StreamState.Loading
            )

    private val customFoodsFlow: StateFlow<StreamState<List<CustomFood>>> =
        repository.observeCustomFoods(currentUserId)
            .asSafeStreamState("Failed to load saved foods")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = StreamState.Loading
            )

    private val primaryDataFlow = combine(
        _selectedDateKey,
        profileFlow,
        mealsForDateFlow,
        waterForDateFlow
    ) { dateKey, profileState, mealsState, waterState ->
        PrimaryData(dateKey, profileState, mealsState, waterState)
    }

    val uiState: StateFlow<DietDashboardUiState> = combine(
        primaryDataFlow,
        recentMealsFlow,
        customFoodsFlow,
        _isMutating
    ) { primary, recentState, customFoodsState, mutating ->
        val streamError = listOf(
            primary.profileState,
            primary.mealsState,
            primary.waterState,
            recentState,
            customFoodsState
        ).filterIsInstance<StreamState.Error>().firstOrNull()?.message

        val isLoading = primary.profileState is StreamState.Loading &&
            primary.mealsState is StreamState.Loading &&
            streamError == null

        val profile = (primary.profileState as? StreamState.Success)?.data
            ?: UserNutritionProfile(
                userId = currentUserId,
                displayName = initialDisplayName.ifBlank { "DailyPlate Member" }
            )

        val meals = (primary.mealsState as? StreamState.Success)?.data ?: emptyList()
        val waterMl = (primary.waterState as? StreamState.Success)?.data?.waterMl ?: 0L
        val recentMeals = (recentState as? StreamState.Success)?.data ?: emptyList()
        val customFoods = (customFoodsState as? StreamState.Success)?.data ?: emptyList()

        val summary = computeSummary(meals)
        val trend = computeSevenDayTrend(recentMeals)

        DietDashboardUiState(
            isLoading = isLoading,
            errorMessage = streamError,
            selectedDateKey = primary.dateKey,
            profile = profile,
            mealsForSelectedDate = meals,
            summary = summary,
            waterMl = waterMl,
            customFoods = customFoods,
            weeklyTrend = trend,
            isMutating = mutating
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = DietDashboardUiState(isLoading = true)
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultProfile(initialDisplayName)
        }
    }

    fun selectDate(dateKey: String) {
        _selectedDateKey.value = dateKey
    }

    fun stepDate(deltaDays: Int) {
        _selectedDateKey.value = DateKeyUtils.shiftDays(_selectedDateKey.value, deltaDays)
    }

    fun jumpToToday() {
        _selectedDateKey.value = DateKeyUtils.todayKey()
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun logQuickFood(
        item: CatalogFoodItem,
        mealTypeOverride: MealType = item.mealType,
        servingMultiplier: Double = 1.0,
        markEaten: Boolean = true
    ) {
        val factor = servingMultiplier.coerceIn(0.25, 4.0)
        val servingLabel = if (factor == 1.0) {
            item.servingSize
        } else {
            "${formatMultiplier(factor)} × ${item.servingSize}"
        }
        addMeal(
            mealType = mealTypeOverride,
            name = item.name,
            servingSize = servingLabel,
            calories = (item.calories * factor).toLong(),
            proteinG = (item.proteinG * factor).toLong(),
            carbsG = (item.carbsG * factor).toLong(),
            fatG = (item.fatG * factor).toLong(),
            eaten = markEaten,
            notes = null
        )
    }

    fun logCustomFood(
        food: CustomFood,
        mealTypeOverride: MealType = food.mealTypeEnum,
        markEaten: Boolean = true
    ) {
        addMeal(
            mealType = mealTypeOverride,
            name = food.name,
            servingSize = food.servingSize,
            calories = food.calories,
            proteinG = food.proteinG,
            carbsG = food.carbsG,
            fatG = food.fatG,
            eaten = markEaten,
            notes = null
        )
    }

    fun addMeal(
        mealType: MealType,
        name: String,
        servingSize: String,
        calories: Long,
        proteinG: Long,
        carbsG: Long,
        fatG: Long,
        eaten: Boolean,
        notes: String?,
        alsoSaveAsFavorite: Boolean = false
    ) {
        val dateKey = _selectedDateKey.value
        runMutation(
            successMessage = if (eaten) "Logged $name" else "Planned $name"
        ) {
            val addResult = repository.addMeal(
                dateKey = dateKey,
                mealType = mealType,
                name = name,
                servingSize = servingSize,
                calories = calories,
                proteinG = proteinG,
                carbsG = carbsG,
                fatG = fatG,
                eaten = eaten,
                notes = notes
            )
            if (addResult.isSuccess && alsoSaveAsFavorite) {
                repository.saveCustomFood(
                    name = name,
                    defaultMealType = mealType,
                    servingSize = servingSize,
                    calories = calories,
                    proteinG = proteinG,
                    carbsG = carbsG,
                    fatG = fatG
                )
            }
            addResult
        }
    }

    fun updateMeal(
        mealId: String,
        mealType: MealType,
        name: String,
        servingSize: String,
        calories: Long,
        proteinG: Long,
        carbsG: Long,
        fatG: Long,
        eaten: Boolean,
        notes: String?
    ) {
        val dateKey = _selectedDateKey.value
        runMutation(successMessage = "Updated $name") {
            repository.updateMeal(
                mealId = mealId,
                dateKey = dateKey,
                mealType = mealType,
                name = name,
                servingSize = servingSize,
                calories = calories,
                proteinG = proteinG,
                carbsG = carbsG,
                fatG = fatG,
                eaten = eaten,
                notes = notes
            )
        }
    }

    fun toggleMealEaten(meal: MealEntry) {
        val nextState = !meal.eaten
        runMutation(
            successMessage = if (nextState) "Marked ${meal.name} as eaten" else "Moved ${meal.name} to planned"
        ) {
            repository.toggleMealEaten(meal.id, nextState)
        }
    }

    fun deleteMeal(meal: MealEntry) {
        runMutation(successMessage = "Removed ${meal.name}") {
            repository.deleteMeal(meal.id)
        }
    }

    fun adjustWater(deltaMl: Long) {
        val dateKey = _selectedDateKey.value
        val nextAmount = (uiState.value.waterMl + deltaMl).coerceIn(0L, 15000L)
        runMutation(successMessage = null) {
            repository.updateWaterIntake(dateKey, nextAmount)
        }
    }

    fun applyDietPlan(
        template: DietPlanTemplate,
        markAsEaten: Boolean,
        replaceExistingForDay: Boolean,
        syncGoalsToPlan: Boolean
    ) {
        val dateKey = _selectedDateKey.value
        val currentProfile = uiState.value.profile
        runMutation(successMessage = "Applied ${template.title} to ${DateKeyUtils.formatDisplayDate(dateKey)}") {
            val planResult = repository.applyDietPlan(
                dateKey = dateKey,
                template = template,
                markAsEaten = markAsEaten,
                replaceExistingMealsForDay = replaceExistingForDay
            )
            if (planResult.isSuccess && syncGoalsToPlan) {
                repository.saveNutritionGoals(
                    displayName = currentProfile.displayName,
                    calorieGoal = template.totalCalories.coerceIn(500L, 10000L),
                    proteinGoalG = template.totalProteinG.coerceIn(10L, 600L),
                    carbsGoalG = template.totalCarbsG.coerceIn(0L, 1000L),
                    fatGoalG = template.totalFatG.coerceIn(10L, 400L),
                    waterGoalMl = currentProfile.waterGoalMl,
                    dietPreset = template.preset
                )
            }
            planResult
        }
    }

    fun saveCustomFood(
        name: String,
        defaultMealType: MealType,
        servingSize: String,
        calories: Long,
        proteinG: Long,
        carbsG: Long,
        fatG: Long
    ) {
        runMutation(successMessage = "Saved $name to My Foods") {
            repository.saveCustomFood(
                name = name,
                defaultMealType = defaultMealType,
                servingSize = servingSize,
                calories = calories,
                proteinG = proteinG,
                carbsG = carbsG,
                fatG = fatG
            )
        }
    }

    fun deleteCustomFood(food: CustomFood) {
        runMutation(successMessage = "Deleted ${food.name}") {
            repository.deleteCustomFood(food.id)
        }
    }

    fun saveNutritionGoals(
        displayName: String,
        calorieGoal: Long,
        proteinGoalG: Long,
        carbsGoalG: Long,
        fatGoalG: Long,
        waterGoalMl: Long,
        dietPreset: DietPreset
    ) {
        runMutation(successMessage = "Daily nutrition targets updated") {
            repository.saveNutritionGoals(
                displayName = displayName,
                calorieGoal = calorieGoal,
                proteinGoalG = proteinGoalG,
                carbsGoalG = carbsGoalG,
                fatGoalG = fatGoalG,
                waterGoalMl = waterGoalMl,
                dietPreset = dietPreset
            )
        }
    }

    private fun runMutation(
        successMessage: String?,
        block: suspend () -> Result<Unit>
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            try {
                val result = block()
                result.onSuccess {
                    if (successMessage != null) {
                        _feedbackMessage.value = successMessage
                    }
                }.onFailure { error ->
                    _feedbackMessage.value = error.localizedMessage ?: "Something went wrong. Please try again."
                }
            } finally {
                _isMutating.value = false
            }
        }
    }

    private fun <T> Flow<T>.asSafeStreamState(fallbackMessage: String): Flow<StreamState<T>> =
        this.map<T, StreamState<T>> { StreamState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackMessage, rootError)
                emit(StreamState.Error(rootError.localizedMessage ?: fallbackMessage))
            }

    private fun computeSummary(meals: List<MealEntry>): DailyNutritionSummary {
        var loggedCal = 0L
        var loggedP = 0L
        var loggedC = 0L
        var loggedF = 0L
        var loggedCount = 0
        var plannedCal = 0L
        var plannedP = 0L
        var plannedC = 0L
        var plannedF = 0L
        var plannedCount = 0

        for (meal in meals) {
            if (meal.eaten) {
                loggedCal += meal.calories
                loggedP += meal.proteinG
                loggedC += meal.carbsG
                loggedF += meal.fatG
                loggedCount++
            } else {
                plannedCal += meal.calories
                plannedP += meal.proteinG
                plannedC += meal.carbsG
                plannedF += meal.fatG
                plannedCount++
            }
        }
        return DailyNutritionSummary(
            loggedCalories = loggedCal,
            loggedProteinG = loggedP,
            loggedCarbsG = loggedC,
            loggedFatG = loggedF,
            plannedCalories = plannedCal,
            plannedProteinG = plannedP,
            plannedCarbsG = plannedC,
            plannedFatG = plannedF,
            loggedMealCount = loggedCount,
            plannedMealCount = plannedCount
        )
    }

    private fun computeSevenDayTrend(recentMeals: List<MealEntry>): List<DayTrendPoint> {
        val today = DateKeyUtils.todayKey()
        val grouped = recentMeals.filter { it.eaten }.groupBy { it.dateKey }
        return DateKeyUtils.lastNDaysKeys(7, today).map { key ->
            val dayMeals = grouped[key].orEmpty()
            DayTrendPoint(
                dateKey = key,
                shortDayLabel = DateKeyUtils.shortWeekday(key),
                dayOfMonth = DateKeyUtils.dayOfMonth(key),
                calories = dayMeals.sumOf { it.calories },
                proteinG = dayMeals.sumOf { it.proteinG },
                carbsG = dayMeals.sumOf { it.carbsG },
                fatG = dayMeals.sumOf { it.fatG },
                isToday = key == today
            )
        }
    }

    private fun formatMultiplier(value: Double): String =
        if (value % 1.0 == 0.0) "${value.toInt()}×" else "${value}×"

    private data class PrimaryData(
        val dateKey: String,
        val profileState: StreamState<UserNutritionProfile?>,
        val mealsState: StreamState<List<MealEntry>>,
        val waterState: StreamState<DailyWaterLog?>
    )

    private companion object {
        const val TAG = "DietPlanVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}

package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class NutritionRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun userDocRef(uid: String) = db.collection("users").document(uid)
    private fun mealsColRef(uid: String) = userDocRef(uid).collection("meals")
    private fun waterDocRef(uid: String, dateKey: String) =
        userDocRef(uid).collection("dailyWater").document(dateKey)
    private fun customFoodsColRef(uid: String) = userDocRef(uid).collection("customFoods")

    fun observeProfile(userId: String): Flow<UserNutritionProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            userDocRef(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserNutritionProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    fun observeMealsForDate(userId: String, dateKey: String): Flow<List<MealEntry>> = flow {
        val path = "users/$userId/meals"
        emitAll(
            mealsColRef(userId)
                .whereEqualTo("dateKey", dateKey)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MealEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareBy<MealEntry> { it.mealTypeEnum.ordinal }
                            .thenBy { it.createdAt ?: Timestamp(0, 0) }
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeRecentMeals(userId: String, startDateKey: String): Flow<List<MealEntry>> = flow {
        val path = "users/$userId/meals"
        emitAll(
            mealsColRef(userId)
                .whereGreaterThanOrEqualTo("dateKey", startDateKey)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MealEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeWaterForDate(userId: String, dateKey: String): Flow<DailyWaterLog?> = flow {
        val path = "users/$userId/dailyWater/$dateKey"
        emitAll(
            waterDocRef(userId, dateKey)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            DailyWaterLog::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    fun observeCustomFoods(userId: String): Flow<List<CustomFood>> = flow {
        val path = "users/$userId/customFoods"
        emitAll(
            customFoodsColRef(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CustomFood::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun ensureDefaultProfile(displayName: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDocRef(uid)
            path = ref.path
            val existing = ref.get().await()
            if (!existing.exists()) {
                val cleanName = displayName.trim().take(80).ifEmpty { "DailyPlate Member" }
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "calorieGoal" to 2000L,
                    "proteinGoalG" to 150L,
                    "carbsGoalG" to 200L,
                    "fatGoalG" to 67L,
                    "waterGoalMl" to 2500L,
                    "dietPreset" to DietPreset.BALANCED.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveNutritionGoals(
        displayName: String,
        calorieGoal: Long,
        proteinGoalG: Long,
        carbsGoalG: Long,
        fatGoalG: Long,
        waterGoalMl: Long,
        dietPreset: DietPreset
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDocRef(uid)
            path = ref.path

            val cleanName = displayName.trim().take(80).ifEmpty { "DailyPlate Member" }
            val safeCal = calorieGoal.coerceIn(500L, 10000L)
            val safeProtein = proteinGoalG.coerceIn(10L, 600L)
            val safeCarbs = carbsGoalG.coerceIn(0L, 1000L)
            val safeFat = fatGoalG.coerceIn(10L, 400L)
            val safeWater = waterGoalMl.coerceIn(500L, 10000L)

            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "displayName" to cleanName,
                        "calorieGoal" to safeCal,
                        "proteinGoalG" to safeProtein,
                        "carbsGoalG" to safeCarbs,
                        "fatGoalG" to safeFat,
                        "waterGoalMl" to safeWater,
                        "dietPreset" to dietPreset.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to cleanName,
                        "calorieGoal" to safeCal,
                        "proteinGoalG" to safeProtein,
                        "carbsGoalG" to safeCarbs,
                        "fatGoalG" to safeFat,
                        "waterGoalMl" to safeWater,
                        "dietPreset" to dietPreset.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addMeal(
        dateKey: String,
        mealType: MealType,
        name: String,
        servingSize: String,
        calories: Long,
        proteinG: Long,
        carbsG: Long,
        fatG: Long,
        eaten: Boolean,
        notes: String? = null
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/meals"
        return try {
            val uid = requireUserId()
            require(DATE_KEY_REGEX.matches(dateKey)) { "Invalid date format." }
            val cleanName = name.trim().take(120)
            require(cleanName.isNotEmpty()) { "Meal name cannot be empty." }
            val cleanServing = servingSize.trim().take(60)
            val cleanNotes = notes?.trim()?.take(240)?.takeIf { it.isNotEmpty() }

            val docRef = mealsColRef(uid).document()
            path = docRef.path

            val payload = linkedMapOf<String, Any?>(
                "userId" to uid,
                "dateKey" to dateKey,
                "mealType" to mealType.name,
                "name" to cleanName,
                "servingSize" to cleanServing,
                "calories" to calories.coerceIn(0L, 5000L),
                "proteinG" to proteinG.coerceIn(0L, 500L),
                "carbsG" to carbsG.coerceIn(0L, 800L),
                "fatG" to fatG.coerceIn(0L, 400L),
                "eaten" to eaten,
                "notes" to cleanNotes,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMeal(
        mealId: String,
        dateKey: String,
        mealType: MealType,
        name: String,
        servingSize: String,
        calories: Long,
        proteinG: Long,
        carbsG: Long,
        fatG: Long,
        eaten: Boolean,
        notes: String? = null
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/meals/$mealId"
        return try {
            val uid = requireUserId()
            require(mealId.isNotBlank()) { "Meal ID must not be blank." }
            require(DATE_KEY_REGEX.matches(dateKey)) { "Invalid date format." }
            val cleanName = name.trim().take(120)
            require(cleanName.isNotEmpty()) { "Meal name cannot be empty." }
            val cleanServing = servingSize.trim().take(60)
            val cleanNotes = notes?.trim()?.take(240)

            val docRef = mealsColRef(uid).document(mealId)
            path = docRef.path

            val updates = linkedMapOf<String, Any>(
                "dateKey" to dateKey,
                "mealType" to mealType.name,
                "name" to cleanName,
                "servingSize" to cleanServing,
                "calories" to calories.coerceIn(0L, 5000L),
                "proteinG" to proteinG.coerceIn(0L, 500L),
                "carbsG" to carbsG.coerceIn(0L, 800L),
                "fatG" to fatG.coerceIn(0L, 400L),
                "eaten" to eaten,
                "notes" to if (cleanNotes.isNullOrEmpty()) FieldValue.delete() else cleanNotes,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleMealEaten(mealId: String, eaten: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/meals/$mealId"
        return try {
            val uid = requireUserId()
            require(mealId.isNotBlank()) { "Meal ID must not be blank." }
            val docRef = mealsColRef(uid).document(mealId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "eaten" to eaten,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMeal(mealId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/meals/$mealId"
        return try {
            val uid = requireUserId()
            require(mealId.isNotBlank()) { "Meal ID must not be blank." }
            val docRef = mealsColRef(uid).document(mealId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun applyDietPlan(
        dateKey: String,
        template: DietPlanTemplate,
        markAsEaten: Boolean,
        replaceExistingMealsForDay: Boolean
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/meals"
        return try {
            val uid = requireUserId()
            require(DATE_KEY_REGEX.matches(dateKey)) { "Invalid date format." }
            val col = mealsColRef(uid)
            path = col.path

            val batch = db.batch()
            if (replaceExistingMealsForDay) {
                val existingSnap = col.whereEqualTo("dateKey", dateKey).get().await()
                for (doc in existingSnap.documents) {
                    batch.delete(doc.reference)
                }
            }
            for (meal in template.meals) {
                val newDoc = col.document()
                val payload = mapOf(
                    "userId" to uid,
                    "dateKey" to dateKey,
                    "mealType" to meal.mealType.name,
                    "name" to meal.name.take(120),
                    "servingSize" to meal.servingSize.take(60),
                    "calories" to meal.calories.coerceIn(0L, 5000L),
                    "proteinG" to meal.proteinG.coerceIn(0L, 500L),
                    "carbsG" to meal.carbsG.coerceIn(0L, 800L),
                    "fatG" to meal.fatG.coerceIn(0L, 400L),
                    "eaten" to markAsEaten,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(newDoc, payload)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateWaterIntake(dateKey: String, newWaterMl: Long): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/dailyWater/$dateKey"
        return try {
            val uid = requireUserId()
            require(DATE_KEY_REGEX.matches(dateKey)) { "Invalid date format." }
            val safeWater = newWaterMl.coerceIn(0L, 15000L)
            val docRef = waterDocRef(uid, dateKey)
            path = docRef.path

            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "waterMl" to safeWater,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "dateKey" to dateKey,
                        "waterMl" to safeWater,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveCustomFood(
        name: String,
        defaultMealType: MealType,
        servingSize: String,
        calories: Long,
        proteinG: Long,
        carbsG: Long,
        fatG: Long
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/customFoods"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(120)
            require(cleanName.isNotEmpty()) { "Food name cannot be empty." }
            val docRef = customFoodsColRef(uid).document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "name" to cleanName,
                    "defaultMealType" to defaultMealType.name,
                    "servingSize" to servingSize.trim().take(60),
                    "calories" to calories.coerceIn(0L, 5000L),
                    "proteinG" to proteinG.coerceIn(0L, 500L),
                    "carbsG" to carbsG.coerceIn(0L, 800L),
                    "fatG" to fatG.coerceIn(0L, 400L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomFood(foodId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/customFoods/$foodId"
        return try {
            val uid = requireUserId()
            require(foodId.isNotBlank()) { "Food ID must not be blank." }
            val docRef = customFoodsColRef(uid).document(foodId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    private companion object {
        val DATE_KEY_REGEX = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")
    }
}

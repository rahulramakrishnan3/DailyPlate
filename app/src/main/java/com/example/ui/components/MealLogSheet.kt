package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogFoodItem
import com.example.data.CustomFood
import com.example.data.DietPlanCatalog
import com.example.data.MealEntry
import com.example.data.MealType
import com.example.ui.theme.LocalNutritionColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MealLogBottomSheet(
    initialMealType: MealType,
    editingMeal: MealEntry?,
    customFoods: List<CustomFood>,
    onDismiss: () -> Unit,
    onQuickAddFood: (CatalogFoodItem, MealType, Double, Boolean) -> Unit,
    onLogCustomFood: (CustomFood, MealType, Boolean) -> Unit,
    onSaveCustomEntry: (
        mealId: String?,
        mealType: MealType,
        name: String,
        servingSize: String,
        calories: Long,
        proteinG: Long,
        carbsG: Long,
        fatG: Long,
        eaten: Boolean,
        notes: String?,
        saveFavorite: Boolean
    ) -> Unit,
    onDeleteMeal: (MealEntry) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditing = editingMeal != null
    var selectedTab by remember(editingMeal) { mutableIntStateOf(if (isEditing) 1 else 0) }
    var selectedMealType by remember(initialMealType, editingMeal) {
        mutableStateOf(editingMeal?.mealTypeEnum ?: initialMealType)
    }
    var markAsEaten by remember(editingMeal) { mutableStateOf(editingMeal?.eaten ?: true) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEditing) {
                        stringResource(R.string.sheet_edit_meal_title)
                    } else {
                        stringResource(R.string.sheet_log_meal_title)
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("close_meal_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close meal sheet"
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Meal slot chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MealType.entries.forEach { slot ->
                    FilterChip(
                        selected = selectedMealType == slot,
                        onClick = { selectedMealType = slot },
                        label = { Text(slot.label) },
                        modifier = Modifier.testTag("meal_slot_${slot.name.lowercase()}")
                    )
                }
            }

            if (!isEditing) {
                Spacer(modifier = Modifier.height(10.dp))
                val tabLabels = listOf(
                    stringResource(R.string.tab_quick_add),
                    stringResource(R.string.tab_custom_meal),
                    stringResource(R.string.tab_my_foods)
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tabLabels.forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabLabels.size),
                            modifier = Modifier.testTag("meal_sheet_tab_$idx")
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            when {
                !isEditing && selectedTab == 0 -> {
                    QuickAddCatalogSection(
                        selectedMealType = selectedMealType,
                        markAsEaten = markAsEaten,
                        onToggleEaten = { markAsEaten = it },
                        onSelectFood = { item, multiplier ->
                            onQuickAddFood(item, selectedMealType, multiplier, markAsEaten)
                            onDismiss()
                        }
                    )
                }
                !isEditing && selectedTab == 2 -> {
                    MySavedFoodsSection(
                        customFoods = customFoods,
                        markAsEaten = markAsEaten,
                        onToggleEaten = { markAsEaten = it },
                        onLogFood = { food ->
                            onLogCustomFood(food, selectedMealType, markAsEaten)
                            onDismiss()
                        },
                        onSwitchToCustom = { selectedTab = 1 }
                    )
                }
                else -> {
                    CustomMealFormSection(
                        editingMeal = editingMeal,
                        selectedMealType = selectedMealType,
                        markAsEaten = markAsEaten,
                        onToggleEaten = { markAsEaten = it },
                        onSave = { name, serving, cal, p, c, f, notes, saveFavorite ->
                            onSaveCustomEntry(
                                editingMeal?.id,
                                selectedMealType,
                                name,
                                serving,
                                cal,
                                p,
                                c,
                                f,
                                markAsEaten,
                                notes,
                                saveFavorite
                            )
                            onDismiss()
                        },
                        onDelete = editingMeal?.let { meal ->
                            {
                                onDeleteMeal(meal)
                                onDismiss()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickAddCatalogSection(
    selectedMealType: MealType,
    markAsEaten: Boolean,
    onToggleEaten: (Boolean) -> Unit,
    onSelectFood: (CatalogFoodItem, Double) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterBySlot by remember { mutableStateOf(true) }
    var multiplier by remember { mutableDoubleStateOf(1.0) }
    val nutritionColors = LocalNutritionColors.current

    val filteredFoods = remember(searchQuery, filterBySlot, selectedMealType) {
        DietPlanCatalog.quickFoods.filter { food ->
            val matchesQuery = searchQuery.isBlank() ||
                food.name.contains(searchQuery.trim(), ignoreCase = true) ||
                food.tag.contains(searchQuery.trim(), ignoreCase = true)
            val matchesSlot = !filterBySlot || searchQuery.isNotBlank() || food.mealType == selectedMealType
            matchesQuery && matchesSlot
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search meals, salmon, oats, chicken…") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quick_food_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0.5, 1.0, 1.5, 2.0).forEach { mult ->
                    FilterChip(
                        selected = multiplier == mult,
                        onClick = { multiplier = mult },
                        label = { Text(if (mult % 1.0 == 0.0) "${mult.toInt()}×" else "${mult}×") }
                    )
                }
            }
            FilterChip(
                selected = !filterBySlot,
                onClick = { filterBySlot = !filterBySlot },
                label = { Text("All slots") }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (markAsEaten) "Count immediately as eaten" else "Add as planned meal",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Switch(
                checked = markAsEaten,
                onCheckedChange = onToggleEaten,
                modifier = Modifier.testTag("quick_add_eaten_switch")
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredFoods, key = { it.name }) { item ->
                val scaledCal = (item.calories * multiplier).toLong()
                val scaledP = (item.proteinG * multiplier).toLong()
                val scaledC = (item.carbsG * multiplier).toLong()
                val scaledF = (item.fatG * multiplier).toLong()

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectFood(item, multiplier) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${item.servingSize} · ${item.tag}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                MiniMacroBadge("P ${scaledP}g", nutritionColors.protein, nutritionColors.proteinContainer)
                                MiniMacroBadge("C ${scaledC}g", nutritionColors.carbs, nutritionColors.carbsContainer)
                                MiniMacroBadge("F ${scaledF}g", nutritionColors.fat, nutritionColors.fatContainer)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "$scaledCal",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "kcal",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Add ${item.name}",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MySavedFoodsSection(
    customFoods: List<CustomFood>,
    markAsEaten: Boolean,
    onToggleEaten: (Boolean) -> Unit,
    onLogFood: (CustomFood) -> Unit,
    onSwitchToCustom: () -> Unit
) {
    val nutritionColors = LocalNutritionColors.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (markAsEaten) "Count immediately as eaten" else "Add as planned meal",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Switch(checked = markAsEaten, onCheckedChange = onToggleEaten)
        }
        Spacer(modifier = Modifier.height(8.dp))

        if (customFoods.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.BookmarkBorder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No saved favorite foods yet",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Create a custom meal and check 'Save to My Foods' for one-tap logging anytime.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(onClick = onSwitchToCustom) {
                        Text("Create Custom Meal")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(customFoods, key = { it.id }) { food ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onLogFood(food) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(food.name, style = MaterialTheme.typography.titleSmall)
                                if (food.servingSize.isNotBlank()) {
                                    Text(
                                        food.servingSize,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    MiniMacroBadge("P ${food.proteinG}g", nutritionColors.protein, nutritionColors.proteinContainer)
                                    MiniMacroBadge("C ${food.carbsG}g", nutritionColors.carbs, nutritionColors.carbsContainer)
                                    MiniMacroBadge("F ${food.fatG}g", nutritionColors.fat, nutritionColors.fatContainer)
                                }
                            }
                            Text(
                                text = "${food.calories} kcal",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomMealFormSection(
    editingMeal: MealEntry?,
    selectedMealType: MealType,
    markAsEaten: Boolean,
    onToggleEaten: (Boolean) -> Unit,
    onSave: (
        name: String,
        serving: String,
        calories: Long,
        proteinG: Long,
        carbsG: Long,
        fatG: Long,
        notes: String?,
        saveFavorite: Boolean
    ) -> Unit,
    onDelete: (() -> Unit)?
) {
    var name by remember(editingMeal) { mutableStateOf(editingMeal?.name ?: "") }
    var servingSize by remember(editingMeal) { mutableStateOf(editingMeal?.servingSize ?: "1 serving") }
    var proteinText by remember(editingMeal) { mutableStateOf(editingMeal?.proteinG?.toString() ?: "") }
    var carbsText by remember(editingMeal) { mutableStateOf(editingMeal?.carbsG?.toString() ?: "") }
    var fatText by remember(editingMeal) { mutableStateOf(editingMeal?.fatG?.toString() ?: "") }
    var caloriesText by remember(editingMeal) { mutableStateOf(editingMeal?.calories?.toString() ?: "") }
    var notes by remember(editingMeal) { mutableStateOf(editingMeal?.notes ?: "") }
    var saveAsFavorite by remember(editingMeal) { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val parsedP = proteinText.toLongOrNull() ?: 0L
    val parsedC = carbsText.toLongOrNull() ?: 0L
    val parsedF = fatText.toLongOrNull() ?: 0L
    val estimatedCalories = (parsedP * 4L) + (parsedC * 4L) + (parsedF * 9L)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it.take(120)
                validationError = null
            },
            label = { Text("Meal name *") },
            placeholder = { Text("e.g., Grilled Salmon Bowl") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("custom_meal_name_input")
        )

        OutlinedTextField(
            value = servingSize,
            onValueChange = { servingSize = it.take(60) },
            label = { Text("Serving size") },
            placeholder = { Text("e.g., 1 bowl (350g)") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("custom_meal_serving_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = proteinText,
                onValueChange = { proteinText = it.filter(Char::isDigit).take(3) },
                label = { Text("Protein (g)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("custom_meal_protein_input")
            )
            OutlinedTextField(
                value = carbsText,
                onValueChange = { carbsText = it.filter(Char::isDigit).take(3) },
                label = { Text("Carbs (g)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("custom_meal_carbs_input")
            )
            OutlinedTextField(
                value = fatText,
                onValueChange = { fatText = it.filter(Char::isDigit).take(3) },
                label = { Text("Fat (g)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("custom_meal_fat_input")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = caloriesText,
                onValueChange = { caloriesText = it.filter(Char::isDigit).take(4) },
                label = { Text("Calories (kcal) *") },
                placeholder = { Text(if (estimatedCalories > 0L) "$estimatedCalories" else "0") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("custom_meal_calories_input")
            )
            TextButton(
                onClick = {
                    if (estimatedCalories > 0L) {
                        caloriesText = estimatedCalories.coerceAtMost(5000L).toString()
                    }
                },
                enabled = estimatedCalories > 0L,
                modifier = Modifier.testTag("auto_calc_calories_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Calculate,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Use $estimatedCalories")
            }
        }

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it.take(240) },
            label = { Text("Notes (optional)") },
            placeholder = { Text("Prep tips, toppings, or dressing") },
            maxLines = 2,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (markAsEaten) "Logged as eaten (${selectedMealType.label})" else "Planned ahead (${selectedMealType.label})",
                style = MaterialTheme.typography.bodyMedium
            )
            Switch(
                checked = markAsEaten,
                onCheckedChange = onToggleEaten,
                modifier = Modifier.testTag("custom_meal_eaten_switch")
            )
        }

        if (editingMeal == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { saveAsFavorite = !saveAsFavorite }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = saveAsFavorite,
                    onCheckedChange = { saveAsFavorite = it }
                )
                Text(
                    text = "Also save to My Foods for quick re-logging",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        if (validationError != null) {
            Text(
                text = validationError.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (onDelete != null) {
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("delete_meal_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = stringResource(R.string.delete_meal),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Button(
                onClick = {
                    val trimmedName = name.trim()
                    if (trimmedName.isEmpty()) {
                        validationError = "Please enter a meal name."
                        return@Button
                    }
                    val finalCalories = caloriesText.toLongOrNull() ?: estimatedCalories
                    if (finalCalories !in 0L..5000L) {
                        validationError = "Calories must be between 0 and 5,000 kcal."
                        return@Button
                    }
                    if (parsedP !in 0L..500L || parsedC !in 0L..800L || parsedF !in 0L..400L) {
                        validationError = "Please enter valid macronutrient gram values."
                        return@Button
                    }
                    onSave(
                        trimmedName,
                        servingSize.trim(),
                        finalCalories,
                        parsedP,
                        parsedC,
                        parsedF,
                        notes.trim().takeIf { it.isNotEmpty() },
                        saveAsFavorite
                    )
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("save_meal_button")
            ) {
                Text(
                    text = if (editingMeal != null) {
                        stringResource(R.string.update_meal)
                    } else {
                        stringResource(R.string.save_meal)
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
fun MiniMacroBadge(
    text: String,
    textColor: androidx.compose.ui.graphics.Color,
    containerColor: androidx.compose.ui.graphics.Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

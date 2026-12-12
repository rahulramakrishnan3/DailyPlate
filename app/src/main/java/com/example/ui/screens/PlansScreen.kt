package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CustomFood
import com.example.data.DateKeyUtils
import com.example.data.DietPlanCatalog
import com.example.data.DietPlanTemplate
import com.example.ui.components.MiniMacroBadge
import com.example.ui.components.formatNumber
import com.example.ui.theme.LocalNutritionColors
import com.example.ui.viewmodel.DietDashboardUiState

@Composable
fun PlansScreen(
    uiState: DietDashboardUiState,
    onApplyPlan: (DietPlanTemplate, Boolean, Boolean, Boolean) -> Unit,
    onLogCustomFood: (CustomFood) -> Unit,
    onDeleteCustomFood: (CustomFood) -> Unit,
    onOpenNewMealSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val nutritionColors = LocalNutritionColors.current
    var pendingPlanToApply by remember { mutableStateOf<DietPlanTemplate?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .testTag("plans_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "plans_header") {
                Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                    Text(
                        text = stringResource(R.string.plans_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.plans_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colorScheme.primaryContainer.copy(alpha = 0.6f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarToday,
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Applying to: ${DateKeyUtils.formatDisplayDate(uiState.selectedDateKey)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            items(DietPlanCatalog.dietTemplates, key = { it.id }) { template ->
                DietPlanTemplateCard(
                    template = template,
                    onApplyClick = { pendingPlanToApply = template }
                )
            }

            item(key = "saved_foods_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, start = 4.dp, end = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "My Saved Foods",
                            style = MaterialTheme.typography.titleLarge,
                            color = colorScheme.onBackground
                        )
                        Text(
                            text = "Personal meals saved for 1-tap logging",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(
                        onClick = onOpenNewMealSheet,
                        modifier = Modifier.testTag("add_custom_food_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Create")
                    }
                }
            }

            if (uiState.customFoods.isEmpty()) {
                item(key = "saved_foods_empty") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No saved personal meals yet. Use 'Log Meal → Custom Entry' and check 'Also save to My Foods' to build your personal library.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(uiState.customFoods, key = { "saved_${it.id}" }) { food ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = food.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = "${food.mealTypeEnum.label} · ${food.calories} kcal",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    MiniMacroBadge("P ${food.proteinG}g", nutritionColors.protein, nutritionColors.proteinContainer)
                                    MiniMacroBadge("C ${food.carbsG}g", nutritionColors.carbs, nutritionColors.carbsContainer)
                                    MiniMacroBadge("F ${food.fatG}g", nutritionColors.fat, nutritionColors.fatContainer)
                                }
                            }
                            OutlinedButton(
                                onClick = { onLogCustomFood(food) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Log")
                            }
                            IconButton(
                                onClick = { onDeleteCustomFood(food) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete ${food.name}",
                                    tint = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingPlanToApply?.let { template ->
        ApplyPlanDialog(
            template = template,
            selectedDateKey = uiState.selectedDateKey,
            hasExistingMeals = uiState.mealsForSelectedDate.isNotEmpty(),
            onDismiss = { pendingPlanToApply = null },
            onConfirm = { markEaten, replaceExisting, syncGoals ->
                onApplyPlan(template, markEaten, replaceExisting, syncGoals)
                pendingPlanToApply = null
            }
        )
    }
}

@Composable
private fun DietPlanTemplateCard(
    template: DietPlanTemplate,
    onApplyClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val nutritionColors = LocalNutritionColors.current
    var expanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("plan_card_${template.id}")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colorScheme.primaryContainer
                    ) {
                        Text(
                            text = template.preset.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = template.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = template.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatNumber(template.totalCalories),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.primary
                    )
                    Text(
                        text = "kcal / day",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniMacroBadge("Protein ${template.totalProteinG}g", nutritionColors.protein, nutritionColors.proteinContainer)
                MiniMacroBadge("Carbs ${template.totalCarbsG}g", nutritionColors.carbs, nutritionColors.carbsContainer)
                MiniMacroBadge("Fat ${template.totalFatG}g", nutritionColors.fat, nutritionColors.fatContainer)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.testTag("toggle_plan_preview_${template.id}")
                ) {
                    Text(if (expanded) "Hide ${template.meals.size} meals" else "Preview ${template.meals.size} meals")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Button(
                    onClick = onApplyClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("apply_plan_${template.id}")
                ) {
                    Text("Apply Plan")
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = colorScheme.outlineVariant)
                    template.meals.forEach { meal ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${meal.mealType.label}: ${meal.name}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = "P ${meal.proteinG}g · C ${meal.carbsG}g · F ${meal.fatG}g",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${meal.calories} kcal",
                                style = MaterialTheme.typography.labelLarge,
                                color = colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ApplyPlanDialog(
    template: DietPlanTemplate,
    selectedDateKey: String,
    hasExistingMeals: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (markEaten: Boolean, replaceExisting: Boolean, syncGoals: Boolean) -> Unit
) {
    var markAsEaten by remember { mutableStateOf(false) }
    var replaceExisting by remember { mutableStateOf(false) }
    var syncGoals by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Apply ${template.title}?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Adds ${template.meals.size} meals (${formatNumber(template.totalCalories)} kcal) to ${DateKeyUtils.formatDisplayDate(selectedDateKey)}.",
                    style = MaterialTheme.typography.bodyMedium
                )
                DialogCheckRow(
                    checked = !markAsEaten,
                    label = "Add as planned meals (check off as you eat)",
                    onCheckedChange = { markAsEaten = !it }
                )
                DialogCheckRow(
                    checked = syncGoals,
                    label = "Update daily calorie & macro goals to match plan",
                    onCheckedChange = { syncGoals = it }
                )
                if (hasExistingMeals) {
                    DialogCheckRow(
                        checked = replaceExisting,
                        label = "Replace existing meals on this day",
                        onCheckedChange = { replaceExisting = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(markAsEaten, replaceExisting, syncGoals) },
                modifier = Modifier.testTag("confirm_apply_plan_button")
            ) {
                Text("Apply to Day")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun DialogCheckRow(
    checked: Boolean,
    label: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

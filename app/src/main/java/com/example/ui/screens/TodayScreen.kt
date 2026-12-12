package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DateKeyUtils
import com.example.data.MealEntry
import com.example.data.MealType
import com.example.ui.components.DailyCalorieMacroHeroCard
import com.example.ui.components.HydrationTrackerCard
import com.example.ui.components.MiniMacroBadge
import com.example.ui.components.formatNumber
import com.example.ui.theme.LocalNutritionColors
import com.example.ui.viewmodel.DietDashboardUiState

@Composable
fun TodayScreen(
    uiState: DietDashboardUiState,
    onSelectDate: (String) -> Unit,
    onStepDate: (Int) -> Unit,
    onJumpToToday: () -> Unit,
    onAddMealForSlot: (MealType) -> Unit,
    onEditMeal: (MealEntry) -> Unit,
    onToggleMealEaten: (MealEntry) -> Unit,
    onDeleteMeal: (MealEntry) -> Unit,
    onAdjustWater: (Long) -> Unit,
    onOpenPlansTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val todayKey = remember { DateKeyUtils.todayKey() }
    val weekKeys = remember(uiState.selectedDateKey) {
        DateKeyUtils.surroundingWeekKeys(uiState.selectedDateKey)
    }
    val mealsBySlot = remember(uiState.mealsForSelectedDate) {
        uiState.mealsForSelectedDate.groupBy { it.mealTypeEnum }
    }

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
                .testTag("today_meal_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Editorial Top Header
            item(key = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DailyPlate",
                            style = MaterialTheme.typography.labelLarge,
                            color = colorScheme.primary
                        )
                        Text(
                            text = DateKeyUtils.formatDisplayDate(uiState.selectedDateKey),
                            style = MaterialTheme.typography.headlineMedium,
                            color = colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (uiState.selectedDateKey != todayKey) {
                        TextButton(
                            onClick = onJumpToToday,
                            modifier = Modifier.testTag("jump_to_today_button")
                        ) {
                            Text("Today")
                        }
                    }
                }
            }

            // Interactive 7-Day Date Selector Strip
            item(key = "date_strip") {
                DateStripBar(
                    selectedDateKey = uiState.selectedDateKey,
                    todayKey = todayKey,
                    weekKeys = weekKeys,
                    onSelectDate = onSelectDate,
                    onStepDate = onStepDate
                )
            }

            if (uiState.errorMessage != null) {
                item(key = "error_banner") {
                    Surface(
                        color = colorScheme.errorContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            if (uiState.isLoading) {
                item(key = "loading_state") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = colorScheme.primary)
                    }
                }
            } else {
                // Hero Calorie Ring & Macronutrient Progress Card
                item(key = "hero_summary") {
                    DailyCalorieMacroHeroCard(
                        summary = uiState.summary,
                        profile = uiState.profile
                    )
                }

                // Hydration Strip
                item(key = "hydration_card") {
                    HydrationTrackerCard(
                        waterMl = uiState.waterMl,
                        goalMl = uiState.profile.waterGoalMl,
                        onAdjustWater = onAdjustWater
                    )
                }

                // Empty State Artwork when no meals are logged or planned yet
                if (uiState.mealsForSelectedDate.isEmpty()) {
                    item(key = "empty_day_card") {
                        EmptyDayIllustrationCard(
                            onLogFirstMeal = { onAddMealForSlot(MealType.BREAKFAST) },
                            onBrowsePlans = onOpenPlansTab
                        )
                    }
                }

                // Grouped Meal Sections (Breakfast, Lunch, Dinner, Snacks)
                MealType.entries.forEach { slot ->
                    val slotMeals = mealsBySlot[slot].orEmpty()
                    item(key = "slot_header_${slot.name}") {
                        MealSlotHeader(
                            mealType = slot,
                            meals = slotMeals,
                            onAddClick = { onAddMealForSlot(slot) }
                        )
                    }
                    if (slotMeals.isEmpty()) {
                        item(key = "slot_empty_${slot.name}") {
                            EmptyMealSlotPrompt(
                                mealType = slot,
                                onAddClick = { onAddMealForSlot(slot) }
                            )
                        }
                    } else {
                        items(
                            items = slotMeals,
                            key = { "meal_${it.id}" }
                        ) { meal ->
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn() + expandVertically()
                            ) {
                                MealEntryCard(
                                    meal = meal,
                                    onToggleEaten = { onToggleMealEaten(meal) },
                                    onClick = { onEditMeal(meal) },
                                    onDelete = { onDeleteMeal(meal) }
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
private fun DateStripBar(
    selectedDateKey: String,
    todayKey: String,
    weekKeys: List<String>,
    onSelectDate: (String) -> Unit,
    onStepDate: (Int) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onStepDate(-1) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("previous_day_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous day"
                )
            }

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                weekKeys.forEach { dateKey ->
                    val isSelected = dateKey == selectedDateKey
                    val isToday = dateKey == todayKey
                    val bgColor = when {
                        isSelected -> colorScheme.primary
                        isToday -> colorScheme.primaryContainer.copy(alpha = 0.55f)
                        else -> colorScheme.surface
                    }
                    val contentColor = when {
                        isSelected -> colorScheme.onPrimary
                        isToday -> colorScheme.primary
                        else -> colorScheme.onSurfaceVariant
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(bgColor)
                            .clickable { onSelectDate(dateKey) }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = DateKeyUtils.shortWeekday(dateKey),
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = DateKeyUtils.dayOfMonth(dateKey),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) colorScheme.onPrimary else colorScheme.onSurface
                        )
                    }
                }
            }

            IconButton(
                onClick = { onStepDate(1) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("next_day_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Next day"
                )
            }
        }
    }
}

@Composable
private fun MealSlotHeader(
    mealType: MealType,
    meals: List<MealEntry>,
    onAddClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val eatenMeals = meals.filter { it.eaten }
    val slotCalories = eatenMeals.sumOf { it.calories }
    val slotProtein = eatenMeals.sumOf { it.proteinG }
    val slotCarbs = eatenMeals.sumOf { it.carbsG }
    val slotFat = eatenMeals.sumOf { it.fatG }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, start = 4.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colorScheme.primaryContainer.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = mealTypeIcon(mealType),
                    contentDescription = mealType.label,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = mealType.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onBackground
                )
                Text(
                    text = if (slotCalories > 0L) {
                        "${formatNumber(slotCalories)} kcal · P ${slotProtein}g · C ${slotCarbs}g · F ${slotFat}g"
                    } else {
                        mealType.timeHint
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }

        FilledTonalIconButton(
            onClick = onAddClick,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = colorScheme.primaryContainer,
                contentColor = colorScheme.onPrimaryContainer
            ),
            modifier = Modifier
                .size(48.dp)
                .testTag("add_${mealType.name.lowercase()}_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Add ${mealType.label}"
            )
        }
    }
}

@Composable
private fun EmptyMealSlotPrompt(
    mealType: MealType,
    onAddClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onAddClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tap to log ${mealType.label.lowercase()}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "+ Add",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun MealEntryCard(
    meal: MealEntry,
    onToggleEaten: () -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val nutritionColors = LocalNutritionColors.current

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colorScheme.surface,
        tonalElevation = if (meal.eaten) 1.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("meal_card_${meal.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 48dp touch target check circle to toggle Planned <-> Logged/Eaten
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleEaten)
                    .testTag("toggle_meal_eaten_${meal.id}"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(
                            if (meal.eaten) colorScheme.primary else colorScheme.surface
                        )
                        .border(
                            width = 2.dp,
                            color = if (meal.eaten) colorScheme.primary else colorScheme.outline,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (meal.eaten) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Mark as planned",
                            tint = colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .alpha(if (meal.eaten) 1f else 0.78f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = meal.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textDecoration = if (!meal.eaten) TextDecoration.None else TextDecoration.None,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!meal.eaten) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = "Planned",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (meal.servingSize.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = meal.servingSize,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                if (meal.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = meal.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniMacroBadge("P ${meal.proteinG}g", nutritionColors.protein, nutritionColors.proteinContainer)
                    MiniMacroBadge("C ${meal.carbsG}g", nutritionColors.carbs, nutritionColors.carbsContainer)
                    MiniMacroBadge("F ${meal.fatG}g", nutritionColors.fat, nutritionColors.fatContainer)
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text(
                    text = formatNumber(meal.calories),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (meal.eaten) colorScheme.onSurface else colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.kcal_unit),
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("delete_meal_icon_${meal.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete ${meal.name}",
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyDayIllustrationCard(
    onLogFirstMeal: () -> Unit,
    onBrowsePlans: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_plate_1797076451540),
                contentDescription = stringResource(R.string.empty_plate_desc),
                modifier = Modifier
                    .size(150.dp)
                    .clip(RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.empty_meals_title),
                style = MaterialTheme.typography.headlineSmall,
                color = colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.empty_meals_body),
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onBrowsePlans,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("empty_browse_plans_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Diet Plans")
                }
                Button(
                    onClick = onLogFirstMeal,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("empty_log_meal_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Log Meal")
                }
            }
        }
    }
}

private fun mealTypeIcon(mealType: MealType): ImageVector = when (mealType) {
    MealType.BREAKFAST -> Icons.Filled.BakeryDining
    MealType.LUNCH -> Icons.Filled.LunchDining
    MealType.DINNER -> Icons.Filled.DinnerDining
    MealType.SNACK -> Icons.Filled.Cookie
}

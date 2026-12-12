package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DailyNutritionSummary
import com.example.data.DayTrendPoint
import com.example.data.UserNutritionProfile
import com.example.ui.theme.LocalNutritionColors
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun DailyCalorieMacroHeroCard(
    summary: DailyNutritionSummary,
    profile: UserNutritionProfile,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val nutritionColors = LocalNutritionColors.current

    val goalCalories = max(1L, profile.calorieGoal)
    val rawProgress = (summary.loggedCalories.toFloat() / goalCalories.toFloat()).coerceIn(0f, 1.25f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress.coerceAtMost(1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "calorieRingProgress"
    )
    val remaining = profile.calorieGoal - summary.loggedCalories
    val isOver = remaining < 0L
    val ringColor = if (isOver) colorScheme.secondary else colorScheme.primary
    val trackColor = colorScheme.surfaceContainerHigh

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_summary_card"),
        shape = RoundedCornerShape(28.dp),
        color = colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colorScheme.primaryContainer.copy(alpha = 0.24f),
                            colorScheme.surface
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Radial Calorie Ring
                Box(
                    modifier = Modifier.size(144.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 13.dp.toPx()
                        val diameter = size.minDimension - strokePx
                        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                        val arcSize = Size(diameter, diameter)

                        drawArc(
                            color = trackColor,
                            startAngle = 140f,
                            sweepAngle = 260f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )

                        drawArc(
                            color = ringColor,
                            startAngle = 140f,
                            sweepAngle = 260f * animatedProgress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formatNumber(abs(remaining)),
                            style = MaterialTheme.typography.headlineLarge,
                            color = if (isOver) colorScheme.secondary else colorScheme.onSurface
                        )
                        Text(
                            text = if (isOver) {
                                stringResource(R.string.calories_over)
                            } else {
                                stringResource(R.string.calories_remaining)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "${formatNumber(summary.loggedCalories)} / ${formatNumber(profile.calorieGoal)} kcal",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Right column: 3 Macronutrient gauges
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MacroProgressRow(
                        label = stringResource(R.string.macro_protein),
                        consumedG = summary.loggedProteinG,
                        goalG = profile.proteinGoalG,
                        accentColor = nutritionColors.protein,
                        trackColor = nutritionColors.proteinContainer
                    )
                    MacroProgressRow(
                        label = stringResource(R.string.macro_carbs),
                        consumedG = summary.loggedCarbsG,
                        goalG = profile.carbsGoalG,
                        accentColor = nutritionColors.carbs,
                        trackColor = nutritionColors.carbsContainer
                    )
                    MacroProgressRow(
                        label = stringResource(R.string.macro_fat),
                        consumedG = summary.loggedFatG,
                        goalG = profile.fatGoalG,
                        accentColor = nutritionColors.fat,
                        trackColor = nutritionColors.fatContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Calorie Energy Breakdown Strip (P / C / F share)
            MacroEnergyShareStrip(summary = summary)

            if (summary.plannedCalories > 0L) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Planned ahead (${summary.plannedMealCount} ${if (summary.plannedMealCount == 1) "meal" else "meals"})",
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onTertiaryContainer
                        )
                        Text(
                            text = "+${formatNumber(summary.plannedCalories)} kcal · ${summary.plannedProteinG}g P",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroProgressRow(
    label: String,
    consumedG: Long,
    goalG: Long,
    accentColor: Color,
    trackColor: Color
) {
    val safeGoal = max(1L, goalG)
    val targetFraction = (consumedG.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "${label}Progress"
    )
    val leftG = goalG - consumedG

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "${consumedG}g / ${goalG}g",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(trackColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(accentColor)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = if (leftG >= 0L) "${leftG}g left" else "${abs(leftG)}g over",
            style = MaterialTheme.typography.labelSmall,
            color = if (leftG >= 0L) MaterialTheme.colorScheme.onSurfaceVariant else accentColor
        )
    }
}

@Composable
private fun MacroEnergyShareStrip(summary: DailyNutritionSummary) {
    val nutritionColors = LocalNutritionColors.current
    val pShare = summary.proteinCalorieShare
    val cShare = summary.carbsCalorieShare
    val fShare = summary.fatCalorieShare
    val hasMacros = (pShare + cShare + fShare) > 0f

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Macro Calorie Split",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (hasMacros) {
                    "P ${(pShare * 100).roundToInt()}% · C ${(cShare * 100).roundToInt()}% · F ${(fShare * 100).roundToInt()}%"
                } else {
                    "Log meals to view split"
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (hasMacros) {
                if (pShare > 0.01f) {
                    Box(
                        modifier = Modifier
                            .weight(pShare)
                            .fillMaxHeight()
                            .background(nutritionColors.protein)
                    )
                }
                if (cShare > 0.01f) {
                    Box(
                        modifier = Modifier
                            .weight(cShare)
                            .fillMaxHeight()
                            .background(nutritionColors.carbs)
                    )
                }
                if (fShare > 0.01f) {
                    Box(
                        modifier = Modifier
                            .weight(fShare)
                            .fillMaxHeight()
                            .background(nutritionColors.fat)
                    )
                }
            }
        }
    }
}

@Composable
fun HydrationTrackerCard(
    waterMl: Long,
    goalMl: Long,
    onAdjustWater: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val nutritionColors = LocalNutritionColors.current
    val safeGoal = max(1L, goalMl)
    val progress by animateFloatAsState(
        targetValue = (waterMl.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "waterProgress"
    )
    val glasses = (waterMl / 250L).toInt()
    val goalGlasses = (safeGoal / 250L).toInt().coerceAtLeast(1)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hydration_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(nutritionColors.waterContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.WaterDrop,
                    contentDescription = stringResource(R.string.hydration_title),
                    tint = nutritionColors.water,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.hydration_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${formatNumber(waterMl)} / ${formatNumber(goalMl)} ml",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = nutritionColors.water
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(nutritionColors.waterContainer)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(50))
                            .background(nutritionColors.water)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$glasses of $goalGlasses glasses (250 ml)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilledTonalIconButton(
                    onClick = { onAdjustWater(-250L) },
                    enabled = waterMl > 0L,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("water_minus_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = "Remove 250 ml water",
                        modifier = Modifier.size(20.dp)
                    )
                }
                FilledTonalIconButton(
                    onClick = { onAdjustWater(250L) },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = nutritionColors.waterContainer,
                        contentColor = nutritionColors.water
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("water_plus_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add 250 ml water",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WeeklyCalorieChartCard(
    trend: List<DayTrendPoint>,
    calorieGoal: Long,
    onSelectDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val maxCal = max(calorieGoal, trend.maxOfOrNull { it.calories } ?: calorieGoal).coerceAtLeast(1000L)
    val activeDays = trend.filter { it.calories > 0L }
    val avgCalories = if (activeDays.isNotEmpty()) activeDays.sumOf { it.calories } / activeDays.size else 0L
    val avgProtein = if (activeDays.isNotEmpty()) activeDays.sumOf { it.proteinG } / activeDays.size else 0L

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("weekly_trend_card"),
        shape = RoundedCornerShape(24.dp),
        color = colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "7-Day Calorie Trend",
                        style = MaterialTheme.typography.titleLarge,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "Tap any day to inspect its meal log",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.primaryContainer
                ) {
                    Text(
                        text = "Goal ${formatNumber(calorieGoal)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val primaryColor = colorScheme.primary
            val overColor = colorScheme.secondary
            val emptyBarColor = colorScheme.surfaceContainerHigh
            val goalLineColor = colorScheme.outline

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val goalY = size.height * (1f - (calorieGoal.toFloat() / maxCal.toFloat()).coerceIn(0.05f, 0.95f))
                    drawLine(
                        color = goalLineColor,
                        start = Offset(0f, goalY),
                        end = Offset(size.width, goalY),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    trend.forEach { point ->
                        val ratio = (point.calories.toFloat() / maxCal.toFloat()).coerceIn(0f, 1f)
                        val isOverGoal = point.calories > calorieGoal
                        val barColor = when {
                            point.calories == 0L -> emptyBarColor
                            isOverGoal -> overColor
                            else -> primaryColor
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectDate(point.dateKey) }
                                .padding(horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            if (point.calories > 0L) {
                                Text(
                                    text = "${point.calories}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Clip
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.62f)
                                    .height(max(8f, 96f * ratio).dp)
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(barColor)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                trend.forEach { point ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectDate(point.dateKey) }
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = point.shortDayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (point.isToday) FontWeight.Bold else FontWeight.Medium,
                            color = if (point.isToday) colorScheme.primary else colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = point.dayOfMonth,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (point.isToday) colorScheme.primary else colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryStatChip(
                    label = "Avg Calories",
                    value = if (avgCalories > 0L) "${formatNumber(avgCalories)} kcal" else "—",
                    modifier = Modifier.weight(1f)
                )
                SummaryStatChip(
                    label = "Avg Protein",
                    value = if (avgProtein > 0L) "${avgProtein}g / day" else "—",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SummaryStatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

fun formatNumber(value: Long): String = "%,d".format(value)

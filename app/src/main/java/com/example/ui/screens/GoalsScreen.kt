package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DietPreset
import com.example.ui.components.WeeklyCalorieChartCard
import com.example.ui.components.formatNumber
import com.example.ui.theme.LocalNutritionColors
import com.example.ui.viewmodel.DietDashboardUiState

@Composable
fun GoalsScreen(
    uiState: DietDashboardUiState,
    userEmail: String?,
    onSelectDateFromChart: (String) -> Unit,
    onSaveGoals: (
        displayName: String,
        calorieGoal: Long,
        proteinGoalG: Long,
        carbsGoalG: Long,
        fatGoalG: Long,
        waterGoalMl: Long,
        dietPreset: DietPreset
    ) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val nutritionColors = LocalNutritionColors.current

    var displayName by remember { mutableStateOf(uiState.profile.displayName) }
    var calorieText by remember { mutableStateOf(uiState.profile.calorieGoal.toString()) }
    var proteinText by remember { mutableStateOf(uiState.profile.proteinGoalG.toString()) }
    var carbsText by remember { mutableStateOf(uiState.profile.carbsGoalG.toString()) }
    var fatText by remember { mutableStateOf(uiState.profile.fatGoalG.toString()) }
    var waterText by remember { mutableStateOf(uiState.profile.waterGoalMl.toString()) }
    var selectedPreset by remember { mutableStateOf(uiState.profile.presetEnum) }
    var validationError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(uiState.profile) {
        displayName = uiState.profile.displayName
        calorieText = uiState.profile.calorieGoal.toString()
        proteinText = uiState.profile.proteinGoalG.toString()
        carbsText = uiState.profile.carbsGoalG.toString()
        fatText = uiState.profile.fatGoalG.toString()
        waterText = uiState.profile.waterGoalMl.toString()
        selectedPreset = uiState.profile.presetEnum
    }

    val pVal = proteinText.toLongOrNull() ?: 0L
    val cVal = carbsText.toLongOrNull() ?: 0L
    val fVal = fatText.toLongOrNull() ?: 0L
    val macroImpliedCalories = (pVal * 4L) + (cVal * 4L) + (fVal * 9L)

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
                .testTag("goals_screen_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "goals_header") {
                Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                    Text(
                        text = stringResource(R.string.goals_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.goals_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            // 7-Day Adherence Bar Chart
            item(key = "weekly_chart") {
                WeeklyCalorieChartCard(
                    trend = uiState.weeklyTrend,
                    calorieGoal = uiState.profile.calorieGoal,
                    onSelectDate = onSelectDateFromChart
                )
            }

            // Daily Nutrition Target Editor Card
            item(key = "targets_form") {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Daily Calorie & Macro Split",
                                style = MaterialTheme.typography.titleLarge,
                                color = colorScheme.onSurface
                            )
                        }

                        // Macro split preset selector
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DietPreset.entries.forEach { preset ->
                                FilterChip(
                                    selected = selectedPreset == preset,
                                    onClick = {
                                        selectedPreset = preset
                                        if (preset != DietPreset.CUSTOM) {
                                            val cal = (calorieText.toLongOrNull() ?: 2000L).coerceIn(500L, 10000L)
                                            val (p, c, f) = preset.calculateTargets(cal)
                                            proteinText = p.toString()
                                            carbsText = c.toString()
                                            fatText = f.toString()
                                        }
                                    },
                                    label = { Text(preset.label) },
                                    modifier = Modifier.testTag("preset_chip_${preset.name.lowercase()}")
                                )
                            }
                        }

                        Text(
                            text = selectedPreset.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = calorieText,
                            onValueChange = { raw ->
                                val digits = raw.filter(Char::isDigit).take(5)
                                calorieText = digits
                                validationError = null
                                val parsedCal = digits.toLongOrNull()
                                if (parsedCal != null && parsedCal in 500L..10000L && selectedPreset != DietPreset.CUSTOM) {
                                    val (p, c, f) = selectedPreset.calculateTargets(parsedCal)
                                    proteinText = p.toString()
                                    carbsText = c.toString()
                                    fatText = f.toString()
                                }
                            },
                            label = { Text("Daily Calorie Target (kcal)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("goal_calories_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = proteinText,
                                onValueChange = {
                                    proteinText = it.filter(Char::isDigit).take(3)
                                    selectedPreset = DietPreset.CUSTOM
                                    validationError = null
                                },
                                label = { Text("Protein (g)", color = nutritionColors.protein) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("goal_protein_input")
                            )
                            OutlinedTextField(
                                value = carbsText,
                                onValueChange = {
                                    carbsText = it.filter(Char::isDigit).take(4)
                                    selectedPreset = DietPreset.CUSTOM
                                    validationError = null
                                },
                                label = { Text("Carbs (g)", color = nutritionColors.carbs) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("goal_carbs_input")
                            )
                            OutlinedTextField(
                                value = fatText,
                                onValueChange = {
                                    fatText = it.filter(Char::isDigit).take(3)
                                    selectedPreset = DietPreset.CUSTOM
                                    validationError = null
                                },
                                label = { Text("Fat (g)", color = nutritionColors.fat) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("goal_fat_input")
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Macros equal",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${formatNumber(macroImpliedCalories)} kcal (4P + 4C + 9F)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.onSurface
                                )
                            }
                        }

                        OutlinedTextField(
                            value = waterText,
                            onValueChange = {
                                waterText = it.filter(Char::isDigit).take(5)
                                validationError = null
                            },
                            label = { Text("Daily Water Goal (ml)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("goal_water_input")
                        )

                        OutlinedTextField(
                            value = displayName,
                            onValueChange = {
                                displayName = it.take(80)
                                validationError = null
                            },
                            label = { Text("Display Name") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (validationError != null) {
                            Text(
                                text = validationError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.error
                            )
                        }

                        Button(
                            onClick = {
                                val cal = calorieText.toLongOrNull()
                                val pro = proteinText.toLongOrNull()
                                val carb = carbsText.toLongOrNull()
                                val fat = fatText.toLongOrNull()
                                val water = waterText.toLongOrNull()
                                when {
                                    cal == null || cal !in 500L..10000L ->
                                        validationError = "Calories must be between 500 and 10,000 kcal."
                                    pro == null || pro !in 10L..600L ->
                                        validationError = "Protein target must be between 10g and 600g."
                                    carb == null || carb !in 0L..1000L ->
                                        validationError = "Carbs target must be between 0g and 1,000g."
                                    fat == null || fat !in 10L..400L ->
                                        validationError = "Fat target must be between 10g and 400g."
                                    water == null || water !in 500L..10000L ->
                                        validationError = "Water target must be between 500 and 10,000 ml."
                                    else -> {
                                        validationError = null
                                        onSaveGoals(
                                            displayName.trim().ifEmpty { "DailyPlate Member" },
                                            cal,
                                            pro,
                                            carb,
                                            fat,
                                            water,
                                            selectedPreset
                                        )
                                    }
                                }
                            },
                            enabled = !uiState.isMutating,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("save_targets_button")
                        ) {
                            Text(
                                text = stringResource(R.string.save_targets),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }

            // Account & Cloud Sync Card
            item(key = "account_card") {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val initial = uiState.profile.displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "D"
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initial,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colorScheme.onPrimaryContainer
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = uiState.profile.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colorScheme.onSurface
                                )
                                if (!userEmail.isNullOrBlank()) {
                                    Text(
                                        text = userEmail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Filled.CloudDone,
                                contentDescription = "Cloud sync active",
                                tint = colorScheme.primary
                            )
                        }

                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = colorScheme.error
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.sign_out))
                        }
                    }
                }
            }
        }
    }
}
